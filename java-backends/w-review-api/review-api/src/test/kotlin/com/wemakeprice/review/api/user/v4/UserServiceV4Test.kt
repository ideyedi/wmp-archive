package com.wemakeprice.review.api.user.v4

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserBan
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.user.UserTestData
import com.wemakeprice.review.api.user.v4.dto.StoreInfo
import com.wemakeprice.review.api.user.v4.dto.StoreInfoList
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.constants.TopicConstant
import com.wemakeprice.review.dao.wmp_review.entity.TbTopicReview
import com.wemakeprice.review.dao.wmp_review.entity.TbUserRecommendStore
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.experimental.categories.Category
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import kotlin.test.assertEquals

@Category(TestV4::class)
class UserServiceV4Test : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbUserRecommendStoreRepository: TbUserRecommendStoreRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @SpyBean
    @Autowired
    private lateinit var userServiceV4: UserServiceV4

    @Before
    fun setupData() {
        tbReviewRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbUserRecommendStoreRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
    }

    fun mockStoreInfoList(storeInfoList: StoreInfoList? = null) {
        // 단순히 tbUserRecommendStoreList 사이즈 만큼 스토어 정보 리턴
        whenever(
                userServiceV4.getStoreInfoListByAPI(Mockito.anyList())
        ).then {
            storeInfoList
        }
    }

    @Test
    fun `getUserStoreInfoList 조회`() {
        val tbUserRecommendStoreList = mutableListOf<TbUserRecommendStore>().also {
            it.add(DefaultObjectCreator.getTbUserRecommendStore.apply {
                mId = 73742548
                brandStoreSeq = 381.toBigInteger()
                partnerId = null
                priority = 1
            })
            it.add(DefaultObjectCreator.getTbUserRecommendStore.apply {
                mId = 73742548
                brandStoreSeq = null
                partnerId = "soratest999"
                priority = 2
            })
        }
        tbUserRecommendStoreRepository.saveAll(tbUserRecommendStoreList)

        // front-partner API 호출 확인 시 다음 mock 주석
        mockStoreInfoList(StoreInfoList(
                stores = mutableListOf<StoreInfo>().apply {
                    tbUserRecommendStoreList.forEach { _ ->
                        add(StoreInfo())
                    }
            }
        ))

        userServiceV4.getStoreList(tbUserRecommendStoreList).run {
            assertEquals(2, this.size)
        }
    }

    @Ignore
    @Test
    fun `getFilterChipsByUserReviews 채널홈 유저 필터칩 조회`() {
        // 데이터 없을 떄
        userServiceV4.getFilterChipsByUserReviews(73742548, true).run {
            assertEquals(1, this.size)
        }

        // review
        val reviews = tbReviewRepository.saveAll(UserTestData.tbReviews.also {
            it.forEach { item ->
                item.reviewSeq = null
            }
        })

        // topic
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic)

        tbTopicReviewRepository.saveAll(
                mutableListOf<TbTopicReview>().also { target ->
                    reviews.forEach {
                        target.add(
                                DefaultObjectCreator.getTbTopicReview.apply {
                                    topicSeq = tbTopic.topicSeq!!
                                    reviewSeq = it.reviewSeq!!
                                }
                        )
                    }
                }
        )

        // category
        val productNo = 125855236.toBigInteger()
        val gcateCd = 1111L
        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory.apply {
            this.gcateCd = gcateCd
        })

        val tbViewCategoryGroupLarge = DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
            this.gcateCd = gcateCd
        }
        tbViewCategoryGroupLargeRepository.save(tbViewCategoryGroupLarge)

        val tbViewCategoryDivide = DefaultObjectCreator.getTbViewCategoryDivide.apply {
            lcateCd = tbViewCategoryGroupLarge.lcateCd
        }
        tbViewCategoryDivideRepository.save(tbViewCategoryDivide)
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            prodNo = productNo
            dcateCd = tbViewCategoryDivide.dcateCd
            reviewDisp = ReviewExposeFlag.Expose
        })

        // 사진/동영상 구분 무시
        // 토픽 - 전시, 사용여부 무시
        // 카테고리 - 사용여부 체크
        userServiceV4.getFilterChipsByUserReviews(73742548, true).run {
            assertEquals(4, this.size)

            assertEquals("토픽1", this[1].chipNm)
            assertEquals(TopicConstant.WEMAKEPRICE_REVIEW_TOPIC_NM, this[2].chipNm)
            assertEquals("대대카테고리", this[3].chipNm)
        }
    }

    @Test
    fun `사용자 차단 해제`() {
        val tbReview = tbReviewRepository.save(getTbReview)

        val tbUserBan = tbUserBanRepository.save(getTbUserBan.apply {
            bannedMId = tbReview.reviewMId
        }).also {
            tbUserRepository.save(getTbUser.apply { mId = it.bannedMId })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply { mId = it.bannedMId })
            tbUserRepository.save(getTbUser.apply { mId = it.banMId })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply { mId = it.banMId })
        }

        userServiceV4.putUserBanCancel(ReviewCryptoUtil.encrypt(tbUserBan.bannedMId),
                                       tbUserBan.banMId,
                                       tbReview.reviewSeq,
                                       true
        ).also {
            assertEquals(true, it.isSuccess)
            assertEquals(tbReview.reviewSeq, it.review!!.reviewSeq)
        }

        tbUserBanRepository.findByBannedMIdAndBanMId(tbUserBan.bannedMId, tbUserBan.banMId).also {
            assertEquals(YnFlag.Const.N, it!!.useYn)
        }
    }
}