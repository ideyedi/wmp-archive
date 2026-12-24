package com.wemakeprice.review.api.admin.survey.category

import com.wemakeprice.review.api.admin.survey.category.dto.MappingQuestionSeqList
import com.wemakeprice.review.api.admin.survey.category.dto.SurveyCategory
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import javax.validation.Valid

@RestController
@RequestMapping("/admin/survey/category")
@Api(tags = ["서베이 - 어드민 API"], description = "어드민에서 사용하는 서베이 카테고리 설정 API")
class AdminSurveyCategoryController(
        private val adminSurveyCategoryService: AdminSurveyCategoryService
) {

    @ApiOperation(value = "카테고리 조회")
    @GetMapping("/$API_VERSION_2_1/search", produces = [MediaType.APPLICATION_JSON_UTF8_VALUE])
    fun searchByName(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @ApiParam(name = "searchParam", value = "검색 파라미터", required = true)
            @Valid searchParam: SurveyCategory.SearchParam
    ): Response<SurveyCategory.SearchResult> =
            Response(
                    data = SurveyCategory.SearchResult(
                            category = SurveyCategory.SearchResult.CategoryResult(
                                    list = adminSurveyCategoryService.retrieveCategory(searchParam.categoryGroup,
                                                                                       searchParam.cateCd)),
                            question = SurveyCategory.SearchResult.QuestionResult(
                                    list = adminSurveyCategoryService.retrieveQuestion(searchParam.cateCd))
                    )
            )

    @ApiOperation(value = "카테고리 질문 매핑")
    @PutMapping("/$API_VERSION_2_1/question/{categoryCd}")
    fun putMappingQuestion(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String,

            @PathVariable
            categoryCd: Long,

            @RequestBody
            mappingQuestionSeqList: MappingQuestionSeqList
    ): Response<DefaultResponse> =
            Response(
                    data = DefaultResponse(
                            isSuccess = adminSurveyCategoryService.mappingQuestion(empNo,
                                                                                   categoryCd,
                                                                                   mappingQuestionSeqList)
                    )
            )

    @ApiOperation(value = "카테고리별 질문리스트 조회(엑셀 다운로드용)")
    @GetMapping("/$API_VERSION_2_1/question/listForExcelDownload", produces = [MediaType.APPLICATION_JSON_UTF8_VALUE])
    fun questionListForExcelDownload(
            @RequestHeader(name = AdminHeaderKey.EMPLOYEE_NUMBER, required = true)
            empNo: String
    ): Response<SurveyCategory.CategoryQuestionListResult> =
            Response(
                    data = SurveyCategory.CategoryQuestionListResult(
                            list = adminSurveyCategoryService.getCategoryQuestionList()
                    )
            )
}