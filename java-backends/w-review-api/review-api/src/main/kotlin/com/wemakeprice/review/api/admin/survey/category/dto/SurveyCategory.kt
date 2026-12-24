package com.wemakeprice.review.api.admin.survey.category.dto

import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryItem
import com.wemakeprice.review.dao.wmp_review.entity.custom.CategoryQuestion
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyQuestionAttribute
import com.wemakeprice.review.enums.SurveyType
import io.swagger.annotations.ApiModelProperty

class SurveyCategory {
    data class SearchParam(
            @ApiModelProperty(notes = "카테고리 분류", required = true)
            var categoryGroup: String,

            @ApiModelProperty(notes = "카테고리 코드", required = true)
            var cateCd: Long = 0
    )

    data class SearchResult(
            @ApiModelProperty(notes = "카테고리 데이터", required = true)
            val category: CategoryResult,

            @ApiModelProperty(notes = "질문 데이터", required = true)
            val question: QuestionResult
    ) {
        data class QuestionResult(
                @ApiModelProperty(notes = "상품 질문", required = true)
                val products: List<SurveyQuestionAttribute>,

                @ApiModelProperty(notes = "고객 질문", required = true)
                val customers: List<SurveyQuestionAttribute>
        ) {
            constructor(list: List<SurveyQuestionAttribute>) : this(
                    products = list.filter { it.typeCd == SurveyType.PRODUCT.code },
                    customers = list.filter { it.typeCd == SurveyType.CUSTOMER.code }
            )
        }

        data class CategoryResult(
                @ApiModelProperty(notes = "동일 질문 적용 카테고리", required = true)
                val sameQuestions: List<CategoryItem>,

                @ApiModelProperty(notes = "다른 질문 적용 카테고리", required = true)
                val differentQuestions: List<CategoryItem>
        ) {
            constructor(list: List<CategoryItem>) : this(
                    sameQuestions = list.filter { it.hasSameQuestion },
                    differentQuestions = list.filter { !it.hasSameQuestion }
            )
        }
    }

    data class CategoryQuestionListResult(
            @ApiModelProperty(notes = "카테고리별 질문 리스트")
            var list: List<CategoryQuestion>
    )
}