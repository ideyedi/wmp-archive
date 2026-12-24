package com.wemakeprice.review.api.admin.survey.category

import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestion
import com.wemakeprice.review.DefaultObjectCreator.getTbSurveyQuestionCategoryMapping
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.admin.survey.AdminSurveyTestData
import com.wemakeprice.review.api.admin.survey.category.dto.MappingQuestionSeqList
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewNotAllowedMixQuestionException
import com.wemakeprice.review.core.exception.ReviewSurveyNotValidProductQuestionRating
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionCategoryMappingHistoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionCategoryMappingRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.*
import com.wemakeprice.review.lib.makeHistory
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.*

class AdminSurveyCategoryServiceTest : ReviewTestAbstract() {

    @Autowired
    private lateinit var adminSurveyCategoryService: AdminSurveyCategoryService

    @Autowired
    private lateinit var adminSurveyTestData: AdminSurveyTestData

    @Autowired
    private lateinit var tbSurveyQuestionRepository: TbSurveyQuestionRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingRepository: TbSurveyQuestionCategoryMappingRepository

    @Autowired
    private lateinit var tbSurveyQuestionCategoryMappingHistoryRepository: TbSurveyQuestionCategoryMappingHistoryRepository

    fun cleanUp() {
        adminSurveyTestData.cleanUp()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    private val lcateCd = 1100024L // 여성의류
    private val mcateCd = 2100400L // 청바지
    private val scateCd = 3101950L // 일자핏
    private val dcateCd = 4104849L // 스키니진

    @Test
    fun `retrieveCategory - L_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveCategory(CategoryGroup.Constants.L_CATE, lcateCd).run {
            assertEquals(6, count(), "개수")

            forEach {
                when (it.cateNm) {
                    "여성의류 > 정장/세트"             -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100399L, it.mcateCd, "mcateCd")
                        assertNull(it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 정장/세트", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지"               -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertNull(it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 티셔츠/맨투맨/후드"        -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100401L, it.mcateCd, "mcateCd")
                        assertNull(it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 티셔츠/맨투맨/후드", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 패딩/점퍼/야상"          -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100402L, it.mcateCd, "mcateCd")
                        assertNull(it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 패딩/점퍼/야상", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏"         -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏 > 일자 바지" -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104850L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 일자 바지", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    else                       -> {
                        fail("unexpected ${it.cateNm}")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveCategory - M_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveCategory(CategoryGroup.Constants.M_CATE, mcateCd).run {
            assertEquals(4, count(), "개수")

            forEach {
                when (it.cateNm) {
                    "여성의류 > 청바지 > 스키니/슬림핏"     -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101949L, it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 스키니/슬림핏", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏"         -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 청 반바지"       -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101951L, it.scateCd, "scateCd")
                        assertNull(it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 청 반바지", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏 > 일자 바지" -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104850L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 일자 바지", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    else                       -> {
                        fail("unexpected ${it.cateNm}")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveCategory - S_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveCategory(CategoryGroup.Constants.S_CATE, scateCd).run {
            assertEquals(3, count(), "개수")

            forEach {
                when (it.cateNm) {
                    "여성의류 > 청바지 > 일자핏 > 9부/긴청바지" -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104848L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 9부/긴청바지", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏 > 일자 바지"   -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104850L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 일자 바지", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    "여성의류 > 청바지 > 일자핏 > 이외 긴바지"  -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104853L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 이외 긴바지", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    else                         -> {
                        fail("unexpected ${it.cateNm}")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveCategory - D_CATE hasSameQuestion - true`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveCategory(CategoryGroup.Constants.D_CATE, dcateCd).run {
            assertEquals(1, count(), "개수")

            forEach {
                when (it.cateNm) {
                    "여성의류 > 청바지 > 스키니/슬림핏 > 스키니진" -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101949L, it.scateCd, "scateCd")
                        assertEquals(4104849L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 스키니/슬림핏 > 스키니진", it.cateNm, "cateNm")
                        assertTrue(it.hasSameQuestion, "hasSameQuestion")
                    }
                    else                          -> {
                        fail("unexpected ${it.cateNm}")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveCategory - D_CATE hasSameQuestion - false`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveCategory(CategoryGroup.Constants.D_CATE, 4104850L).run {
            assertEquals(1, count(), "개수")

            forEach {
                when (it.cateNm) {
                    "여성의류 > 청바지 > 일자핏 > 일자 바지" -> {
                        assertEquals(1100024L, it.lcateCd, "lcateCd")
                        assertEquals(2100400L, it.mcateCd, "mcateCd")
                        assertEquals(3101950L, it.scateCd, "scateCd")
                        assertEquals(4104850L, it.dcateCd, "dcateCd")
                        assertEquals("여성의류 > 청바지 > 일자핏 > 일자 바지", it.cateNm, "cateNm")
                        assertFalse(it.hasSameQuestion, "hasSameQuestion")
                    }
                    else                       -> {
                        fail("unexpected ${it.cateNm}")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveQuestion - L_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveQuestion(lcateCd).run {
            assertEquals(3, count(), "개수")

            forEachIndexed { idx, it ->
                when (idx) {
                    0    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("색상", it.name, "name")
                        assertEquals("색상", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("화면보다 밝아요/화면과 같아요/화면보다 어두워요", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(1L, it.priority, "priority")
                    }
                    1    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("사이즈", it.name, "name")
                        assertEquals("사이즈", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("예상보다 커요/정사이즈예요/예상보다 작아요", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(2L, it.priority, "priority")
                    }
                    2    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("사이즈", it.name, "name")
                        assertEquals("사이즈_여성의류", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("44/55/66/77/88/99~", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(3L, it.priority, "priority")
                    }
                    else -> {
                        fail("unexpected $idx")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveQuestion - M_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveQuestion(mcateCd).run {
            assertEquals(1, count(), "개수")

            forEachIndexed { idx, it ->
                when (idx) {
                    0    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("편리성", it.name, "name")
                        assertEquals("편리성", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("사용하기 편리해요/보통이에요/사용하기 불편해요", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(1L, it.priority, "priority")
                    }
                    else -> {
                        fail("unexpected $idx")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveQuestion - S_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveQuestion(3101950L).run {
            assertEquals(1, count(), "개수")

            forEachIndexed { idx, it ->
                when (idx) {
                    0    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("착용감", it.name, "name")
                        assertEquals("스키니_착용감", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("아주 좋아요/보통이에요/별로에요", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(1L, it.priority, "priority")
                    }
                    else -> {
                        fail("unexpected $idx")
                    }
                }
            }
        }
    }

    @Test
    fun `retrieveQuestion - D_CATE`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.retrieveQuestion(4104850L).run {
            assertEquals(1, count(), "개수")

            forEachIndexed { idx, it ->
                when (idx) {
                    0    -> {
                        assertNotNull(it.questionSeq, "questionSeq")
                        assertEquals("시설", it.name, "name")
                        assertEquals("시설", it.managedName, "managedName")
                        assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.RATING, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.RATING_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(1L, it.priority, "priority")
                    }
                    else -> {
                        fail("unexpected $idx")
                    }
                }
            }
        }
    }

    @Test
    fun `신규 등록은 히스토리와 함께 쌓여야 한다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "b"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "c"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "e"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "f"
                }
        ))

        adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                customerQuestionSeqs = listOf(customerQuestions[1].questionSeq!!,
                                              customerQuestions[0].questionSeq!!,
                                              customerQuestions[2].questionSeq!!
                ),
                productQuestionSeqs = listOf(productionQuestions[1].questionSeq!!,
                                             productionQuestions[0].questionSeq!!,
                                             productionQuestions[2].questionSeq!!)
        ))

        tbSurveyQuestionCategoryMappingRepository.findAll().also {
            assertEquals(6, it.size)

            assertEquals(cateCd, it[0].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[0].questionSeq)
            assertEquals(0, it[0].priority)
            assertEquals(empNo, it[0].regEmpNo)
            assertEquals(empNo, it[0].chgEmpNo)

            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[1].questionSeq)
            assertEquals(1, it[1].priority)
            assertEquals(empNo, it[1].regEmpNo)
            assertEquals(empNo, it[1].chgEmpNo)

            assertEquals(cateCd, it[2].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[2].questionSeq)
            assertEquals(2, it[2].priority)
            assertEquals(empNo, it[2].regEmpNo)
            assertEquals(empNo, it[2].chgEmpNo)

            assertEquals(cateCd, it[3].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[3].questionSeq)
            assertEquals(3, it[3].priority)
            assertEquals(empNo, it[3].regEmpNo)
            assertEquals(empNo, it[3].chgEmpNo)

            assertEquals(cateCd, it[4].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[4].questionSeq)
            assertEquals(4, it[4].priority)
            assertEquals(empNo, it[4].regEmpNo)
            assertEquals(empNo, it[4].chgEmpNo)

            assertEquals(cateCd, it[5].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[5].questionSeq)
            assertEquals(5, it[5].priority)
            assertEquals(empNo, it[5].regEmpNo)
            assertEquals(empNo, it[5].chgEmpNo)
        }

        tbSurveyQuestionCategoryMappingHistoryRepository.findAll().also {
            assertEquals(6, it.size)

            assertEquals(cateCd, it[0].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[0].questionSeq)
            assertEquals(0, it[0].priority)
            assertEquals(empNo, it[0].regEmpNo)

            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[1].questionSeq)
            assertEquals(1, it[1].priority)
            assertEquals(empNo, it[1].regEmpNo)

            assertEquals(cateCd, it[2].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[2].questionSeq)
            assertEquals(2, it[2].priority)
            assertEquals(empNo, it[2].regEmpNo)

            assertEquals(cateCd, it[3].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[3].questionSeq)
            assertEquals(3, it[3].priority)
            assertEquals(empNo, it[3].regEmpNo)

            assertEquals(cateCd, it[4].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[4].questionSeq)
            assertEquals(4, it[4].priority)
            assertEquals(empNo, it[4].regEmpNo)

            assertEquals(cateCd, it[5].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[5].questionSeq)
            assertEquals(5, it[5].priority)
            assertEquals(empNo, it[5].regEmpNo)
        }
    }

    @Test
    fun `수정된 항목의 변경자, 변경일이 바뀌고 히스토리가 쌓여야 한다`() {
        val originEmpNo = "2010100001"
        val originRegDt = "2020-08-07 15:37:16".toDate()
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "b"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "c"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "e"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "f"
                }
        ))

        val originMapping = tbSurveyQuestionCategoryMappingRepository.saveAll(listOf(
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd + 1
                    this.priority = 0
                    this.questionSeq = customerQuestions[2].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 0
                    this.questionSeq = customerQuestions[2].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 1
                    this.questionSeq = customerQuestions[0].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 2
                    this.questionSeq = customerQuestions[1].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 3
                    this.questionSeq = productionQuestions[1].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 4
                    this.questionSeq = productionQuestions[0].questionSeq!!
                },
                getTbSurveyQuestionCategoryMapping.apply {
                    this.cateCd = cateCd
                    this.priority = 5
                    this.questionSeq = productionQuestions[2].questionSeq!!
                }
        ))

        originMapping.forEach {
            tbSurveyQuestionCategoryMappingHistoryRepository.save(
                    it.makeHistory(HistoryAction.CREATE, originEmpNo)
            )
        }

        adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                customerQuestionSeqs = listOf(customerQuestions[1].questionSeq!!,
                                              customerQuestions[0].questionSeq!!,
                                              customerQuestions[2].questionSeq!!
                ),
                productQuestionSeqs = listOf(productionQuestions[1].questionSeq!!,
                                             productionQuestions[0].questionSeq!!,
                                             productionQuestions[2].questionSeq!!)
        ))

        tbSurveyQuestionCategoryMappingRepository.findByCateCd(cateCd).also {
            assertEquals(6, it.size)

            assertEquals(cateCd, it[0].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[0].questionSeq)
            assertEquals(2, it[0].priority)
            assertEquals(originEmpNo, it[0].regEmpNo)
            assertEquals(originRegDt, it[0].regDt)
            assertEquals(empNo, it[0].chgEmpNo)
            assertNotEquals(originRegDt, it[0].chgDt)

            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[1].questionSeq)
            assertEquals(1, it[1].priority)
            assertEquals(originEmpNo, it[1].regEmpNo)
            assertEquals(originRegDt, it[1].regDt)
            assertEquals(originEmpNo, it[1].chgEmpNo)
            assertEquals(originRegDt, it[1].chgDt)

            assertEquals(cateCd, it[2].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[2].questionSeq)
            assertEquals(0, it[2].priority)
            assertEquals(originEmpNo, it[2].regEmpNo)
            assertEquals(originRegDt, it[2].regDt)
            assertEquals(empNo, it[2].chgEmpNo)
            assertNotEquals(originRegDt, it[2].chgDt)

            assertEquals(cateCd, it[3].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[3].questionSeq)
            assertEquals(3, it[3].priority)
            assertEquals(originEmpNo, it[3].regEmpNo)
            assertEquals(originRegDt, it[3].regDt)
            assertEquals(originEmpNo, it[3].chgEmpNo)
            assertEquals(originRegDt, it[3].chgDt)

            assertEquals(cateCd, it[4].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[4].questionSeq)
            assertEquals(4, it[4].priority)
            assertEquals(originEmpNo, it[4].regEmpNo)
            assertEquals(originRegDt, it[4].regDt)
            assertEquals(originEmpNo, it[4].chgEmpNo)
            assertEquals(originRegDt, it[4].chgDt)

            assertEquals(cateCd, it[5].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[5].questionSeq)
            assertEquals(5, it[5].priority)
            assertEquals(originEmpNo, it[5].regEmpNo)
            assertEquals(originRegDt, it[5].regDt)
            assertEquals(originEmpNo, it[5].chgEmpNo)
            assertEquals(originRegDt, it[5].chgDt)
        }

        tbSurveyQuestionCategoryMappingHistoryRepository.findAll().also {
            assertEquals(9, it.size)

            assertEquals(originMapping[0].mappingSeq, it[0].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[0].actionCd)
            assertEquals(4, it[0].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[0].questionSeq)
            assertEquals(0, it[0].priority)
            assertEquals(originEmpNo, it[0].regEmpNo)

            assertEquals(originMapping[1].mappingSeq, it[1].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[1].actionCd)
            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[1].questionSeq)
            assertEquals(0, it[1].priority)
            assertEquals(originEmpNo, it[1].regEmpNo)

            assertEquals(originMapping[2].mappingSeq, it[2].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[2].actionCd)
            assertEquals(cateCd, it[2].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[2].questionSeq)
            assertEquals(1, it[2].priority)
            assertEquals(originEmpNo, it[2].regEmpNo)

            assertEquals(originMapping[3].mappingSeq, it[3].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[3].actionCd)
            assertEquals(cateCd, it[3].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[3].questionSeq)
            assertEquals(2, it[3].priority)
            assertEquals(originEmpNo, it[3].regEmpNo)

            assertEquals(originMapping[4].mappingSeq, it[4].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[4].actionCd)
            assertEquals(cateCd, it[4].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[4].questionSeq)
            assertEquals(3, it[4].priority)
            assertEquals(originEmpNo, it[4].regEmpNo)

            assertEquals(originMapping[5].mappingSeq, it[5].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[5].actionCd)
            assertEquals(cateCd, it[5].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[5].questionSeq)
            assertEquals(4, it[5].priority)
            assertEquals(originEmpNo, it[5].regEmpNo)

            assertEquals(originMapping[6].mappingSeq, it[6].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[6].actionCd)
            assertEquals(cateCd, it[6].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[6].questionSeq)
            assertEquals(5, it[6].priority)
            assertEquals(originEmpNo, it[6].regEmpNo)

            assertEquals(originMapping[3].mappingSeq, it[7].mappingSeq)
            assertEquals(HistoryAction.UPDATE.code, it[7].actionCd)
            assertEquals(cateCd, it[7].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[7].questionSeq)
            assertEquals(0, it[7].priority)
            assertEquals(empNo, it[7].regEmpNo)

            assertEquals(originMapping[1].mappingSeq, it[8].mappingSeq)
            assertEquals(HistoryAction.UPDATE.code, it[8].actionCd)
            assertEquals(cateCd, it[8].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[8].questionSeq)
            assertEquals(2, it[8].priority)
            assertEquals(empNo, it[8].regEmpNo)
        }
    }

    @Test
    fun `삭제된 항목이 사라지고 히스토리가 쌓여야 한다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "b"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "c"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "e"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "f"
                }
        ))

        adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                customerQuestionSeqs = listOf(customerQuestions[1].questionSeq!!,
                                              customerQuestions[0].questionSeq!!,
                                              customerQuestions[2].questionSeq!!
                ),
                productQuestionSeqs = listOf(productionQuestions[1].questionSeq!!,
                                             productionQuestions[0].questionSeq!!,
                                             productionQuestions[2].questionSeq!!)
        ))

        val originMapping = tbSurveyQuestionCategoryMappingRepository.findByCateCd(cateCd)

        adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                customerQuestionSeqs = listOf(customerQuestions[1].questionSeq!!,
                                              customerQuestions[2].questionSeq!!
                ),
                productQuestionSeqs = listOf(productionQuestions[0].questionSeq!!,
                                             productionQuestions[2].questionSeq!!)
        ))

        tbSurveyQuestionCategoryMappingRepository.findByCateCd(cateCd).also {
            assertEquals(4, it.size)

            assertEquals(cateCd, it[0].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[0].questionSeq)
            assertEquals(0, it[0].priority)

            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[1].questionSeq)
            assertEquals(1, it[1].priority)

            assertEquals(cateCd, it[2].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[2].questionSeq)
            assertEquals(2, it[2].priority)

            assertEquals(cateCd, it[3].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[3].questionSeq)
            assertEquals(3, it[3].priority)
        }

        tbSurveyQuestionCategoryMappingHistoryRepository.findByCateCd(cateCd).also {
            assertEquals(11, it.size)

            assertEquals(originMapping[0].mappingSeq, it[0].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[0].actionCd)
            assertEquals(cateCd, it[0].cateCd)
            assertEquals(customerQuestions[1].questionSeq!!, it[0].questionSeq)
            assertEquals(0, it[0].priority)
            assertEquals(empNo, it[0].regEmpNo)

            assertEquals(originMapping[1].mappingSeq, it[1].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[1].actionCd)
            assertEquals(cateCd, it[1].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[1].questionSeq)
            assertEquals(1, it[1].priority)
            assertEquals(empNo, it[1].regEmpNo)

            assertEquals(originMapping[2].mappingSeq, it[2].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[2].actionCd)
            assertEquals(cateCd, it[2].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[2].questionSeq)
            assertEquals(2, it[2].priority)
            assertEquals(empNo, it[2].regEmpNo)

            assertEquals(originMapping[3].mappingSeq, it[3].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[3].actionCd)
            assertEquals(cateCd, it[3].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[3].questionSeq)
            assertEquals(3, it[3].priority)
            assertEquals(empNo, it[3].regEmpNo)

            assertEquals(originMapping[4].mappingSeq, it[4].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[4].actionCd)
            assertEquals(cateCd, it[4].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[4].questionSeq)
            assertEquals(4, it[4].priority)
            assertEquals(empNo, it[4].regEmpNo)

            assertEquals(originMapping[5].mappingSeq, it[5].mappingSeq)
            assertEquals(HistoryAction.CREATE.code, it[5].actionCd)
            assertEquals(cateCd, it[5].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[5].questionSeq)
            assertEquals(5, it[5].priority)
            assertEquals(empNo, it[5].regEmpNo)

            assertEquals(originMapping[1].mappingSeq, it[6].mappingSeq)
            assertEquals(HistoryAction.DELETE.code, it[6].actionCd)
            assertEquals(cateCd, it[6].cateCd)
            assertEquals(customerQuestions[0].questionSeq!!, it[6].questionSeq)
            assertEquals(1, it[6].priority)
            assertEquals(empNo, it[6].regEmpNo)

            assertEquals(originMapping[3].mappingSeq, it[7].mappingSeq)
            assertEquals(HistoryAction.DELETE.code, it[7].actionCd)
            assertEquals(cateCd, it[7].cateCd)
            assertEquals(productionQuestions[1].questionSeq!!, it[7].questionSeq)
            assertEquals(3, it[7].priority)
            assertEquals(empNo, it[7].regEmpNo)

            assertEquals(originMapping[2].mappingSeq, it[8].mappingSeq)
            assertEquals(HistoryAction.UPDATE.code, it[8].actionCd)
            assertEquals(cateCd, it[8].cateCd)
            assertEquals(customerQuestions[2].questionSeq!!, it[8].questionSeq)
            assertEquals(1, it[8].priority)
            assertEquals(empNo, it[8].regEmpNo)

            assertEquals(originMapping[4].mappingSeq, it[9].mappingSeq)
            assertEquals(HistoryAction.UPDATE.code, it[9].actionCd)
            assertEquals(cateCd, it[9].cateCd)
            assertEquals(productionQuestions[0].questionSeq!!, it[9].questionSeq)
            assertEquals(2, it[9].priority)
            assertEquals(empNo, it[9].regEmpNo)

            assertEquals(originMapping[5].mappingSeq, it[10].mappingSeq)
            assertEquals(HistoryAction.UPDATE.code, it[10].actionCd)
            assertEquals(cateCd, it[10].cateCd)
            assertEquals(productionQuestions[2].questionSeq!!, it[10].questionSeq)
            assertEquals(3, it[10].priority)
            assertEquals(empNo, it[10].regEmpNo)
        }
    }

    @Test
    fun `고객 질문에는 고객 질문 번호만 있어야 한다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                }
        ))

        try {
            adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                    customerQuestionSeqs = listOf(customerQuestions[0].questionSeq!!,
                                                  productionQuestions[0].questionSeq!!),
                    productQuestionSeqs = listOf(productionQuestions[0].questionSeq!!)
            ))
        } catch (e: ReviewSurveyQuestionInvalidInputType) {
            assertEquals(e.message, "${ResponseCode.INVALID_SURVEY_INPUT_TYPE.message} (고객질문)")
            return

        }

        assertTrue(false, "exception 이 발생해야 한다")
    }

    @Test
    fun `상품 질문에는 상품 질문 번호만 있어야 한다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                }
        ))

        try {
            adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                    customerQuestionSeqs = listOf(customerQuestions[0].questionSeq!!),
                    productQuestionSeqs = listOf(productionQuestions[0].questionSeq!!,
                                                 customerQuestions[0].questionSeq!!)
            ))
        } catch (e: ReviewSurveyQuestionInvalidInputType) {
            assertEquals(e.message, "${ResponseCode.INVALID_SURVEY_INPUT_TYPE.message} (상품질문)")
            return
        }

        assertTrue(false, "exception 이 발생해야 한다")
    }

    @Test
    fun `상품 질문에는 별점형과 주관식이 혼용되선 안된다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    inputTypeCd = SurveyInputType.Constants.SUBJECTIVE
                    managedName = "a"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    managedName = "d"
                },
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.Constants.RATING
                    managedName = "e"
                }
        ))

        try {
            adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                    customerQuestionSeqs = listOf(customerQuestions[0].questionSeq!!),
                    productQuestionSeqs = listOf(productionQuestions[0].questionSeq!!,
                                                 productionQuestions[1].questionSeq!!)
            ))
        } catch (e: ReviewNotAllowedMixQuestionException) {
            assertEquals(e.message, ResponseCode.NOT_ALLOWED_MIX_QUESTION.message)
            return
        }

        assertTrue(false, "exception 이 발생해야 한다")
    }

    @Test
    fun `상품질문에 별점형 질문이 있으면 고객질문은 선택하지 못한다`() {
        val empNo = "1234567890"
        val cateCd = 3L

        val customerQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.CUSTOMER.code
                    managedName = "a"
                }
        ))

        val productionQuestions = tbSurveyQuestionRepository.saveAll(listOf(
                getTbSurveyQuestion.apply {
                    typeCd = SurveyType.PRODUCT.code
                    inputTypeCd = SurveyInputType.RATING.code
                    managedName = "d"
                }
        ))

        try {
            adminSurveyCategoryService.mappingQuestion(empNo, cateCd, MappingQuestionSeqList(
                    customerQuestionSeqs = listOf(customerQuestions[0].questionSeq!!),
                    productQuestionSeqs = listOf(productionQuestions[0].questionSeq!!)
            ))
        } catch (e: ReviewSurveyNotValidProductQuestionRating) {
            assertEquals(e.message, ResponseCode.NOT_VALID_PRODUCT_QUESTION_RATING.message)
            return
        }

        assertTrue(false, "exception 이 발생해야 한다")
    }

    @Test
    fun `getCategoryQuestionList`() {
        adminSurveyTestData.dataSetup()

        adminSurveyCategoryService.getCategoryQuestionList().run {
            assertEquals(5, count(), "개수")

            forEach {
                when (it.cateCd) {
                    "2100400" -> {
                        assertEquals("여성의류", it.lcateNm, "lcateNm")
                        assertEquals("청바지", it.mcateNm, "mcateNm")
                        assertEquals("", it.scateNm, "scateNm")
                        assertEquals("", it.dcateNm, "dcateNm")
                        assertEquals("편리성", it.managedNameProduct1, "managedNameProduct1")
                        assertEquals("", it.managedNameProduct2, "managedNameProduct2")
                        assertEquals("", it.managedNameProduct3, "managedNameProduct3")
                        assertEquals("", it.managedNameProduct4, "managedNameProduct4")
                        assertEquals("", it.managedNameProduct5, "managedNameProduct5")
                        assertEquals("", it.managedNameCustomer1, "managedNameCustomer1")
                        assertEquals("", it.managedNameCustomer2, "managedNameCustomer2")
                        assertEquals("", it.managedNameCustomer3, "managedNameCustomer3")
                        assertEquals("", it.managedNameCustomer4, "managedNameCustomer4")
                        assertEquals("", it.managedNameCustomer5, "managedNameCustomer5")
                        assertEquals(UpperYnFlag.Const.Y, it.useYn, "useYn")
                        assertEquals(UpperYnFlag.Const.Y, it.dispYn, " dispYn ")
                    }
                }
            }
        }
    }
}