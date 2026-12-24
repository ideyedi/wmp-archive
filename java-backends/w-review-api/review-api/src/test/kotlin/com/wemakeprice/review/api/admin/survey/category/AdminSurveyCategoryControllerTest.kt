package com.wemakeprice.review.api.admin.survey.category

import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.abstracts.checkEmpty
import com.wemakeprice.review.api.admin.survey.AdminSurveyTestData
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.enums.*
import com.wemakeprice.review.version
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.headers.HeaderDocumentation.headerWithName
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath

class AdminSurveyCategoryControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    private lateinit var adminSurveyTestData: AdminSurveyTestData

    private val prefix = "/admin/survey/category"

    private val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.EMPLOYEE_NUMBER, "2010100001")
        add(AdminHeaderKey.EMPLOYEE_NAME, "홍길동")
        add(AdminHeaderKey.EMPLOYEE_EMAIL, "user@example.com")
    }

    private val lcateCd = 1100024L // 여성의류
    private val mcateCd = 2100400L // 청바지
    private val scateCd = 3101950L // 일자핏
    private val dcateCd = 4104849L // 스키니진

    fun cleanUp() {
        adminSurveyTestData.cleanUp()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @Test
    fun `카테고리 조회 - 대분류`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(RestDocumentationRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("categoryGroup", CategoryGroup.Constants.L_CATE)
                                 .param("cateCd", lcateCd.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("category.sameQuestions[0].lcateCd", 1100024)
                .checkData("category.sameQuestions[0].mcateCd", 2100399)
                .andExpect(jsonPath("$.data.category.sameQuestions[0].scateCd", Matchers.nullValue()))
                .andExpect(jsonPath("$.data.category.sameQuestions[0].dcateCd", Matchers.nullValue()))
                .checkData("category.sameQuestions[0].cateNm", "여성의류 > 정장/세트")
                .checkData("category.sameQuestions[0].hasSameQuestion", true)
                .checkData("category.sameQuestions[1].lcateCd", 1100024)
                .checkData("category.sameQuestions[1].mcateCd", 2100401)
                .andExpect(jsonPath("$.data.category.sameQuestions[1].scateCd", Matchers.nullValue()))
                .andExpect(jsonPath("$.data.category.sameQuestions[1].dcateCd", Matchers.nullValue()))
                .checkData("category.sameQuestions[1].cateNm", "여성의류 > 티셔츠/맨투맨/후드")
                .checkData("category.sameQuestions[1].hasSameQuestion", true)
                .checkData("category.sameQuestions[2].lcateCd", 1100024)
                .checkData("category.sameQuestions[2].mcateCd", 2100402)
                .andExpect(jsonPath("$.data.category.sameQuestions[2].scateCd", Matchers.nullValue()))
                .andExpect(jsonPath("$.data.category.sameQuestions[2].dcateCd", Matchers.nullValue()))
                .checkData("category.sameQuestions[2].cateNm", "여성의류 > 패딩/점퍼/야상")
                .checkData("category.sameQuestions[2].hasSameQuestion", true)
                .checkData("category.differentQuestions[0].lcateCd", 1100024)
                .checkData("category.differentQuestions[0].mcateCd", 2100400)
                .andExpect(jsonPath("$.data.category.differentQuestions[0].scateCd", Matchers.nullValue()))
                .andExpect(jsonPath("$.data.category.differentQuestions[0].dcateCd", Matchers.nullValue()))
                .checkData("category.differentQuestions[0].cateNm", "여성의류 > 청바지")
                .checkData("category.differentQuestions[0].hasSameQuestion", false)
                .checkData("category.differentQuestions[1].lcateCd", 1100024)
                .checkData("category.differentQuestions[1].mcateCd", 2100400)
                .checkData("category.differentQuestions[1].scateCd", 3101950)
                .andExpect(jsonPath("$.data.category.differentQuestions[1].dcateCd", Matchers.nullValue()))
                .checkData("category.differentQuestions[1].cateNm", "여성의류 > 청바지 > 일자핏")
                .checkData("category.differentQuestions[1].hasSameQuestion", false)
                .checkData("category.differentQuestions[2].lcateCd", 1100024)
                .checkData("category.differentQuestions[2].mcateCd", 2100400)
                .checkData("category.differentQuestions[2].scateCd", 3101950)
                .checkData("category.differentQuestions[2].dcateCd", 4104850)
                .checkData("category.differentQuestions[2].cateNm", "여성의류 > 청바지 > 일자핏 > 일자 바지")
                .checkData("category.differentQuestions[2].hasSameQuestion", false)
                .andExpect(jsonPath("$.data.question.products[0].questionSeq", Matchers.notNullValue()))
                .checkData("question.products[0].name", "색상")
                .checkData("question.products[0].managedName", "색상")
                .checkData("question.products[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("question.products[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("question.products[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("question.products[0].objectiveValues", "화면보다 밝아요/화면과 같아요/화면보다 어두워요")
                .checkData("question.products[0].subjectiveValues", "")
                .checkData("question.products[0].useYn", YnFlag.Const.Y)
                .checkData("question.products[0].priority", 1)
                .andExpect(jsonPath("$.data.question.products[1].questionSeq", Matchers.notNullValue()))
                .checkData("question.products[1].name", "사이즈")
                .checkData("question.products[1].managedName", "사이즈")
                .checkData("question.products[1].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("question.products[1].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("question.products[1].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("question.products[1].objectiveValues", "예상보다 커요/정사이즈예요/예상보다 작아요")
                .checkData("question.products[1].subjectiveValues", "")
                .checkData("question.products[1].useYn", YnFlag.Const.Y)
                .checkData("question.products[1].priority", 2)
                .andExpect(jsonPath("$.data.question.customers[0].questionSeq", Matchers.notNullValue()))
                .checkData("question.customers[0].name", "사이즈")
                .checkData("question.customers[0].managedName", "사이즈_여성의류")
                .checkData("question.customers[0].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("question.customers[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("question.customers[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("question.customers[0].objectiveValues", "44/55/66/77/88/99~")
                .checkData("question.customers[0].subjectiveValues", "")
                .checkData("question.customers[0].useYn", YnFlag.Const.Y)
                .checkData("question.customers[0].priority", 3)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "admin-survey-category-search-$API_VERSION_2_1",
                                HeaderDocumentation.requestHeaders(
                                        headerWithName(AdminHeaderKey.EMPLOYEE_NUMBER).description("2010100001")
                                ),
                                RequestDocumentation.requestParameters(
                                        parameterWithName("categoryGroup").description("카테고리 분류"),
                                        parameterWithName("cateCd").description("카테고리 코드")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.category.sameQuestions[]")
                                                .version(API_VERSION_2_1).description("동일 질문 적용 카테고리"),
                                        fieldWithPath("data.category.sameQuestions[].lcateCd")
                                                .version(API_VERSION_2_1).description("대분류"),
                                        fieldWithPath("data.category.sameQuestions[].mcateCd")
                                                .version(API_VERSION_2_1).description("중분류"),
                                        fieldWithPath("data.category.sameQuestions[].scateCd")
                                                .version(API_VERSION_2_1).description("소분류").optional(),
                                        fieldWithPath("data.category.sameQuestions[].dcateCd")
                                                .version(API_VERSION_2_1).description("세분류").optional(),
                                        fieldWithPath("data.category.sameQuestions[].cateNm")
                                                .version(API_VERSION_2_1).description("카테고리명"),
                                        fieldWithPath("data.category.sameQuestions[].hasSameQuestion")
                                                .version(API_VERSION_2_1).description("동일질문 여부"),
                                        fieldWithPath("data.category.differentQuestions[]")
                                                .version(API_VERSION_2_1).description("다른 질문 적용 카테고리"),
                                        fieldWithPath("data.category.differentQuestions[].lcateCd")
                                                .version(API_VERSION_2_1).description("대분류"),
                                        fieldWithPath("data.category.differentQuestions[].mcateCd")
                                                .version(API_VERSION_2_1).description("중분류"),
                                        fieldWithPath("data.category.differentQuestions[].scateCd")
                                                .version(API_VERSION_2_1).description("소분류").optional(),
                                        fieldWithPath("data.category.differentQuestions[].dcateCd")
                                                .version(API_VERSION_2_1).description("세분류").optional(),
                                        fieldWithPath("data.category.differentQuestions[].cateNm")
                                                .version(API_VERSION_2_1).description("카테고리명"),
                                        fieldWithPath("data.category.differentQuestions[].hasSameQuestion")
                                                .version(API_VERSION_2_1).description("동일질문 여부"),
                                        fieldWithPath("data.question.products[]")
                                                .version(API_VERSION_2_1).description("상품질문"),
                                        fieldWithPath("data.question.products[].questionSeq")
                                                .version(API_VERSION_2_1).description("질문Seq"),
                                        fieldWithPath("data.question.products[].name")
                                                .version(API_VERSION_2_1).description("질문명"),
                                        fieldWithPath("data.question.products[].managedName")
                                                .version(API_VERSION_2_1).description("질문관리명"),
                                        fieldWithPath("data.question.products[].typeCd")
                                                .version(API_VERSION_2_1).description("""`질문타입` +
                                                    - PRODUCT : 상품질문 +
                                                    - CUSTOMER : 고객질문 +
                                                """.trimIndent()),
                                        fieldWithPath("data.question.products[].inputTypeCd")
                                                .version(API_VERSION_2_1).description("""`질문유형` +
                                                    - OBJECTIVE : 객관식 +
                                                    - SUBJECTIVE : 주관식 +
                                                    - RATING : 별점형 +
                                                """.trimIndent()),
                                        fieldWithPath("data.question.products[].inputTypeText")
                                                .version(API_VERSION_2_1).description("질문유형 텍스트"),
                                        fieldWithPath("data.question.products[].objectiveValues")
                                                .version(API_VERSION_2_1).description("객관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.question.products[].subjectiveValues")
                                                .version(API_VERSION_2_1).description("주관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.question.products[].useYn")
                                                .version(API_VERSION_2_1).description("사용여부"),
                                        fieldWithPath("data.question.products[].priority")
                                                .version(API_VERSION_2_1).description("정렬우선순위"),
                                        fieldWithPath("data.question.customers[]")
                                                .version(API_VERSION_2_1).description("고객질문"),
                                        fieldWithPath("data.question.customers[].questionSeq")
                                                .version(API_VERSION_2_1).description("질문Seq"),
                                        fieldWithPath("data.question.customers[].name")
                                                .version(API_VERSION_2_1).description("질문명"),
                                        fieldWithPath("data.question.customers[].managedName")
                                                .version(API_VERSION_2_1).description("질문관리명"),
                                        fieldWithPath("data.question.customers[].typeCd")
                                                .version(API_VERSION_2_1).description("""`질문타입` +
                                                    - PRODUCT : 상품질문 +
                                                    - CUSTOMER : 고객질문 +
                                                """.trimIndent()),
                                        fieldWithPath("data.question.customers[].inputTypeCd")
                                                .version(API_VERSION_2_1).description("""`질문유형` +
                                                    - OBJECTIVE : 객관식 +
                                                    - SUBJECTIVE : 주관식 +
                                                    - RATING : 별점형 +
                                                """.trimIndent()),
                                        fieldWithPath("data.question.customers[].inputTypeText")
                                                .version(API_VERSION_2_1).description("질문유형 텍스트"),
                                        fieldWithPath("data.question.customers[].objectiveValues")
                                                .version(API_VERSION_2_1).description("객관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.question.customers[].subjectiveValues")
                                                .version(API_VERSION_2_1).description("주관식 항목 값(/로 구분)"),
                                        fieldWithPath("data.question.customers[].useYn")
                                                .version(API_VERSION_2_1).description("사용여부"),
                                        fieldWithPath("data.question.customers[].priority")
                                                .version(API_VERSION_2_1).description("정렬우선순위")
                                )
                        )
                )
    }

    @Test
    fun `카테고리 조회 - 중분류`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("categoryGroup", CategoryGroup.Constants.M_CATE)
                                 .param("cateCd", mcateCd.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("category.sameQuestions[0].lcateCd", 1100024)
                .checkData("category.sameQuestions[0].mcateCd", 2100400)
                .checkData("category.sameQuestions[0].scateCd", 3101949)
                .andExpect(jsonPath("$.data.category.sameQuestions[0].dcateCd", Matchers.nullValue()))
                .checkData("category.sameQuestions[0].cateNm", "여성의류 > 청바지 > 스키니/슬림핏")
                .checkData("category.sameQuestions[0].hasSameQuestion", true)
                .checkData("category.sameQuestions[1].lcateCd", 1100024)
                .checkData("category.sameQuestions[1].mcateCd", 2100400)
                .checkData("category.sameQuestions[1].scateCd", 3101951)
                .andExpect(jsonPath("$.data.category.sameQuestions[1].dcateCd", Matchers.nullValue()))
                .checkData("category.sameQuestions[1].cateNm", "여성의류 > 청바지 > 청 반바지")
                .checkData("category.sameQuestions[1].hasSameQuestion", true)
                .checkData("category.differentQuestions[0].lcateCd", 1100024)
                .checkData("category.differentQuestions[0].mcateCd", 2100400)
                .checkData("category.differentQuestions[0].scateCd", 3101950)
                .andExpect(jsonPath("$.data.category.differentQuestions[0].dcateCd", Matchers.nullValue()))
                .checkData("category.differentQuestions[0].cateNm", "여성의류 > 청바지 > 일자핏")
                .checkData("category.differentQuestions[0].hasSameQuestion", false)
                .checkData("category.differentQuestions[1].lcateCd", 1100024)
                .checkData("category.differentQuestions[1].mcateCd", 2100400)
                .checkData("category.differentQuestions[1].scateCd", 3101950)
                .checkData("category.differentQuestions[1].dcateCd", 4104850)
                .checkData("category.differentQuestions[1].cateNm", "여성의류 > 청바지 > 일자핏 > 일자 바지")
                .checkData("category.differentQuestions[1].hasSameQuestion", false)
                .andExpect(jsonPath("$.data.question.products[0].questionSeq", Matchers.notNullValue()))
                .checkData("question.products[0].name", "편리성")
                .checkData("question.products[0].managedName", "편리성")
                .checkData("question.products[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("question.products[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("question.products[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("question.products[0].objectiveValues", "사용하기 편리해요/보통이에요/사용하기 불편해요")
                .checkData("question.products[0].subjectiveValues", "")
                .checkData("question.products[0].useYn", YnFlag.Const.Y)
                .checkData("question.products[0].priority", 1)
                .checkEmpty("question.customers")
    }

    @Test
    fun `카테고리 조회 - 소분류`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("categoryGroup", CategoryGroup.Constants.S_CATE)
                                 .param("cateCd", scateCd.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("category.sameQuestions[0].lcateCd", 1100024)
                .checkData("category.sameQuestions[0].mcateCd", 2100400)
                .checkData("category.sameQuestions[0].scateCd", 3101950)
                .checkData("category.sameQuestions[0].dcateCd", 4104848)
                .checkData("category.sameQuestions[0].cateNm", "여성의류 > 청바지 > 일자핏 > 9부/긴청바지")
                .checkData("category.sameQuestions[0].hasSameQuestion", true)
                .checkData("category.sameQuestions[1].lcateCd", 1100024)
                .checkData("category.sameQuestions[1].mcateCd", 2100400)
                .checkData("category.sameQuestions[1].scateCd", 3101950)
                .checkData("category.sameQuestions[1].dcateCd", 4104853)
                .checkData("category.sameQuestions[1].cateNm", "여성의류 > 청바지 > 일자핏 > 이외 긴바지")
                .checkData("category.sameQuestions[1].hasSameQuestion", true)
                .checkData("category.differentQuestions[0].lcateCd", 1100024)
                .checkData("category.differentQuestions[0].mcateCd", 2100400)
                .checkData("category.differentQuestions[0].scateCd", 3101950)
                .checkData("category.differentQuestions[0].dcateCd", 4104850)
                .checkData("category.differentQuestions[0].cateNm", "여성의류 > 청바지 > 일자핏 > 일자 바지")
                .checkData("category.differentQuestions[0].hasSameQuestion", false)
                .checkEmpty("question.products")
                .checkData("question.customers[0].name", "착용감")
                .checkData("question.customers[0].managedName", "스키니_착용감")
                .checkData("question.customers[0].typeCd", SurveyType.Constants.CUSTOMER)
                .checkData("question.customers[0].inputTypeCd", SurveyInputType.Constants.OBJECTIVE)
                .checkData("question.customers[0].inputTypeText", SurveyInputType.Constants.OBJECTIVE_TEXT)
                .checkData("question.customers[0].objectiveValues", "아주 좋아요/보통이에요/별로에요")
                .checkData("question.customers[0].subjectiveValues", "")
                .checkData("question.customers[0].useYn", YnFlag.Const.Y)
                .checkData("question.customers[0].priority", 1)
    }

    @Test
    fun `카테고리 조회 - 세분류 #1`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("categoryGroup", CategoryGroup.Constants.D_CATE)
                                 .param("cateCd", dcateCd.toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("category.sameQuestions[0].lcateCd", 1100024)
                .checkData("category.sameQuestions[0].mcateCd", 2100400)
                .checkData("category.sameQuestions[0].scateCd", 3101949)
                .checkData("category.sameQuestions[0].dcateCd", 4104849)
                .checkData("category.sameQuestions[0].cateNm", "여성의류 > 청바지 > 스키니/슬림핏 > 스키니진")
                .checkData("category.sameQuestions[0].hasSameQuestion", true)
                .checkEmpty("category.differentQuestions")
                .checkEmpty("question.products")
                .checkEmpty("question.customers")
    }

    @Test
    fun `카테고리 조회 - 세분류 #2`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/search")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .param("categoryGroup", CategoryGroup.Constants.D_CATE)
                                 .param("cateCd", "4104850"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkEmpty("category.sameQuestions")
                .checkData("category.differentQuestions[0].lcateCd", 1100024)
                .checkData("category.differentQuestions[0].mcateCd", 2100400)
                .checkData("category.differentQuestions[0].scateCd", 3101950)
                .checkData("category.differentQuestions[0].dcateCd", 4104850)
                .checkData("category.differentQuestions[0].cateNm", "여성의류 > 청바지 > 일자핏 > 일자 바지")
                .checkData("category.differentQuestions[0].hasSameQuestion", false)
                .checkData("question.products[0].name", "시설")
                .checkData("question.products[0].managedName", "시설")
                .checkData("question.products[0].typeCd", SurveyType.Constants.PRODUCT)
                .checkData("question.products[0].inputTypeCd", SurveyInputType.Constants.RATING)
                .checkData("question.products[0].inputTypeText", SurveyInputType.Constants.RATING_TEXT)
                .checkData("question.products[0].objectiveValues", "")
                .checkData("question.products[0].subjectiveValues", "")
                .checkData("question.products[0].useYn", YnFlag.Const.Y)
                .checkData("question.products[0].priority", 1)
                .checkEmpty("question.customers")
    }

    @Test
    fun `카테고리별 질문리스트 조회(엑셀 다운로드용)`() {
        adminSurveyTestData.dataSetup()

        mvc
                .perform(MockMvcRequestBuilders
                                 .get("$prefix/$API_VERSION_2_1/question/listForExcelDownload")
                                 .headers(header)
                                 .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("list[0].dcateNm", "")
                .checkData("list[0].scateNm", "")
                .checkData("list[0].mcateNm", "")
                .checkData("list[0].lcateNm", "여성의류")
                .checkData("list[0].cateCd", "1100024")
                .checkData("list[0].managedNameCustomer1", "사이즈_여성의류")
                .checkData("list[0].managedNameCustomer2", "")
                .checkData("list[0].managedNameCustomer3", "")
                .checkData("list[0].managedNameCustomer4", "")
                .checkData("list[0].managedNameCustomer5", "")
                .checkData("list[0].managedNameProduct1", "색상")
                .checkData("list[0].managedNameProduct2", "사이즈")
                .checkData("list[0].managedNameProduct3", "")
                .checkData("list[0].managedNameProduct4", "")
                .checkData("list[0].managedNameProduct5", "")
                .checkData("list[0].useYn", UpperYnFlag.Const.Y)
                .checkData("list[0].dispYn", UpperYnFlag.Const.Y)
                .checkData("list[1].dcateNm", "")
                .checkData("list[1].scateNm", "")
                .checkData("list[1].mcateNm", "")
                .checkData("list[1].lcateNm", "")
                .checkData("list[1].cateCd", "1100049")
                .checkData("list[1].managedNameCustomer1", "사이즈_남성의류")
                .checkData("list[1].managedNameCustomer2", "")
                .checkData("list[1].managedNameCustomer3", "")
                .checkData("list[1].managedNameCustomer4", "")
                .checkData("list[1].managedNameCustomer5", "")
                .checkData("list[1].managedNameProduct1", "")
                .checkData("list[1].managedNameProduct2", "")
                .checkData("list[1].managedNameProduct3", "")
                .checkData("list[1].managedNameProduct4", "")
                .checkData("list[1].managedNameProduct5", "")
                .checkData("list[1].useYn", "")
                .checkData("list[1].dispYn", "")
                .checkData("list[2].dcateNm", "")
                .checkData("list[2].scateNm", "")
                .checkData("list[2].mcateNm", "청바지")
                .checkData("list[2].lcateNm", "여성의류")
                .checkData("list[2].cateCd", "2100400")
                .checkData("list[2].managedNameCustomer1", "")
                .checkData("list[2].managedNameCustomer2", "")
                .checkData("list[2].managedNameCustomer3", "")
                .checkData("list[2].managedNameCustomer4", "")
                .checkData("list[2].managedNameCustomer5", "")
                .checkData("list[2].managedNameProduct1", "편리성")
                .checkData("list[2].managedNameProduct2", "")
                .checkData("list[2].managedNameProduct3", "")
                .checkData("list[2].managedNameProduct4", "")
                .checkData("list[2].managedNameProduct5", "")
                .checkData("list[2].useYn", UpperYnFlag.Const.Y)
                .checkData("list[2].dispYn", UpperYnFlag.Const.Y)
                .checkData("list[3].dcateNm", "")
                .checkData("list[3].scateNm", "일자핏")
                .checkData("list[3].mcateNm", "청바지")
                .checkData("list[3].lcateNm", "여성의류")
                .checkData("list[3].cateCd", "3101950")
                .checkData("list[3].managedNameCustomer1", "스키니_착용감")
                .checkData("list[3].managedNameCustomer2", "")
                .checkData("list[3].managedNameCustomer3", "")
                .checkData("list[3].managedNameCustomer4", "")
                .checkData("list[3].managedNameCustomer5", "")
                .checkData("list[3].managedNameProduct1", "")
                .checkData("list[3].managedNameProduct2", "")
                .checkData("list[3].managedNameProduct3", "")
                .checkData("list[3].managedNameProduct4", "")
                .checkData("list[3].managedNameProduct5", "")
                .checkData("list[3].useYn", UpperYnFlag.Const.Y)
                .checkData("list[3].dispYn", UpperYnFlag.Const.Y)
                .checkData("list[4].dcateNm", "일자 바지")
                .checkData("list[4].scateNm", "일자핏")
                .checkData("list[4].mcateNm", "청바지")
                .checkData("list[4].lcateNm", "여성의류")
                .checkData("list[4].cateCd", "4104850")
                .checkData("list[4].managedNameCustomer1", "")
                .checkData("list[4].managedNameCustomer2", "")
                .checkData("list[4].managedNameCustomer3", "")
                .checkData("list[4].managedNameCustomer4", "")
                .checkData("list[4].managedNameCustomer5", "")
                .checkData("list[4].managedNameProduct1", "시설")
                .checkData("list[4].managedNameProduct2", "")
                .checkData("list[4].managedNameProduct3", "")
                .checkData("list[4].managedNameProduct4", "")
                .checkData("list[4].managedNameProduct5", "")
                .checkData("list[0].useYn", UpperYnFlag.Const.Y)
                .checkData("list[0].dispYn", UpperYnFlag.Const.Y)
    }
}