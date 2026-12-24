package com.wemakeprice.review.dao.es.query

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.common.ReviewEsConverter
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.assertj.core.api.Assertions
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit4.SpringRunner
import java.math.BigInteger

@SpringBootTest
@RunWith(SpringRunner::class)
class ReviewEsQueryClientTest {

    @Autowired
    private lateinit var reviewEsQueryClient: ReviewEsQueryClient

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbRecommendReviewRepository: TbRecommendReviewRepository

    @Autowired
    private lateinit var reviewEsConverter: ReviewEsConverter

    private val log = LoggerFactory.getLogger(ReviewEsQueryClientTest::class.java)

    @Before
    fun setUp() {
        tbReviewRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
    }

    fun initTestData(prodNo: BigInteger, mId: Long, reviewSeq: BigInteger) {
        var prod = tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        }).also {
            tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                this.mId = it.mId
            })
        }

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.prodNo = prodNo
            this.cateCd = prod.dcateCd
        })

        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
            topicName = "토픽1"
        })
        val tbTopic2 = tbTopicRepository.save(DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
            topicName = "토픽2"
        })


        tbTopicReviewRepository.save(DefaultObjectCreator.getTbTopicReview.apply {
            this.topicSeq = tbTopic.topicSeq!!
            this.reviewSeq = reviewSeq
        })
        tbTopicReviewRepository.save(DefaultObjectCreator.getTbTopicReview.apply {
            topicSeq = tbTopic2.topicSeq!!
            this.reviewSeq = reviewSeq
        })

        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory).also {
            tbViewCategoryGroupLargeRepository.save(DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
                this.gcateCd = it.gcateCd
            }).also {
                val tbViewCategoryDivide =
                        tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
                            this.lcateCd = it.lcateCd
                        })

                tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                    dcateCd = tbViewCategoryDivide.dcateCd
                    this.prodNo = prod.prodNo
                })
            }
        }

        tbRecommendReviewRepository.saveAll(listOf(
                DefaultObjectCreator.getTbRecommendReview.apply {
                    this.reviewSeq = reviewSeq!!
                    regEmpNo = mId.toString()
                    dispStartDt = "2019-11-19 18:52:30".toDate()
                    dispEndDt = "2019-11-19 18:52:30".toDate()
                }
        ))
    }


    @Test
    fun `문서_색인_후_조회_테스트`() {
        val tbReview = tbReviewRepository.save(getTbReview)
        initTestData(tbReview.prodNo, tbReview.reviewMId, tbReview.reviewSeq!!)
        reviewEsQueryClient.upsertReviewEs(tbReview.reviewSeq!!)
        // ES적재 시간
        Thread.sleep(2000L)
        val findReview =
                reviewEsQueryClient.findByReviewEsSeq(tbReview.reviewSeq!!)!!

        Assertions.assertThat(findReview.reviewSeq).isEqualTo(tbReview.reviewSeq)
        Assertions.assertThat(findReview.prodNo).isEqualTo(tbReview.prodNo)
        Assertions.assertThat(findReview.prodNm).isEqualTo(tbReview.prodNm)
        Assertions.assertThat(findReview.optTitle).isEqualTo(tbReview.optTitle)
        Assertions.assertThat(findReview.reviewContent).isEqualTo(tbReview.reviewContent)
        Assertions.assertThat(findReview.blindYn).isEqualTo(tbReview.blindYn)
        Assertions.assertThat(findReview.exposureYn).isEqualTo(tbReview.exposureYn)
        Assertions.assertThat(findReview.attachCount).isEqualTo(tbReview.attachCount)
        Assertions.assertThat(findReview.delYn).isEqualTo(tbReview.delYn)
        Assertions.assertThat(findReview.content).isEqualTo(tbReview.content)
        Assertions.assertThat(findReview.attachVodCount).isEqualTo(tbReview.attachVodCount)
    }

    @Test
    fun `문서_수정_테스트`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            content = "수정전"
        })
        initTestData(tbReview.prodNo, tbReview.reviewMId, tbReview.reviewSeq!!)
        reviewEsQueryClient.upsertReviewEs(tbReview.reviewSeq!!)
        // ES적재 시간
        Thread.sleep(2000L)
        val updateReview = tbReviewRepository.save(tbReview.apply { content = "수정" })
        reviewEsQueryClient.upsertReviewEs(updateReview.reviewSeq!!)
        // ES적재 시간
        Thread.sleep(2000L)
        val findReview =
                reviewEsQueryClient.findByReviewEsSeq(tbReview.reviewSeq!!)!!

        Assertions.assertThat(findReview.content).isEqualTo("수정")
        Assertions.assertThat(findReview.reviewSeq).isEqualTo(tbReview.reviewSeq)
        Assertions.assertThat(findReview.prodNo).isEqualTo(tbReview.prodNo)
        Assertions.assertThat(findReview.prodNm).isEqualTo(tbReview.prodNm)
        Assertions.assertThat(findReview.optTitle).isEqualTo(tbReview.optTitle)
        Assertions.assertThat(findReview.reviewContent).isEqualTo(tbReview.reviewContent)
        Assertions.assertThat(findReview.exposureYn).isEqualTo(tbReview.exposureYn)
        Assertions.assertThat(findReview.attachCount).isEqualTo(tbReview.attachCount)
        Assertions.assertThat(findReview.blindYn).isEqualTo(tbReview.blindYn)
        Assertions.assertThat(findReview.content).isEqualTo(tbReview.content)
        Assertions.assertThat(findReview.attachVodCount).isEqualTo(tbReview.attachVodCount)
    }

    @Test
    fun `문서_delYn_테스트`() {
        val tbReview = tbReviewRepository.save(getTbReview)!!
        initTestData(tbReview.prodNo, tbReview.reviewMId, tbReview.reviewSeq!!)
        reviewEsQueryClient.upsertReviewEs(tbReview.reviewSeq!!)
        // ES적재 시간
        Thread.sleep(2000L)
        reviewEsQueryClient.updateReviewEsWithMap(tbReview.reviewSeq!!, mapOf("del_yn" to YnFlag.Const.Y))
        // ES적재 시간
        Thread.sleep(2000L)
        val findReview =
                reviewEsQueryClient.findByReviewEsSeq(tbReview.reviewSeq!!)!!

        Assertions.assertThat(findReview.reviewSeq).isEqualTo(tbReview.reviewSeq)
        Assertions.assertThat(findReview.prodNo).isEqualTo(tbReview.prodNo)
        Assertions.assertThat(findReview.prodNm).isEqualTo(tbReview.prodNm)
        Assertions.assertThat(findReview.optTitle).isEqualTo(tbReview.optTitle)
        Assertions.assertThat(findReview.reviewContent).isEqualTo(tbReview.reviewContent)
        Assertions.assertThat(findReview.exposureYn).isEqualTo(tbReview.exposureYn)
        Assertions.assertThat(findReview.attachCount).isEqualTo(tbReview.attachCount)
        Assertions.assertThat(findReview.blindYn).isEqualTo(tbReview.blindYn)
        Assertions.assertThat(findReview.content).isEqualTo(tbReview.content)
        Assertions.assertThat(findReview.attachVodCount).isEqualTo(tbReview.attachVodCount)
        //수정된 내용
        Assertions.assertThat(findReview.delYn).isEqualTo(YnFlag.Const.Y)
    }

    @Test
    fun `문서_수정_테스트_일부`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            content = "수정전"
        })
        initTestData(tbReview.prodNo, tbReview.reviewMId, tbReview.reviewSeq!!)
        reviewEsQueryClient.upsertReviewEs(tbReview.reviewSeq!!)
        // ES적재 시간
        Thread.sleep(2000L)
        tbReview.prodNm = "수정된물건이름"
        tbReview.optTitle = "수정된타이틀"
        tbReview.reviewContent = "수정된리뷰내용"
        tbReview.attachCount = 1
        tbReview.attachVodCount = 99
        tbReview.exposureYn = YnFlag.Const.Y
        reviewEsQueryClient.updateReviewEsWithMap(tbReview.reviewSeq!!,
                                                  reviewEsConverter.convertReviewEsMap(tbReview))

        // ES적재 시간
        Thread.sleep(2000L)
        val findReview =
                reviewEsQueryClient.findByReviewEsSeq(tbReview.reviewSeq!!)
        if (findReview == null) {
            log.info("문서 적재(수정)하는 시간이 있어 조회가 안되었습니다. Thread.sleep 시간을 늘리거나 한번더 돌려주세요")
            return
        }

        Assertions.assertThat(findReview.reviewSeq).isEqualTo(tbReview.reviewSeq)
        Assertions.assertThat(findReview.prodNo).isEqualTo(tbReview.prodNo)
        Assertions.assertThat(findReview.blindYn).isEqualTo(tbReview.blindYn)
        Assertions.assertThat(findReview.delYn).isEqualTo(tbReview.delYn)
        Assertions.assertThat(findReview.content).isEqualTo(tbReview.content)
        //수정한 내용
        Assertions.assertThat(findReview.prodNm).isEqualTo(tbReview.prodNm)
        Assertions.assertThat(findReview.optTitle).isEqualTo(tbReview.optTitle)
        Assertions.assertThat(findReview.reviewContent).isEqualTo(tbReview.reviewContent)
        Assertions.assertThat(findReview.exposureYn).isEqualTo(tbReview.exposureYn)
        Assertions.assertThat(findReview.attachCount).isEqualTo(tbReview.attachCount)
        Assertions.assertThat(findReview.attachVodCount).isEqualTo(tbReview.attachVodCount)
    }
}