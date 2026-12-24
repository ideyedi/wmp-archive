package com.wemakeprice.review.api.admin.survey.question

import com.wemakeprice.review.api.admin.survey.question.dto.SurveyQuestion
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.enums.SurveyType
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import javax.validation.Valid

@RestController
@RequestMapping("/admin/survey/question")
@Api(tags = ["서베이 - 어드민 API"], description = "어드민에서 사용하는 서베이 상품/고객 질문 관리 API")
class AdminSurveyQuestionController(
        private val AdminSurveyQuestionService: AdminSurveyQuestionService
) {

    @ApiOperation(value = "상품/고객 질문명으로 검색")
    @GetMapping("/$API_VERSION_2_1/search/{surveyType}", produces = [MediaType.APPLICATION_JSON_UTF8_VALUE])
    fun searchByName(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @PathVariable
            @ApiParam(name = "surveyType", value = "PRODUCT: 상품질문, CUSTOMER: 고객질문", required = true)
            surveyType: SurveyType,

            @ApiParam(name = "searchParam", value = "검색 파라미터", required = true)
            @Valid searchParam: SurveyQuestion.SearchParam
    ): Response<SurveyQuestion.SearchResult> =
            Response(
                    data = SurveyQuestion.SearchResult(
                            AdminSurveyQuestionService.searchByName(surveyType, searchParam.name)
                    )
            )

    @ApiOperation(value = "상품/고객 질문명 중복 검사")
    @GetMapping("/$API_VERSION_2_1/{surveyType}/existManagedName", produces = [MediaType.APPLICATION_JSON_UTF8_VALUE])
    fun existManagedName(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @PathVariable
            @ApiParam(name = "surveyType", value = "PRODUCT: 상품질문, CUSTOMER: 고객질문", required = true)
            surveyType: SurveyType,

            @RequestParam(required = true)
            @ApiParam(name = "managedName", value = "관리 질문명", required = true)
            managedName: String
    ): Response<SurveyQuestion.DuplicationResult> =
            Response(
                    data = SurveyQuestion.DuplicationResult(
                            exists = AdminSurveyQuestionService.isExistsQuestion(surveyType, managedName)
                    )
            )

    @ApiOperation(value = "상품 질문 등록")
    @PostMapping("/$API_VERSION_2_1/product")
    fun registerProductQuestion(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @RequestBody
            @ApiParam(name = "postRequest", value = "등록 파라미터", required = true)
            registerParam: SurveyQuestion.ProductRegisterParam
    ): Response<SurveyQuestion.RegisterResult> =
            Response(
                    data = SurveyQuestion.RegisterResult(
                            success = AdminSurveyQuestionService.registerProductQuestion(empNo = empNo,
                                                                                         name = registerParam.name,
                                                                                         inputType = registerParam.inputType,
                                                                                         itemValue = registerParam.itemValue,
                                                                                         useYn = registerParam.useYn)
                    )
            )

    @ApiOperation(value = "고객 질문 등록")
    @PostMapping("/$API_VERSION_2_1/customer")
    fun registerCustomerQuestion(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @RequestBody
            @ApiParam(name = "postRequest", value = "등록 파라미터", required = true)
            registerParam: SurveyQuestion.CustomerRegisterParam
    ): Response<SurveyQuestion.RegisterResult> =
            Response(
                    data = SurveyQuestion.RegisterResult(
                            success = AdminSurveyQuestionService.registerCustomerQuestion(empNo = empNo,
                                                                                          name = registerParam.name,
                                                                                          managedName = registerParam.managedName,
                                                                                          inputType = registerParam.inputType,
                                                                                          itemValue = registerParam.itemValue,
                                                                                          itemUnit = registerParam.itemUnit,
                                                                                          validRangeStart = registerParam.validRangeStart,
                                                                                          validRangeEnd = registerParam.validRangeEnd,
                                                                                          useYn = registerParam.useYn)
                    )
            )

    @ApiOperation(value = "상품/고객 질문 사용 여부 수정")
    @PutMapping("/$API_VERSION_2_1/{questionSeq}/usable")
    fun putQuestionUsableYn(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @PathVariable
            @ApiParam(name = "questionSeq", value = "질문 Seq", required = true)
            questionSeq: Long,

            @RequestBody
            @ApiParam(name = "updateParam", value = "사용 여부: y, n", required = true)
            updateParam: SurveyQuestion.UpdateParam
    ): Response<SurveyQuestion.UpdateResult> =
            Response(
                    data = SurveyQuestion.UpdateResult(
                            success = AdminSurveyQuestionService.updateQuestionUsableYn(empNo,
                                                                                        questionSeq,
                                                                                        updateParam.useYn)
                    )
            )
}