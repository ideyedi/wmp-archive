package com.wemakeprice.review.api.admin.topic.v4.channel

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicModifyParam
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbTopicRepository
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

class AdminChannelTopicControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var employeeRepository: EmployeeRepository

    private val localDatePlusOneDay =
            LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN)).toDate()
    private val dispStartDt =
            LocalDateTime.now().plusDays(-10).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()
    private val dispEndDt =
            LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString()

    private val getReviewChannelTopicModifyParam = ReviewChannelTopicModifyParam(
            dispStartDt = dispStartDt,
            dispEndDt = dispEndDt,
            topicName = "토픽",
            priority = 2,
            useYn = YnFlag.Const.N)

    @Before
    fun resetApiMock() {
        tbTopicRepository.deleteAllInBatch()
        employeeRepository.deleteAllInBatch()
    }

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.ACCOUNT_ID, "2010100001")
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간2`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .plusDays(-3)
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간3`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .plusDays(3)
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간4`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2021-12-30")
                        .param("dispEndDt", "2022-01-02"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.Y)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간&사용여부`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("useYn", YnFlag.Const.N))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.N)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간&토픽명`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("topicName", "토픽"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.N)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 리스트 조회 - 조회조건=전시기간&사용여부&토픽명`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-01-01")
                        .param("dispEndDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("topicName", "토픽")
                        .param("useYn", YnFlag.Const.N))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0].topicName", "토픽1")
                .checkData("[0].priority", 1)
                .checkData("[0].dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].useYn", YnFlag.Const.N)
                .checkData("[0].regEmpNm", "테스트등록자")
                .checkData("[0].chgEmpNm", "테스트수정자")
                .checkData("[0].regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("[0].chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 조회 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt",
                               localDatePlusOneDay.toLocalDateTime()
                                       .format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .param("dispEndDt", "2022-01-01")
                        .param("topicName", "토픽")
                        .param("useYn", YnFlag.Const.N))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `채널 토픽 조회 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics")
                        .headers(header)
                        .param("dispStartDt", "2022-@@_!!")
                        .param("dispEndDt", "2022-01-01")
                        .param("topicName", "토픽")
                        .param("useYn", YnFlag.Const.N))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `채널 토픽 상세 조회`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics/{topicSeq}",
                                           tbTopic.topicSeq!!)
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("topicName", "토픽1")
                .checkData("priority", 1)
                .checkData("dispStartDt",
                           tbTopic.dispStartDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("dispEndDt",
                           tbTopic.dispEndDt.toLocalDateTime()
                                   .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("useYn", YnFlag.Const.N)
                .checkData("regEmpNm", "테스트등록자")
                .checkData("chgEmpNm", "테스트수정자")
                .checkData("regDt", tbTopic.regDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .checkData("chgDt", tbTopic.chgDt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }

    @Test
    fun `채널 토픽 상세 조회 실패시 에러 발생`() {
        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topics/{topicSeq}",
                                           1000000.toBigInteger())
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_CHANNEL_TOPIC.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_CHANNEL_TOPIC.message)))
    }

    @Test
    fun `채널 토픽 저장`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "채널토픽 정보 저장이 정상적으로 완료되었습니다.")
        val findByTopic = tbTopicRepository.findAll().get(0)

        assertEquals(findByTopic.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTopic.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTopic.topicName, "토픽")
        assertEquals(findByTopic.priority, 2.toLong())
        assertEquals(findByTopic.useYn, YnFlag.Const.N)
        assertEquals(findByTopic.chgEmpNm, "홍길동")
        assertEquals(findByTopic.chgEmpNo, "2010100001")
    }

    @Test
    fun `채널 토픽 저장 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            dispEndDt = "****-01-01 16:00"
            dispStartDt = "20@@-05-05 16:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 중복된 토픽명을 저장할 수 없다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = tbTopic.topicName
            priority = 2
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 토픽명에 이모지를 포함할 수 없다`() {
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "🥰🤯123"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 토픽명은 8글자 이하여야 한다`() {
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "123456789"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_TOPIC_NAME_LENGTH.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_TOPIC_NAME_LENGTH.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 토픽명은 띄어쓰기가 없어야 한다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "1  2  9"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header)).andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_BLANK.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_BLANK.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 토픽명은 특수문자가 없어야 한다`() {
        employeeRepository.save(DefaultObjectCreator.getEmployee)

        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "*^^*"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_SPECIAL_MESSAGE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_SPECIAL_MESSAGE.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `채널 토픽 저장 실패 - 직원정보가 없을시 에러 발생`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam

        mvc.perform(
                MockMvcRequestBuilders.post("/admin/channel/topic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))
    }

    @Test
    fun `채널 토픽 수정`() {
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic)
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "토픽수정"
            priority = 1
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "채널토픽 정보 변경이 정상적으로 완료되었습니다.")

        val findByTopic = tbTopicRepository.findByTopicSeq(tbTopic.topicSeq!!)!!
        assertEquals(findByTopic.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTopic.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTopic.topicName, "토픽수정")
        assertEquals(findByTopic.priority, 1.toLong())
        assertEquals(findByTopic.useYn, YnFlag.Const.N)
        assertEquals(findByTopic.chgEmpNm, "홍길동")
        assertEquals(findByTopic.chgEmpNo, "2010100001")
    }

    @Test
    fun `채널 토픽 수정 - 전시순서`() {
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic)
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = tbTopic.topicName
            priority = 1
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("result", "success")
                .checkData("message", "채널토픽 정보 변경이 정상적으로 완료되었습니다.")

        val findByTopic = tbTopicRepository.findByTopicSeq(tbTopic.topicSeq!!)!!
        assertEquals(findByTopic.dispStartDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispStartDt)
        assertEquals(findByTopic.dispEndDt.toLocalDateTime()
                             .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), dispEndDt)
        assertEquals(findByTopic.topicName, reviewChannelTopicModifyParam.topicName)
        assertEquals(findByTopic.priority, 1.toLong())
        assertEquals(findByTopic.useYn, YnFlag.Const.N)
        assertEquals(findByTopic.chgEmpNm, "홍길동")
        assertEquals(findByTopic.chgEmpNo, "2010100001")
    }


    @Test
    fun `채널 토픽 수정 실패 - 중복된 토픽명을 저장할 수 없다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        val tbTopic2 = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
            topicName = "TEST"
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = tbTopic2.topicName
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 전시 시작일자와 종료일자는 날짜형태로 전달해야된다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            dispStartDt = "2022-33-!! 11:00"
            dispEndDt = "*&**-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_DATE.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 토픽명에 이모지를 포함할 수 없다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "🥰🤯123"
        }

        mvc.perform(MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                               tbTopic.topicSeq)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                            .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_EMOJI.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 토픽명은 8글자 이하여야 한다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 10
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "123456789"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_TOPIC_NAME_LENGTH.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_VALID_TOPIC_NAME_LENGTH.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 토픽명은 띄어쓰기가 없어야 한다`() {
        val tbTopic = DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
        }.also {
            tbTopicRepository.save(it)
        }
        employeeRepository.save(DefaultObjectCreator.getEmployee)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            topicName = "토픽  수정"
            priority = 1
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_BLANK.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_BLANK.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 전시 시작일자는 전시 종료일자보다 전이거나 같아야 한다`() {
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam.apply {
            dispStartDt = "2022-01-01 11:00"
            dispEndDt = "2010-01-01 11:00"
        }

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_DISPSTARTDT_IS_BEFORE_DISPENDDT.message)))
    }

    @Test
    fun `채널 토픽 수정 실패 - 직원정보가 없을시 에러 발생`() {
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic)
        var reviewChannelTopicModifyParam = getReviewChannelTopicModifyParam

        mvc.perform(
                MockMvcRequestBuilders.put("/admin/channel/topic/{topicSeq}",
                                           tbTopic.topicSeq)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectMapper().writeValueAsString(reviewChannelTopicModifyParam))
                        .headers(header))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail",
                                                          Matchers.`is`(ResponseCode.NOT_FOUND_EMPLOYEE.message)))
    }

    @Test
    fun `채널 토픽명 리스트 조회`() {
        DefaultObjectCreator.getTbTopic.apply {
        }.also {
            tbTopicRepository.save(it)
        }
        DefaultObjectCreator.getTbTopic.apply {
            topicName = "토픽2"
        }.also {
            tbTopicRepository.save(it)
        }
        DefaultObjectCreator.getTbTopic.apply {
            topicName = "토픽3"
        }.also {
            tbTopicRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/channel/topic/names"))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("[0]", "토픽1")
                .checkData("[1]", "토픽2")
                .checkData("[2]", "토픽3")
    }

}