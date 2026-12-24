package com.wemakeprice.review.api.admin.follow.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendModifyParam
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendUser
import com.wemakeprice.review.dao.wmp_review.repository.TbRecommendUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toLocalDateTime
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals

class AdminFollowRecommendControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbRecommendUserRepository: TbRecommendUserRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var employeeRepository: EmployeeRepository

    private val localDateTime =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)).toDate()
    private val localDatePlusOneDay =
            LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)).toDate()
    private val dispStartDt =
            LocalDateTime.now().plusDays(-10).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()
    private val dispEndDt =
            LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()
    private val getReviewFollowRecommendModifyParam = ReviewFollowRecommendModifyParam(
            dispStartDt = dispStartDt,
            dispEndDt = dispEndDt,
            followMId = 0.toLong(),
            priority = 2,
            useYn = YnFlag.Const.N)

    @Before
    fun resetApiMock() {
        tbRecommendUserRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        employeeRepository.deleteAllInBatch()
    }

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.ACCOUNT_ID, "2010100001")
    }

    fun getTbRecommendUser(mId: Long): TbRecommendUser {
        var tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { this.mId = mId })
        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply { reviewMId = 11 })
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        return tbRecommendUserRepository.save(DefaultObjectCreator.getTbRecommendUser.apply {
            this.dispStartDt = localDateTime
            this.dispEndDt = localDatePlusOneDay
            user = tbUser
        })
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간2`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", localDateTime.toLocalDateTime()
                                .plusDays(-3)
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간3`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", localDateTime.toLocalDateTime()
                                .plusDays(-3)
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .plusDays(3)
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간4`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", localDateTime.toLocalDateTime()
                                .plusDays(-20)
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }


    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간&mId`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("searchType", "MID")
                        .param("searchContent", "11"))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간&닉네임`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("searchType", "NICKNAME")
                        .param("searchContent", "테스터"))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간&mId&사용여부`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("searchType", "MID")
                        .param("searchContent", "11")
                        .param("useYn", YnFlag.Const.Y))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 - 조회조건=전시기간&닉네임&t사용여부`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("searchType", "NICKNAME")
                        .param("searchContent", "테스터")
                        .param("useYn", YnFlag.Const.Y))
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].mid", 11)
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].feedCount", 2)
                .checkData("[0].regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("[0].chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("[0].nickname", tbRecommendUser.user.nickname)
                .checkData("[0].regDt", "2020-08-07 15:37")
                .checkData("[0].chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 리스트 조회 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다(yyyy-mm-dd)`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "20^5-01-01")
                        .param("dispEndDt", "20@2-01-01"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `팔로우 추천 리스트 조회 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2025-01-01")
                        .param("dispEndDt", "2022-01-01"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `팔로우 추천 상세 조회`() {
        var tbRecommendUser = getTbRecommendUser(11L)

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .headers(header))
                .andDo(MockMvcResultHandlers.print())
                .checkData("priority", 1)
                .checkData("dispStartDt",
                           tbRecommendUser.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("dispEndDt",
                           tbRecommendUser.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("mid", 11)
                .checkData("useYn", YnFlag.Const.Y)
                .checkData("regEmpNm", tbRecommendUser.regEmpNm)
                .checkData("chgEmpNm", tbRecommendUser.chgEmpNm)
                .checkData("nickname", tbRecommendUser.user.nickname)
                .checkData("regDt", "2020-08-07 15:37")
                .checkData("chgDt", "2020-08-07 15:37")
    }

    @Test
    fun `팔로우 추천 상세 조회 실패 - 팔로우추천 데이터가 없을시`() {
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/follow/recommendations/{recommendSeq}",
                                           10000000.toBigInteger())
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_USER.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_USER.message)))
    }

    @Test
    fun `팔로우 추천 저장`() {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 11 })
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbUser.mId
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/follow/recommendation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "팔로추 추천 정보 저장이 정상적으로 완료되었습니다.")

        var findByTbRecommendUser = tbRecommendUserRepository.findAll().get(0)

        assertEquals(findByTbRecommendUser.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTbRecommendUser.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTbRecommendUser.priority, 2.toLong())
        assertEquals(findByTbRecommendUser.useYn, YnFlag.Const.N)
        assertEquals(findByTbRecommendUser.chgEmpNm, "홍길동")
        assertEquals(findByTbRecommendUser.chgEmpNo, "2010100001")
    }

    @Test
    fun `팔로우 추천 저장 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 11 })
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbUser.mId
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/follow/recommendation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `팔로우 추천 저장 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 11 })
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbUser.mId
            dispStartDt = "****-01-01 11:00"
            dispEndDt = "!@#$-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/follow/recommendation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `팔로우 추천 저장 실패 - mid는 중복으로 저장할 수 없다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/follow/recommendation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND.message)))
    }

    @Test
    fun `팔로우 추천 저장 실패 - 직원정보가 없을시 에러 발생`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = 11 })
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbUser.mId
        }
        employeeRepository.deleteAll()

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/follow/recommendation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))
    }

    @Test
    fun `팔로우 추천 수정`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "팔로추 추천 정보 변경이 정상적으로 완료되었습니다.")

        var findByTbRecommendUser = tbRecommendUserRepository.findAll().get(0)

        assertEquals(findByTbRecommendUser.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTbRecommendUser.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTbRecommendUser.priority, 2.toLong())
        assertEquals(findByTbRecommendUser.useYn, YnFlag.Const.N)
        assertEquals(findByTbRecommendUser.chgEmpNm, "홍길동")
        assertEquals(findByTbRecommendUser.chgEmpNo, "2010100001")
    }


    @Test
    fun `팔로우 추천 수정 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `팔로우 추천 수정 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
            dispStartDt = "!@#$-01-01 11:00"
            dispEndDt = "****-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `팔로우 추천 수정 실패 - 수정할 TbRecommendUser 데이터가 없을시 에러 발생`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
        }
        tbRecommendUserRepository.delete(tbRecommendUser)

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_USER.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_RECOMMEND_USER.message)))
    }

    @Test
    fun `팔로우 추천 수정 -mid는 중복으로 저장할 수 없다`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        val tbRecommendUser2 = getTbRecommendUser(12L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser2.user.mId
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND.message)))
    }

    @Test
    fun `팔로우 추천 수정 실패 - 직원정보가 없을시 에러 발생`() {
        val tbRecommendUser = getTbRecommendUser(11L)
        var reviewFollowRecommendModifyParam = getReviewFollowRecommendModifyParam.apply {
            followMId = tbRecommendUser.user.mId
        }
        employeeRepository.deleteAll()

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/follow/recommendation/{recommendSeq}",
                                           tbRecommendUser.recommendSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewFollowRecommendModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))
    }
}