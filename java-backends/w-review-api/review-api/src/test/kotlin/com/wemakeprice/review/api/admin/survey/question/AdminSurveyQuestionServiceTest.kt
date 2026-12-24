package com.wemakeprice.review.api.admin.survey.question

import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.admin.survey.AdminSurveyTestData
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionDuplicateManagedName
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionInvalidInputType
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionNotFound
import com.wemakeprice.review.core.exception.ReviewSurveyQuestionObjectiveMissingItem
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrObjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionAttrSubjectiveRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionHistoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbSurveyQuestionRepository
import com.wemakeprice.review.enums.HistoryAction
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.fail

class AdminSurveyQuestionServiceTest : ReviewTestAbstract() {

    @Autowired
    private lateinit var adminSurveyQuestionService: AdminSurveyQuestionService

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

    private val empNo = "2020100001"

    fun cleanUp() {
        adminSurveyTestData.cleanUp()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @Test
    fun `searchByName - 고객질문 - 객관식`() {
        adminSurveyTestData.dataSetup()

        val customerObjectiveName = "사이즈"
        adminSurveyQuestionService.searchByName(SurveyType.CUSTOMER, customerObjectiveName).run {
            assertEquals(3, count(), "개수")

            forEach {
                when (it.managedName) {
                    "사이즈_여성의류" -> {
                        assertEquals(customerObjectiveName, it.name, "name")
                        assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("44/55/66/77/88/99~", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                    }
                    "사이즈_남성의류" -> {
                        assertEquals(customerObjectiveName, it.name, "name")
                        assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("S/M/L/XL/XXL/XXL~", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                    }
                    "사이즈_신발"   -> {
                        assertEquals(customerObjectiveName, it.name, "name")
                        assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                        assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                        assertEquals("220/230/240/250/260/270~", it.objectiveValues, "objectiveValues")
                        assertEquals("", it.subjectiveValues, "subjectiveValues")
                        assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
                    }
                    else       -> fail("발생할 수 없는 경우")
                }
            }
        }
    }

    @Test
    fun `searchByName - 고객질문 - 주관식`() {
        adminSurveyTestData.dataSetup()

        val customerSubjectiveName = "키"
        adminSurveyQuestionService.searchByName(SurveyType.CUSTOMER, customerSubjectiveName).run {
            assertEquals(1, count(), "개수")

            forEach {
                assertEquals(customerSubjectiveName, it.name, "name")
                assertEquals(SurveyType.Constants.CUSTOMER, it.typeCd, "typeCd")
                assertEquals(SurveyInputType.Constants.SUBJECTIVE, it.inputTypeCd, "inputTypeCd")
                assertEquals(SurveyInputType.Constants.SUBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                assertEquals("", it.objectiveValues, "objectiveValues")
                assertEquals("100/300/cm", it.subjectiveValues, "subjectiveValues")
                assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
            }
        }
    }

    @Test
    fun `searchByName - 상품질문 - 지문형`() {
        adminSurveyTestData.dataSetup()

        val productObjectiveName = "사이즈"
        adminSurveyQuestionService.searchByName(SurveyType.PRODUCT, productObjectiveName).run {
            assertEquals(1, count(), "개수")

            forEach {
                assertEquals(productObjectiveName, it.name, "name")
                assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                assertEquals(SurveyInputType.Constants.OBJECTIVE, it.inputTypeCd, "inputTypeCd")
                assertEquals(SurveyInputType.Constants.OBJECTIVE_TEXT, it.inputTypeText, "inputTypeText")
                assertEquals("예상보다 커요/정사이즈예요/예상보다 작아요", it.objectiveValues, "objectiveValues")
                assertEquals("", it.subjectiveValues, "subjectiveValues")
                assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
            }
        }
    }

    @Test
    fun `searchByName - 상품질문 - 별점형`() {
        adminSurveyTestData.dataSetup()

        val productRatingName = "시설"
        adminSurveyQuestionService.searchByName(SurveyType.PRODUCT, productRatingName).run {
            assertEquals(1, count(), "개수")

            forEach {
                assertEquals(productRatingName, it.name, "name")
                assertEquals(SurveyType.Constants.PRODUCT, it.typeCd, "typeCd")
                assertEquals(SurveyInputType.Constants.RATING, it.inputTypeCd, "inputTypeCd")
                assertEquals(SurveyInputType.Constants.RATING_TEXT, it.inputTypeText, "inputTypeText")
                assertEquals("", it.objectiveValues, "objectiveValues")
                assertEquals("", it.subjectiveValues, "subjectiveValues")
                assertEquals(YnFlag.Const.Y, it.useYn, "useYn")
            }
        }
    }

    @Test
    fun `existManagedName - 관리 질문명 중복검사`() {
        adminSurveyTestData.dataSetup()

        assertEquals(true, adminSurveyQuestionService.isExistsQuestion(SurveyType.CUSTOMER, "사이즈_여성의류"))
        assertEquals(true, adminSurveyQuestionService.isExistsQuestion(SurveyType.PRODUCT, "사이즈"))
        assertEquals(true, adminSurveyQuestionService.isExistsQuestion(SurveyType.PRODUCT, "색상"))
        assertEquals(false, adminSurveyQuestionService.isExistsQuestion(SurveyType.PRODUCT, "인성"))
    }

    @Test
    fun `상품질문 등록 - 주관식 - 서비스`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                               name = "서비스",
                                                               inputType = SurveyInputType.SUBJECTIVE,
                                                               itemValue = listOf(""),
                                                               useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionInvalidInputType) {
            return
        }

        fail("ReviewSurveyInvalidInputType 이 발생해야 한다.")
    }

    @Test
    fun `상품질문 등록 - 지문형 - 편리성 - 중복`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                               name = "편리성",
                                                               inputType = SurveyInputType.OBJECTIVE,
                                                               itemValue = "사용하기 편리해요/보통이에요/사용하기 불편해요".split("/"),
                                                               useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionDuplicateManagedName) {
            return
        }

        fail("ReviewSurveyQuestionDuplicateManagedName 이 발생해야 한다.")
    }

