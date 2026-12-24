package com.wemakeprice.review.api.admin.survey.question

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.api.admin.survey.AdminSurveyTestData
import com.wemakeprice.review.api.admin.survey.question.dto.SurveyQuestion
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrObjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrSubjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionHistoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.HistoryAction
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.version
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.fail

class AdminSurveyQuestionControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionHistoryRepository: TbSurveyQuestionHistoryRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrSubjectiveRepository: TbSurveyQuestionAttrSubjectiveRepository

    @Autowired
    private lateinit var tbSurveyQuestionAttrObjectiveRepository: TbSurveyQuestionAttrObjectiveRepository

    @Autowired
    private lateinit var adminSurveyTestData: AdminSurveyTestData

    private val prefix = "/admin/survey/question"

    private val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.EMPLOYEE_NUMBER, "2010100001")
        add(AdminHeaderKey.EMPLOYEE_NAME, "홍길동")
        add(AdminHeaderKey.EMPLOYEE_EMAIL, "user@example.com")
    }

    fun cleanUp() {
        adminSurveyTestData.cleanUp()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @Test
    fun `고객질문 - 객관식`() {
        adminSurveyTestData.dataSetup()

        val searchName = "사이즈"
        mvc
                .perform(RestDocumentationRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.CUSTOMER)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 3)
                .checkData("questionList[0].name", searchName)
                .checkData("questionList[0].managedName", "사이즈_여성의류")
                .checkData("questionList[0].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[0].objectiveValues", "44/55/66/77/88/99~")
                .checkData("questionList[0].subjectiveValues", "")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
                .checkData("questionList[1].name", searchName)
                .checkData("questionList[1].managedName", "사이즈_남성의류")
                .checkData("questionList[1].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[1].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[1].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[1].objectiveValues", "S/M/L/XL/XXL/XXL~")
                .checkData("questionList[1].subjectiveValues", "")
                .checkData("questionList[1].useYn", YnFlag.Const.Y)
                .checkData("questionList[2].name", searchName)
                .checkData("questionList[2].managedName", "사이즈_신발")
                .checkData("questionList[2].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[2].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[2].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[2].objectiveValues", "220/230/240/250/260/270~")
                .checkData("questionList[2].subjectiveValues", "")
                .checkData("questionList[2].useYn", YnFlag.Const.Y)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-question-search-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                RequestDocumentation.pathParameters(
                                        parameterWithName("surveyType").description("""`서베이 타입` +
                                            - PRODUCT : 상품질문 +
                                            - CUSTOMER : 고객질문 +
                                        """.trimIndent())
                                ),
                                RequestDocumentation.requestParameters(
                                        parameterWithName("name").description("질문명")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.questionCount")
                                                .version(API_VERSION_2_1).description("질문 개수"),
                                        fieldWithPath("data.questionList[]")
                                                .version(API_VERSION_2_1).description("질문 리스트"),
                                        fieldWithPath("data.questionList[].questionSeq")
                                                .version(API_VERSION_2_1).description("질문Seq"),
                                        fieldWithPath("data.questionList[].name")
                                                .version(API_VERSION_2_1).description("질문명"),
                                        fieldWithPath("data.questionList[].managedName")
                                                .version(API_VERSION_2_1).description("관리질문명"),
                                        fieldWithPath("data.questionList[].typeCd")
                                                .version(API_VERSION_2_1).description("""`질문타입` +
                                                    - PRODUCT : 상품질문 +
                                                    - CUSTOMER : 고객질문 +
                                                """.trimIndent()),
                                        fieldWithPath("data.questionList[].inputTypeCd")
                                                .version(API_VERSION_2_1).description("""`질문유형` +
                                                    - OBJECTIVE : 객관식 +
                                                    - SUBJECTIVE : 주관식 +
                                                    - RATING : 별점형 +
                                                """.trimIndent()),
                                        fieldWithPath("data.questionList[].inputTypeText")
                                                .version(API_VERSION_2_1).description("질문유형 텍스트"),
                                        fieldWithPath("data.questionList[].objectiveValues")
                                                .version(API_VERSION_2_1).description("객관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.questionList[].subjectiveValues")
                                                .version(API_VERSION_2_1).description("주관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.questionList[].useYn")
                                                .version(API_VERSION_2_1).description("사용여부(y/n)"),
                                        fieldWithPath("data.questionList[].priority")
                                                .version(API_VERSION_2_1).description("정렬우선순위")
                                )
                        )
                )
    }

    @Test
    fun `고객질문 - 주관식`() {
        adminSurveyTestData.dataSetup()

        val searchName = "키"
        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.CUSTOMER)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 1)
                .checkData("questionList[0].name", searchName)
                .checkData("questionList[0].managedName", searchName)
                .checkData("questionList[0].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.SUBJECTIVE)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.SUBJECTIVE_TEXT)
                .checkData("questionList[0].objectiveValues", "")
                .checkData("questionList[0].subjectiveValues", "100/300/cm")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
    }

    @Test
    fun `고객질문 - 전체 리스트`() {
        adminSurveyTestData.dataSetup()

        val searchName = "ALL"
        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.CUSTOMER)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 5)
                .checkData("questionList[0].name", "착용감")
                .checkData("questionList[0].managedName", "스키니_착용감")
                .checkData("questionList[0].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[0].objectiveValues", "아주 좋아요/보통이에요/별로에요")
                .checkData("questionList[0].subjectiveValues", "")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
                .checkData("questionList[1].name", "사이즈")
                .checkData("questionList[1].managedName", "사이즈_여성의류")
                .checkData("questionList[1].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[1].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[1].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[1].objectiveValues", "44/55/66/77/88/99~")
                .checkData("questionList[1].subjectiveValues", "")
                .checkData("questionList[1].useYn", YnFlag.Const.Y)
                .checkData("questionList[2].name", "사이즈")
                .checkData("questionList[2].managedName", "사이즈_남성의류")
                .checkData("questionList[2].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[2].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[2].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[2].objectiveValues", "S/M/L/XL/XXL/XXL~")
                .checkData("questionList[2].subjectiveValues", "")
                .checkData("questionList[2].useYn", YnFlag.Const.Y)
                .checkData("questionList[3].name", "사이즈")
                .checkData("questionList[3].managedName", "사이즈_신발")
                .checkData("questionList[3].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[3].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[3].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[3].objectiveValues", "220/230/240/250/260/270~")
                .checkData("questionList[3].subjectiveValues", "")
                .checkData("questionList[3].useYn", YnFlag.Const.Y)
                .checkData("questionList[4].name", "키")
                .checkData("questionList[4].managedName", "키")
                .checkData("questionList[4].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("questionList[4].inputTypeCd", SurveyInputType.Constants.SUBJECTIVE)
                .checkData("questionList[4].inputTypeText", SurveyInputType.Constants.SUBJECTIVE_TEXT)
                .checkData("questionList[4].objectiveValues", "")
                .checkData("questionList[4].subjectiveValues", "100/300/cm")
                .checkData("questionList[4].useYn", YnFlag.Const.Y)
    }

    @Test
    fun `상품질문 - 지문형`() {
        adminSurveyTestData.dataSetup()

        val searchName = "사이즈"
        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 1)
                .checkData("questionList[0].name", searchName)
                .checkData("questionList[0].managedName", searchName)
                .checkData("questionList[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[0].objectiveValues", "예상보다 커요/정사이즈예요/예상보다 작아요")
                .checkData("questionList[0].subjectiveValues", "")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
    }

    @Test
    fun `상품질문 - 별점형`() {
        adminSurveyTestData.dataSetup()

        val searchName = "시설"
        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 1)
                .checkData("questionList[0].name", searchName)
                .checkData("questionList[0].managedName", searchName)
                .checkData("questionList[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.RATING)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.RATING_TEXT)
                .checkData("questionList[0].objectiveValues", "")
                .checkData("questionList[0].subjectiveValues", "")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
    }

    @Test
    fun `상품질문 - 전체 리스트`() {
        adminSurveyTestData.dataSetup()

        val searchName = "ALL"
        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search/{surveyType}", SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("name", searchName))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("questionCount", 4)
                .checkData("questionList[0].name", "사이즈")
                .checkData("questionList[0].managedName", "사이즈")
                .checkData("questionList[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[0].objectiveValues", "예상보다 커요/정사이즈예요/예상보다 작아요")
                .checkData("questionList[0].subjectiveValues", "")
                .checkData("questionList[0].useYn", YnFlag.Const.Y)
                .checkData("questionList[1].name", "색상")
                .checkData("questionList[1].managedName", "색상")
                .checkData("questionList[1].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[1].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[1].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[1].objectiveValues", "화면보다 밝아요/화면과 같아요/화면보다 어두워요")
                .checkData("questionList[1].subjectiveValues", "")
                .checkData("questionList[1].useYn", YnFlag.Const.Y)
                .checkData("questionList[2].name", "편리성")
                .checkData("questionList[2].managedName", "편리성")
                .checkData("questionList[2].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[2].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("questionList[2].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("questionList[2].objectiveValues", "사용하기 편리해요/보통이에요/사용하기 불편해요")
                .checkData("questionList[2].subjectiveValues", "")
                .checkData("questionList[2].useYn", YnFlag.Const.Y)
                .checkData("questionList[3].name", "시설")
                .checkData("questionList[3].managedName", "시설")
                .checkData("questionList[3].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("questionList[3].inputTypeCd", SurveyInputType.Constants.RATING)
                .checkData("questionList[3].inputTypeText", SurveyInputType.Constants.RATING_TEXT)
                .checkData("questionList[3].objectiveValues", "")
                .checkData("questionList[3].subjectiveValues", "")
                .checkData("questionList[3].useYn", YnFlag.Const.Y)
    }

    @Test
    fun `관리 질문명 중복검사 - 사이즈_여성의류`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(RestDocumentationRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/{surveyType}/existManagedName",
                                      SurveyType.Constants.CUSTOMER)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("managedName", "사이즈_여성의류"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExists", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-question-existManagedName-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                RequestDocumentation.pathParameters(
                                        parameterWithName("surveyType").description("""`서베이 타입` +
                                            - PRODUCT : 상품질문 +
                                            - CUSTOMER : 고객질문 +
                                        """.trimIndent())
                                ),
                                RequestDocumentation.requestParameters(
                                        parameterWithName("managedName").description("관리질문명")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.isExists")
                                                .version(API_VERSION_2_1).description("질문명 중복 여부")
                                )
                        )
                )
    }

    @Test
    fun `관리 질문명 중복검사 - 사이즈`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/{surveyType}/existManagedName",
                                      SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("managedName", "사이즈"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExists", true)
    }

    @Test
    fun `관리 질문명 중복검사 - 색상`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/{surveyType}/existManagedName",
                                      SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("managedName", "색상"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExists", true)
    }

    @Test
    fun `관리 질문명 중복검사 - 인성`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/{surveyType}/existManagedName",
                                      SurveyType.Constants.PRODUCT)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("managedName", "인성"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isExists", false)
    }

    @Test
    fun `상품질문 등록 - 지문형 - 보습력`() {
        adminSurveyTestData.dataSetup()

        val questionName = "보습력"
        mvc
                .perform(RestDocumentationRequestBuilders
                                 .post("$prefix/$API_VERSION_2_1/product")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(SurveyQuestion.ProductRegisterParam(
                                         name = questionName,
                                         inputType = SurveyInputType.OBJECTIVE,
                                         itemValue = "촉촉해요/중간정도에요/건조해요".split("/"),
                                         useYn = YnFlag.Const.Y
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-question-product-write-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                PayloadDocumentation.requestFields(
                                        fieldWithPath("name").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("질문명"),
                                        fieldWithPath("inputType").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("질문유형"),
                                        fieldWithPath("itemValue").type(JsonFieldType.ARRAY)
                                                .version(API_VERSION_2_1).description("질문항목"),
                                        fieldWithPath("useYn").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("사용여부")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.isSuccess")
                                                .version(API_VERSION_2_1).description("질문 등록 결과")
                                )
                        )
                )

        tbSurveyQuestionRepository.findByManagedName(questionName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionName, tsq.managedName, "managedName")
            assertEquals(SurveyType.PRODUCT.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.OBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.regEmpNo, "regEmpNo")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeqOrderByAttrSeqAsc(tsq.questionSeq!!).run {
                assertEquals(3, count(), "지문형 항목 개수")

                forEachIndexed { idx, it ->
                    when (idx) {
                        0 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("촉촉해요", it.itemValue, "itemValue")
                        }
                        1 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("중간정도에요", it.itemValue, "itemValue")
                        }
                        2 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("건조해요", it.itemValue, "itemValue")
                        }
                        else -> {
                            fail("unknown objective value")
                        }
                    }
                }
            }

            assertNull(tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(tsq.questionSeq!!), "주관식 항목 개수")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.CREATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `상품질문 등록 - 별점형 - 가격`() {
        adminSurveyTestData.dataSetup()

        val questionName = "가격"
        mvc
                .perform(MockMvcRequestBuilders
                                 .post("$prefix/$API_VERSION_2_1/product")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(SurveyQuestion.ProductRegisterParam(
                                         name = questionName,
                                         inputType = SurveyInputType.RATING,
                                         itemValue = listOf(""),
                                         useYn = YnFlag.Const.Y
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)

        tbSurveyQuestionRepository.findByManagedName(questionName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionName, tsq.managedName, "managedName")
            assertEquals(SurveyType.PRODUCT.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.RATING.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.regEmpNo, "regEmpNo")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq(tsq.questionSeq!!).run {
                assertEquals(0, count(), "별점형 항목 개수")
            }

            assertNull(tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(tsq.questionSeq!!), "주관식 항목 개수")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.CREATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객질문 등록 - 객관식 - 신발_발볼`() {
        adminSurveyTestData.dataSetup()

        val questionName = "발볼"
        val questionManagedName = "신발_발볼"
        mvc
                .perform(RestDocumentationRequestBuilders
                                 .post("$prefix/$API_VERSION_2_1/customer")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(SurveyQuestion.CustomerRegisterParam(
                                         name = questionName,
                                         managedName = questionManagedName,
                                         inputType = SurveyInputType.OBJECTIVE,
                                         itemValue = "넓음/보통/좁음".split("/"),
                                         useYn = YnFlag.Const.Y
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-question-customer-write-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                PayloadDocumentation.requestFields(
                                        fieldWithPath("name").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("질문명"),
                                        fieldWithPath("managedName").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("관리질문명"),
                                        fieldWithPath("inputType").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("질문유형"),
                                        fieldWithPath("itemValue").type(JsonFieldType.ARRAY).optional()
                                                .version(API_VERSION_2_1).description("질문항목"),
                                        fieldWithPath("itemUnit").type(JsonFieldType.NUMBER).optional()
                                                .version(API_VERSION_2_1).description("주관식 답변 단위"),
                                        fieldWithPath("validRangeStart").type(JsonFieldType.NUMBER).optional()
                                                .version(API_VERSION_2_1).description("주관식 답변 최소값"),
                                        fieldWithPath("validRangeEnd").type(JsonFieldType.NUMBER).optional()
                                                .version(API_VERSION_2_1).description("주관식 답변 최대값"),
                                        fieldWithPath("useYn").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("사용여부")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.isSuccess")
                                                .version(API_VERSION_2_1).description("질문 등록 결과")
                                )
                        )
                )

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionManagedName, tsq.managedName, "managedName")
            assertEquals(SurveyType.CUSTOMER.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.OBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.regEmpNo, "regEmpNo")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq(tsq.questionSeq!!).run {
                assertEquals(3, count(), "객관식 항목 개수")

                forEachIndexed { idx, it ->
                    when (idx) {
                        0 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("넓음", it.itemValue, "itemValue")
                        }
                        1 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("보통", it.itemValue, "itemValue")
                        }
                        2 -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("좁음", it.itemValue, "itemValue")
                        }
                        else -> {
                            fail("unknown objective value")
                        }
                    }
                }
            }

            assertNull(tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(tsq.questionSeq!!), "주관식 항목 개수")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.CREATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객질문 등록 - 주관식 - 향수_사용연령`() {
        adminSurveyTestData.dataSetup()

        val questionName = "사용연령"
        val questionManagedName = "향수_사용연령"
        mvc
                .perform(MockMvcRequestBuilders
                                 .post("$prefix/$API_VERSION_2_1/customer")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(SurveyQuestion.CustomerRegisterParam(
                                         name = questionName,
                                         managedName = questionManagedName,
                                         inputType = SurveyInputType.SUBJECTIVE,
                                         itemUnit = "세",
                                         validRangeStart = 15,
                                         validRangeEnd = 150,
                                         useYn = YnFlag.Const.Y
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionManagedName, tsq.managedName, "managedName")
            assertEquals(SurveyType.CUSTOMER.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.SUBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.regEmpNo, "regEmpNo")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq(tsq.questionSeq!!).run {
                assertEquals(0, count(), "객관식 항목 개수")
            }

            tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(tsq.questionSeq!!)?.let {
                assertNotNull(it.attrSeq!!, "attrSeq")
                assertEquals(tsq.questionSeq!!, it.questionSeq, "questionSeq")
                assertEquals("세", it.itemUnit, "itemUnit")
                assertEquals(15, it.validRangeStart, "validRangeStart")
                assertEquals(150, it.validRangeEnd, "validRangeEnd")
            }

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.CREATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `상품 질문 - 사용 여부 수정 - 사이즈 - 사용안함`() {
        adminSurveyTestData.dataSetup()

        val questionManagedName = "사이즈"
        val tbSurveyQuestion = tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!

        mvc
                .perform(RestDocumentationRequestBuilders
                                 .put("$prefix/$API_VERSION_2_1/{questionSeq}/usable", tbSurveyQuestion.questionSeq!!)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(mutableMapOf(
                                         "useYn" to YnFlag.Const.N
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-question-usable-modify-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                RequestDocumentation.pathParameters(
                                        parameterWithName("questionSeq").description("질문Seq")
                                ),
                                PayloadDocumentation.requestFields(
                                        fieldWithPath("useYn").type(JsonFieldType.STRING)
                                                .version(API_VERSION_2_1).description("사용여부")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.isSuccess")
                                                .version(API_VERSION_2_1).description("업데이트 결과")
                                )
                        )
                )

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.let { tsq ->
            assertEquals(tbSurveyQuestion.questionSeq, tsq.questionSeq, "questionSeq")
            assertEquals(tbSurveyQuestion.name, tsq.name, "name")
            assertEquals(tbSurveyQuestion.managedName, tsq.managedName, "managedName")
            assertEquals(tbSurveyQuestion.typeCd, tsq.typeCd, "typeCd")
            assertEquals(tbSurveyQuestion.inputTypeCd, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.N, tsq.useYn, "useYn")
            assertEquals(tbSurveyQuestion.regEmpNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(tbSurveyQuestion.regDt, tsq.regDt, "regDt")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.UPDATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객 질문 - 사용 여부 수정 - 사이즈_여성의류 - 사용안함`() {
        adminSurveyTestData.dataSetup()

        val questionManagedName = "사이즈_여성의류"
        val tbSurveyQuestion = tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!

        mvc
                .perform(MockMvcRequestBuilders
                                 .put("$prefix/$API_VERSION_2_1/{questionSeq}/usable", tbSurveyQuestion.questionSeq!!)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(mutableMapOf(
                                         "useYn" to YnFlag.Const.N
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.let { tsq ->
            assertEquals(tbSurveyQuestion.questionSeq, tsq.questionSeq, "questionSeq")
            assertEquals(tbSurveyQuestion.name, tsq.name, "name")
            assertEquals(tbSurveyQuestion.managedName, tsq.managedName, "managedName")
            assertEquals(tbSurveyQuestion.typeCd, tsq.typeCd, "typeCd")
            assertEquals(tbSurveyQuestion.inputTypeCd, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.N, tsq.useYn, "useYn")
            assertEquals(tbSurveyQuestion.regEmpNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(tbSurveyQuestion.regDt, tsq.regDt, "regDt")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.UPDATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객 질문 - 사용 여부 수정 - 사이즈_여성의류 - 사용함`() {
        adminSurveyTestData.dataSetup()

        val questionManagedName = "사이즈_여성의류"
        val tbSurveyQuestion = tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.also {
            it.useYn = YnFlag.Const.N

            tbSurveyQuestionRepository.save(it)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .put("$prefix/$API_VERSION_2_1/{questionSeq}/usable", tbSurveyQuestion.questionSeq!!)
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .content(ObjectMapper().writeValueAsString(mutableMapOf(
                                         "useYn" to YnFlag.Const.Y
                                 ))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("isSuccess", true)

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.let { tsq ->
            assertEquals(tbSurveyQuestion.questionSeq, tsq.questionSeq, "questionSeq")
            assertEquals(tbSurveyQuestion.name, tsq.name, "name")
            assertEquals(tbSurveyQuestion.managedName, tsq.managedName, "managedName")
            assertEquals(tbSurveyQuestion.typeCd, tsq.typeCd, "typeCd")
            assertEquals(tbSurveyQuestion.inputTypeCd, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(tbSurveyQuestion.regEmpNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(tbSurveyQuestion.regDt, tsq.regDt, "regDt")
            assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.UPDATE.code, it.actionCd, "actionCd")
                    assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(tsq.name, it.name, "name")
                    assertEquals(tsq.managedName, it.managedName, "managedName")
                    assertEquals(tsq.typeCd, it.typeCd, "typeCd")
                    assertEquals(tsq.inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(tsq.useYn, it.useYn, "useYn")
                    assertEquals(header[AdminHeaderKey.EMPLOYEE_NUMBER]!![0], it.regEmpNo, "regEmpNo")
                }
            }
        }
    }
}