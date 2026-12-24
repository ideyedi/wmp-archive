package com.wemakeprice.review.api.admin.topic.v4.feed

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbCategory
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkSize
import com.wemakeprice.review.api.admin.topic.v4.feed.dto.ReviewTopicFeedModifyParam
import com.wemakeprice.review.api.admin.topic.v4.feed.dto.TopicFeedSearchEnumType
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbCategory
import com.wemakeprice.review.dao.wmp_review.entity.TbCategoryRecommendReview
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toLocalDate
import com.wemakeprice.review.lib.toLocalDateTime
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.io.*
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals


class AdminTopicFeedControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbRecommendReviewRepository: TbRecommendReviewRepository

    @Autowired
    private lateinit var employeeRepository: EmployeeRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbCategoryRecommendReviewRepository: TbCategoryRecommendReviewRepository

    private val localDateTime =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)).toDate()
    private val localDatePlusOneDay =
            LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)).toDate()
    private val dispStartDt =
            LocalDateTime.now().plusDays(-10).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()
    private val dispEndDt =
            LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()
    private val getReviewTopicFeedModifyParam = ReviewTopicFeedModifyParam(
            reviewSeq = 0.toBigInteger(),
            dispStartDt = dispStartDt,
            dispEndDt = dispEndDt,
            priority = 2,
            useYn = YnFlag.Const.N)

    @Before
    fun resetApiMock() {
        tbTopicRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbRecommendReviewRepository.deleteAllInBatch()
        employeeRepository.deleteAllInBatch()
        tbCategoryRecommendReviewRepository.deleteAllInBatch()
    }

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.ACCOUNT_ID, "2010100001")
    }

    fun getTbRecommendReview(topicName: String): MutableList<TbRecommendReview> {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 11
            nickname = "테스터"
        })

        val tbReview = tbReviewRepository.saveAll(listOf(
                DefaultObjectCreator.getTbReview.apply {
                    reviewMId = 11
                    orderOptNo = null
                },
                DefaultObjectCreator.getTbReview.apply {
                    reviewMId = 11
                    orderOptNo = null
                },
                DefaultObjectCreator.getTbReview.apply {
                    reviewMId = 11
                },
                DefaultObjectCreator.getTbReview.apply {
                    reviewMId = 11
                }
        ))

        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic.apply {
            this.topicName = topicName

        })

        // 토픽 있는 피드
        val tbTopicReview = tbTopicReviewRepository.saveAll(listOf(
                DefaultObjectCreator.getTbTopicReview.apply {
                    this.reviewSeq = tbReview[0].reviewSeq!!
                    topicSeq = tbTopic.topicSeq!!
                    delYn = YnFlag.Const.N
                },
                DefaultObjectCreator.getTbTopicReview.apply {
                    this.reviewSeq = tbReview[1].reviewSeq!!
                    topicSeq = tbTopic.topicSeq!!
                    delYn = YnFlag.Const.N
                },
                DefaultObjectCreator.getTbTopicReview.apply {
                    this.reviewSeq = tbReview[2].reviewSeq!!
                    topicSeq = tbTopic.topicSeq!!
                    delYn = YnFlag.Const.N
                },
                DefaultObjectCreator.getTbTopicReview.apply {
                    this.reviewSeq = tbReview[3].reviewSeq!!
                    topicSeq = tbTopic.topicSeq!!
                    delYn = YnFlag.Const.N
                }
        ))

        employeeRepository.save(DefaultObjectCreator.getEmployee)

        tbCategoryRepository.save(getTbCategory).also {
            tbViewCategoryGroupLargeRepository.save(DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
                this.gcateCd = it.gcateCd
            }).also {
                val tbViewCategoryDivide =
                        tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
                            this.lcateCd = it.lcateCd
                        })

                tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                    dcateCd = tbViewCategoryDivide.dcateCd
                    prodNo = tbReview[0].prodNo
                })
            }
        }

        return tbRecommendReviewRepository.saveAll(listOf(
                DefaultObjectCreator.getTbRecommendReview.apply {
                    this.reviewSeq = tbReview[0].reviewSeq!!
                    regEmpNo = tbReview[0].reviewMId.toString()
                    dispStartDt = localDateTime
                    dispEndDt = localDatePlusOneDay
                },
                DefaultObjectCreator.getTbRecommendReview.apply {
                    this.reviewSeq = tbReview[1].reviewSeq!!
                    regEmpNo = tbReview[1].reviewMId.toString()
                    dispStartDt = localDateTime
                    dispEndDt = localDatePlusOneDay
                },
                DefaultObjectCreator.getTbRecommendReview.apply {
                    this.reviewSeq = tbReview[2].reviewSeq!!
                    regEmpNo = tbReview[2].reviewMId.toString()
                    dispStartDt = localDateTime
                    dispEndDt = localDatePlusOneDay
                },
                DefaultObjectCreator.getTbRecommendReview.apply {
                    this.reviewSeq = tbReview[3].reviewSeq!!
                    regEmpNo = tbReview[3].reviewMId.toString()
                    dispStartDt = localDateTime
                    dispEndDt = localDatePlusOneDay
                }
        ))
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", "토픽1")
                .checkData("[1].gcateCds", "1111-대대카테고리")
                .checkData("[2].recommendSeq", tbRecommendReview[2].recommendSeq!!.toInt())
                .checkData("[2].reviewSeq", tbRecommendReview[2].reviewSeq.toInt())
                .checkData("[2].topicName", topicName)
                .checkData("[2].gcateCds", "1111-대대카테고리")
                .checkData("[3].recommendSeq", tbRecommendReview[3].recommendSeq!!.toInt())
                .checkData("[3].reviewSeq", tbRecommendReview[3].reviewSeq.toInt())
                .checkData("[3].topicName", "토픽1")
                .checkData("[3].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간2`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", localDatePlusOneDay.toLocalDate().plusDays(-30).toString())
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[2].recommendSeq", tbRecommendReview[2].recommendSeq!!.toInt())
                .checkData("[3].recommendSeq", tbRecommendReview[3].recommendSeq!!.toInt())
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간3`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().plusDays(3).toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[2].recommendSeq", tbRecommendReview[2].recommendSeq!!.toInt())
                .checkData("[3].recommendSeq", tbRecommendReview[3].recommendSeq!!.toInt())
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간4`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", localDatePlusOneDay.toLocalDate().plusDays(-3).toString())
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().plusDays(10).toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[2].recommendSeq", tbRecommendReview[2].recommendSeq!!.toInt())
                .checkData("[3].recommendSeq", tbRecommendReview[3].recommendSeq!!.toInt())
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&사용여부`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", YnFlag.Const.Y))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", "토픽1")
                .checkData("[1].gcateCds", "1111-대대카테고리")
                .checkData("[2].recommendSeq", tbRecommendReview[2].recommendSeq!!.toInt())
                .checkData("[2].reviewSeq", tbRecommendReview[2].reviewSeq.toInt())
                .checkData("[2].topicName", topicName)
                .checkData("[2].gcateCds", "1111-대대카테고리")
                .checkData("[3].recommendSeq", tbRecommendReview[3].recommendSeq!!.toInt())
                .checkData("[3].reviewSeq", tbRecommendReview[3].reviewSeq.toInt())
                .checkData("[3].topicName", "토픽1")
                .checkData("[3].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&토픽명`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "토픽")
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", topicName)
                .checkData("[1].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&토픽번호`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        val tbTopic = tbTopicRepository.findAll()[0]
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_SEQ.name)
                        .param("searchContent", tbTopic.topicSeq.toString())
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", topicName)
                .checkData("[1].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&토픽명&사용여부`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "토픽")
                        .param("useYn", YnFlag.Const.Y))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", topicName)
                .checkData("[1].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&토픽번호&사용여부`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        val tbTopic = tbTopicRepository.findAll()[0]
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_SEQ.name)
                        .param("searchContent", tbTopic.topicSeq.toString())
                        .param("useYn", YnFlag.Const.Y))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
                .checkData("[1].recommendSeq", tbRecommendReview[1].recommendSeq!!.toInt())
                .checkData("[1].reviewSeq", tbRecommendReview[1].reviewSeq.toInt())
                .checkData("[1].topicName", topicName)
                .checkData("[1].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&대대카테고리`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        val category = getTbCategory
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("searchType", TopicFeedSearchEnumType.G_CATE_CD.name)
                        .param("searchContent", category.gcateCd.toString())
                        .param("useYn", ""))
                .andDo(MockMvcResultHandlers.print())
                .checkSize("", 4)
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].topicName", topicName)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 조회조건=전시기간&대대카테고리&사용여부`() {
        val topicName = "토픽1"
        val tbRecommendReview = getTbRecommendReview(topicName)
        val category = getTbCategory
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", localDatePlusOneDay.toLocalDate().toString())
                        .param("useYn", YnFlag.Const.Y)
                        .param("searchType", TopicFeedSearchEnumType.G_CATE_CD.name)
                        .param("searchContent", category.gcateCd.toString()))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", tbRecommendReview[0].useYn)
                .checkData("[0].recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("[0].reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("[0].regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("[0].nickname", "테스터")
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
                .checkData("[0].gcateCds", "1111-대대카테고리")
    }

    @Test
    fun `토픽 피드 리스트 조회 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2025-01-01")
                        .param("dispEndDt", "2022-01-01")
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `토픽 피드 리스트 조회 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "****-01-01")
                        .param("dispEndDt", "2***-01-01")
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_NAME.name)
                        .param("searchContent", "")
                        .param("useYn", ""))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `토픽 피드 리스트 조회 - 토픽번호를 기준으로 조회시 숫자만 들어가야 한다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt", "2025-01-01")
                        .param("searchType", TopicFeedSearchEnumType.TOPIC_SEQ.name)
                        .param("searchContent", "강아지")
                        .param("useYn", ""))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_SEARCH_CONTENT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_SEARCH_CONTENT.message)))
    }

    @Test
    fun `토픽 피드 상세 조회`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .headers(header))
                .andDo(MockMvcResultHandlers.print())
                .checkData("priority", 1)
                .checkData("dispStartDt",
                           tbRecommendReview[0].dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("dispEndDt",
                           tbRecommendReview[0].dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("useYn", tbRecommendReview[0].useYn)
                .checkData("recommendSeq", tbRecommendReview[0].recommendSeq!!.toInt())
                .checkData("reviewSeq", tbRecommendReview[0].reviewSeq.toInt())
                .checkData("regEmpNm", tbRecommendReview[0].regEmpNm)
                .checkData("chgEmpNm", tbRecommendReview[0].chgEmpNm)
                .checkData("regDt", "2020-08-07 15:37")
                .checkData("chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `토픽 피드 상세 조회 실패 - 데이터가 없으시 에러 발생`() {
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/topic/feeds/{recommendSeq}",
                                           BigInteger.valueOf(100000000))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_REVIEW.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_REVIEW.message)))
    }

    @Test
    fun `토픽 피드 추천 저장`() {
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbReview.reviewSeq!!
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "토픽 피드 추천 정보 저장이 정상적으로 완료되었습니다.")

        val findByTbRecommendReview = tbRecommendReviewRepository.findAll()[0]

        assertEquals(findByTbRecommendReview.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTbRecommendReview.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTbRecommendReview.priority, 2.toLong())
        assertEquals(findByTbRecommendReview.reviewSeq, tbReview.reviewSeq)
        assertEquals(findByTbRecommendReview.useYn, YnFlag.Const.N)
        assertEquals(findByTbRecommendReview.chgEmpNm, "홍길동")
        assertEquals(findByTbRecommendReview.chgEmpNo, "2010100001")
    }

    @Test
    fun `토픽 피드 추천 저장 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = 100.toBigInteger()
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `토픽 피드 추천 저장 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = 100.toBigInteger()
            dispStartDt = "****-01-01 11:00"
            dispEndDt = "$%^^-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `토픽 피드 추천 저장 실패 - 리뷰 정보가 없을시 에러발생`() {
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = 10000000.toBigInteger()
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_REVIEW.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_REVIEW.message)))
    }

    @Test
    fun `토픽 피드 추천 저장 실패 - 토픽피드 추천 관리의 리뷰번호는 중복으로 저장할 수 없다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbRecommendReview[0].reviewSeq
            dispStartDt = "2010-01-01 11:00"
            dispEndDt = "2022-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED.message)))
    }

    @Test
    fun `토픽 피드 추천 저장 실패 - 직원정보가 없을시 에러 발생`() {
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        employeeRepository.deleteAll()
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbReview.reviewSeq!!
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/topic/feed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))
    }

    @Test
    fun `토픽 피드 추천 수정`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbReview.reviewSeq!!
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "토픽 피드 추천 정보 변경이 정상적으로 완료되었습니다.")

        val findByTbRecommendReview = tbRecommendReviewRepository.findAll().get(0)

        assertEquals(findByTbRecommendReview.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTbRecommendReview.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTbRecommendReview.priority, 2.toLong())
        assertEquals(findByTbRecommendReview.reviewSeq, tbReview.reviewSeq)
        assertEquals(findByTbRecommendReview.useYn, YnFlag.Const.N)
        assertEquals(findByTbRecommendReview.chgEmpNm, "홍길동")
        assertEquals(findByTbRecommendReview.chgEmpNo, "2010100001")
    }

    @Test
    fun `토픽 피드 추천 수정 - 전시순서`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbReview.reviewSeq!!
            priority = 2
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "토픽 피드 추천 정보 변경이 정상적으로 완료되었습니다.")

        val findByTbRecommendReview = tbRecommendReviewRepository.findAll()[0]

        assertEquals(findByTbRecommendReview.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTbRecommendReview.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTbRecommendReview.priority, 2.toLong())
        assertEquals(findByTbRecommendReview.reviewSeq, tbReview.reviewSeq)
        assertEquals(findByTbRecommendReview.useYn, YnFlag.Const.N)
        assertEquals(findByTbRecommendReview.chgEmpNm, "홍길동")
        assertEquals(findByTbRecommendReview.chgEmpNo, "2010100001")
    }

    @Test
    fun `토픽 피드 추천 수정 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `토픽 피드 추천 수정 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            dispStartDt = "****-01-01 11:00"
            dispEndDt = "!@#$-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `토픽 피드 추천 수정 실패 - 리뷰 정보가 없을시 에러발생`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = 1000000.toBigInteger()
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_REVIEW.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_REVIEW.message)))
    }

    @Test
    fun `토픽 피드 추천 수정 실패 - 토픽피드 추천 관리의 리뷰번호는 중복으로 저장할 수 없다`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbRecommendReview[1].reviewSeq
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED.message)))
    }

    @Test
    fun `토픽 피드 추천 수정 실패 - 직원정보가 없을시 에러 발생`() {
        val tbRecommendReview = getTbRecommendReview("토픽1")
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        employeeRepository.deleteAll()
        val reviewTopicFeedModifyParam = getReviewTopicFeedModifyParam.apply {
            reviewSeq = tbReview.reviewSeq!!
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/topic/feed/{recommendSeq}",
                                           tbRecommendReview[0].recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewTopicFeedModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))

    }

    @Test
    fun `카테고리 토픽피드 파일 읽어 저장`() {
        val filePathName = "src/test/resources/data/review/feed/review_feed_sample.csv"
        writeCSV(4, filePathName)
        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/admin/topic/feed/upload")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File(filePathName))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json"))
                .checkData("uploadDataResultCount", 4)
    }

    @Test
    fun `카테고리 토픽피드 과거 데이터 삭제`() {
        val filePathName = "src/test/resources/data/review/feed/review_feed_sample.csv"
        val categoryList = mutableListOf<TbCategory>()
        val reviewList = mutableListOf<TbReview>()
        for (i in 1..3) {
            categoryList.add(getTbCategory.apply {
                gcateCd = i.toLong()
            })
            reviewList.add(getTbReview)
        }
        tbCategoryRepository.saveAll(categoryList)
        tbReviewRepository.saveAll(reviewList)
        tbCategoryRecommendReviewRepository.saveAll(
                listOf<TbCategoryRecommendReview>(
                        TbCategoryRecommendReview(generationNo = 1,
                                                  gcateCd = categoryList.get(0).gcateCd,
                                                  reviewSeq = reviewList.get(0).reviewSeq!!,
                                                  regDt = localDateTime),
                        TbCategoryRecommendReview(generationNo = 2,
                                                  gcateCd = categoryList.get(1).gcateCd,
                                                  reviewSeq = reviewList.get(1).reviewSeq!!,
                                                  regDt = localDateTime),
                        TbCategoryRecommendReview(generationNo = 3,
                                                  gcateCd = categoryList.get(2).gcateCd,
                                                  reviewSeq = reviewList.get(2).reviewSeq!!,
                                                  regDt = localDateTime)
                ))

        writeCSV(4, filePathName)
        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/admin/topic/feed/upload")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File(filePathName))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json"))


        assertEquals(tbCategoryRecommendReviewRepository.findAll().count(), 5)

    }


    @Test
    fun `카테고리  토픽피드 파일 읽어 저장 실패 - row에 숫자 말고 다른값이 type이 존재`() {
        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/admin/topic/feed/upload")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File("src/test/resources/data/review/feed/review_feed_fail_sample.csv"))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_ROW_EXCEPTION.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_ROW_EXCEPTION.message)))
    }

    @Test
    fun `카테고리  토픽피드 파일 읽어 저장 실패 - column이 3개이상`() {
        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/admin/topic/feed/upload")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File("src/test/resources/data/review/feed/review_feed_fail_sample2.csv"))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_COLUMN_EXCEPTION.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_COLUMN_EXCEPTION.message)))
    }

    @Test
    fun `카테고리 토픽피드 파일 읽어 저장 실패 - row count가 501개가 이상`() {
        val filePathName = "src/test/resources/data/review/feed/review_feed_fail_sample3.csv"
        writeCSV(502, filePathName)
        mvc
                .perform(MockMvcRequestBuilders
                                 .multipart("/admin/topic/feed/upload")
                                 .file(MockMultipartFile("file",
                                                         FileInputStream(File(filePathName))
                                 ))
                                 .contentType("application/x-www-form-urlencoded;application/json;charset=UTF-8")
                                 .header("Accept", "application/json"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_LIMIT_READ_FAIL_EXCEPTION.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.POST_CSV_FILE_LIMIT_READ_FAIL_EXCEPTION.message)))
    }

    private fun writeCSV(makeRowCount: Int, filePathName: String) {
        val categoryList = mutableListOf<TbCategory>()
        val reviewList = mutableListOf<TbReview>()
        for (i in 1..makeRowCount) {
            categoryList.add(getTbCategory.apply {
                gcateCd = i.toLong()
            })
            reviewList.add(getTbReview)
        }
        val csv = File(filePathName)
        var bw: BufferedWriter? = null
        tbCategoryRepository.saveAll(categoryList)
        tbReviewRepository.saveAll(reviewList)

        try {
            bw = BufferedWriter(FileWriter(csv, true))

            // 파일 내용 초기화
            val pw = PrintWriter(filePathName)
            pw.close()

            var aData = ""
            aData = "gcate_cd" + "," + "review_seq"
            bw.write(aData)
            bw.newLine()
            for (i in 0 until categoryList.size) {
                var aData = ""
                aData = categoryList.get(i).gcateCd.toString() + "," + reviewList.get(i).reviewSeq.toString()
                bw.write(aData)
                bw.newLine()
            }
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            try {
                if (bw != null) {
                    bw.flush()
                    bw.close()
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}