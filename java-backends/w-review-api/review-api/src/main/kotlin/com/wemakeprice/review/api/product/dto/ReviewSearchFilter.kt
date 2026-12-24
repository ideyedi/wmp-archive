package com.wemakeprice.review.api.product.dto

import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import io.swagger.annotations.ApiModelProperty

data class ReviewSearchFilter(
        @ApiModelProperty(notes = "페이지로 보여줄 경우 페이지 번호", required = true)
        val page: Long = 1,

        @ApiModelProperty(notes = "리턴 개수", required = false)
        val limit: Long = 10,

        @ApiModelProperty(notes = "정렬 타입 (최신순: RECENTLY | 베스트순: BEST)", required = false)
        val sortType: Review20SortType = Review20SortType.BEST,

        @ApiModelProperty(notes = "평점별 보기 (TOTAL | SCORE1 | SCORE2 | SCORE3 | SCORE4 | SCORE5)", required = false)
        val viewScoreType: Review20ViewScoreType = Review20ViewScoreType.TOTAL,

        @ApiModelProperty(notes = "서베이 검색 핕터 목록", required = true)
        val surveySearchFilterParams: List<SurveyTypes.SearchFilterParamItem> = listOf()
)