    @Test
    fun `상품질문 등록 - 지문형 - 보습력 - 빈항목 #1`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                               name = "보습력",
                                                               inputType = SurveyInputType.OBJECTIVE,
                                                               itemValue = "/중간정도에요/건조해요".split("/"),
                                                               useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `상품질문 등록 - 지문형 - 보습력 - 빈항목 #2`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                               name = "보습력",
                                                               inputType = SurveyInputType.OBJECTIVE,
                                                               itemValue = "촉촉해요//건조해요".split("/"),
                                                               useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `상품질문 등록 - 지문형 - 보습력 - 빈항목 #3`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                               name = "보습력",
                                                               inputType = SurveyInputType.OBJECTIVE,
                                                               itemValue = "촉촉해요/중간정도에요/".split("/"),
                                                               useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `상품질문 등록 - 지문형 - 보습력`() {
        adminSurveyTestData.dataSetup()

        val questionName = "보습력"
        adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                           name = questionName,
                                                           inputType = SurveyInputType.OBJECTIVE,
                                                           itemValue = "촉촉해요/중간정도에요/건조해요".split("/"),
                                                           useYn = YnFlag.Const.Y)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionName, tsq.managedName, "managedName")
            assertEquals(SurveyType.PRODUCT.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.OBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(empNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(empNo, tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeqOrderByAttrSeqAsc(tsq.questionSeq!!).run {
                assertEquals(3, count(), "지문형 항목 개수")

                forEachIndexed { idx, it ->
                    when (idx) {
                        0    -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("촉촉해요", it.itemValue, "itemValue")
                        }
                        1    -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("중간정도에요", it.itemValue, "itemValue")
                        }
                        2    -> {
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
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `상품질문 등록 - 별점형 - 가격`() {
        adminSurveyTestData.dataSetup()

        val questionName = "가격"
        adminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                           name = questionName,
                                                           inputType = SurveyInputType.RATING,
                                                           itemValue = listOf(""),
                                                           useYn = YnFlag.Const.Y)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionName, tsq.managedName, "managedName")
            assertEquals(SurveyType.PRODUCT.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.RATING.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(empNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(empNo, tsq.chgEmpNo, "chgEmpNo")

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
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객질문 등록 - 별점형 - 서비스`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                name = "서비스",
                                                                managedName = "서비스",
                                                                inputType = SurveyInputType.RATING,
                                                                useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionInvalidInputType) {
            return
        }

        fail("ReviewSurveyInvalidInputType 이 발생해야 한다.")
    }

    @Test
    fun `고객질문 등록 - 객관식 - 사이즈_신발 - 중복`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                name = "사이즈",
                                                                managedName = "사이즈_신발",
                                                                inputType = SurveyInputType.OBJECTIVE,
                                                                itemValue = "220/230/240/250/260/270~".split("/"),
                                                                useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionDuplicateManagedName) {
            return
        }

        fail("ReviewSurveyQuestionDuplicateManagedName 이 발생해야 한다.")
    }

    @Test
    fun `고객질문 등록 - 객관식 - 신발_발볼 - 빈항목 #1`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                name = "발볼",
                                                                managedName = "신발_발볼",
                                                                inputType = SurveyInputType.OBJECTIVE,
                                                                itemValue = "/보통/좁음".split("/"),
                                                                useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `고객질문 등록 - 객관식 - 신발_발볼 - 빈항목 #2`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                name = "발볼",
                                                                managedName = "신발_발볼",
                                                                inputType = SurveyInputType.OBJECTIVE,
                                                                itemValue = "넓음//좁음".split("/"),
                                                                useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `고객질문 등록 - 객관식 - 신발_발볼 - 빈항목 #3`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                name = "발볼",
                                                                managedName = "신발_발볼",
                                                                inputType = SurveyInputType.OBJECTIVE,
                                                                itemValue = "넓음/보통/".split("/"),
                                                                useYn = YnFlag.Const.Y)
        } catch (e: ReviewSurveyQuestionObjectiveMissingItem) {
            return
        }

        fail("ReviewSurveyQuestionObjectiveMissingItem 이 발생해야 한다.")
    }

    @Test
    fun `고객질문 등록 - 객관식 - 신발_발볼`() {
        adminSurveyTestData.dataSetup()

        val questionName = "발볼"
        val questionManagedName = "신발_발볼"
        adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                            name = questionName,
                                                            managedName = questionManagedName,
                                                            inputType = SurveyInputType.OBJECTIVE,
                                                            itemValue = "넓음/보통/좁음".split("/"),
                                                            useYn = YnFlag.Const.Y)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionManagedName, tsq.managedName, "managedName")
            assertEquals(SurveyType.CUSTOMER.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.OBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(empNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(empNo, tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq(tsq.questionSeq!!).run {
                assertEquals(3, count(), "객관식 항목 개수")

                forEachIndexed { idx, it ->
                    when (idx) {
                        0    -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("넓음", it.itemValue, "itemValue")
                        }
                        1    -> {
                            assertEquals(tsq.questionSeq, it.questionSeq, "questionSeq")
                            assertEquals("보통", it.itemValue, "itemValue")
                        }
                        2    -> {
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
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객질문 등록 - 주관식 - 향수_사용연령`() {
        adminSurveyTestData.dataSetup()

        val questionName = "사용연령"
        val questionManagedName = "향수_사용연령"
        adminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                            name = questionName,
                                                            managedName = questionManagedName,
                                                            inputType = SurveyInputType.SUBJECTIVE,
                                                            itemUnit = "세",
                                                            validRangeStart = 15,
                                                            validRangeEnd = 150,
                                                            useYn = YnFlag.Const.Y)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)?.let { tsq ->
            assertNotNull(tsq.questionSeq, "questionSeq")
            assertEquals(questionName, tsq.name, "name")
            assertEquals(questionManagedName, tsq.managedName, "managedName")
            assertEquals(SurveyType.CUSTOMER.code, tsq.typeCd, "typeCd")
            assertEquals(SurveyInputType.SUBJECTIVE.code, tsq.inputTypeCd, "inputTypeCd")
            assertEquals(YnFlag.Const.Y, tsq.useYn, "useYn")
            assertEquals(empNo, tsq.regEmpNo, "regEmpNo")
            assertEquals(empNo, tsq.chgEmpNo, "chgEmpNo")

            tbSurveyQuestionAttrObjectiveRepository.findByQuestionSeq(tsq.questionSeq!!).run {
                assertEquals(0, count(), "객관식 항목 개수")
            }

            tbSurveyQuestionAttrSubjectiveRepository.findByQuestionSeq(tsq.questionSeq!!)?.run {
                assertNotNull(attrSeq, "attrSeq")
                assertEquals(tsq.questionSeq!!, questionSeq, "questionSeq")
                assertEquals("세", itemUnit, "itemUnit")
                assertEquals(15, validRangeStart, "validRangeStart")
                assertEquals(150, validRangeEnd, "validRangeEnd")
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
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `상품 질문 - 사용 여부 수정 - ReviewSurveyQuestionNotFound`() {
        adminSurveyTestData.dataSetup()

        try {
            adminSurveyQuestionService.updateQuestionUsableYn(empNo = empNo,
                                                              questionSeq = 0L,
                                                              useYn = YnFlag.Const.N)
        } catch (e: ReviewSurveyQuestionNotFound) {
            return
        }

        fail("ReviewSurveyQuestionNotFound 이 발생해야 한다.")
    }

    @Test
    fun `상품 질문 - 사용 여부 수정 - 사이즈 - 사용안함`() {
        adminSurveyTestData.dataSetup()

        val questionManagedName = "사이즈"
        val tbSurveyQuestion = tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!

        adminSurveyQuestionService.updateQuestionUsableYn(empNo = empNo,
                                                          questionSeq = tbSurveyQuestion.questionSeq!!,
                                                          useYn = YnFlag.Const.N)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.run {
            assertEquals(tbSurveyQuestion.questionSeq, questionSeq, "questionSeq")
            assertEquals(YnFlag.Const.N, useYn, "useYn")
            assertEquals(empNo, chgEmpNo, "chgEmpNo")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.UPDATE.code, it.actionCd, "actionCd")
                    assertEquals(questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(name, it.name, "name")
                    assertEquals(managedName, it.managedName, "managedName")
                    assertEquals(typeCd, it.typeCd, "typeCd")
                    assertEquals(inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(useYn, it.useYn, "useYn")
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }

    @Test
    fun `고객 질문 - 사용 여부 수정 - 사이즈_여성의류 - 사용안함`() {
        adminSurveyTestData.dataSetup()

        val questionManagedName = "사이즈_여성의류"
        val tbSurveyQuestion = tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!

        adminSurveyQuestionService.updateQuestionUsableYn(empNo = empNo,
                                                          questionSeq = tbSurveyQuestion.questionSeq!!,
                                                          useYn = YnFlag.Const.N)
                .run {
                    assertEquals(true, this)
                }

        tbSurveyQuestionRepository.findByManagedName(questionManagedName)!!.run {
            assertEquals(tbSurveyQuestion.questionSeq, questionSeq, "questionSeq")
            assertEquals(YnFlag.Const.N, useYn, "useYn")
            assertEquals(empNo, chgEmpNo, "chgEmpNo")

            tbSurveyQuestionHistoryRepository.findAll().run {
                assertEquals(1, count(), "히스토리 개수")

                forEach {
                    assertNotNull(it.historyNo, "historyNo")
                    assertEquals(HistoryAction.UPDATE.code, it.actionCd, "actionCd")
                    assertEquals(questionSeq, it.questionSeq, "questionSeq")
                    assertEquals(name, it.name, "name")
                    assertEquals(managedName, it.managedName, "managedName")
                    assertEquals(typeCd, it.typeCd, "typeCd")
                    assertEquals(inputTypeCd, it.inputTypeCd, "inputTypeCd")
                    assertEquals(useYn, it.useYn, "useYn")
                    assertEquals(empNo, it.regEmpNo, "regEmpNo")
                }
            }
        }
    }
}