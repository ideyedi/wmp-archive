package com.wemakeprice.review.api.ranking.dto

import com.fasterxml.jackson.annotation.JsonUnwrapped
import com.wemakeprice.review.common.dto.Navigator
import io.swagger.annotations.ApiModelProperty

data class UserRankingInfo(
        @ApiModelProperty(notes = "중간에 보여줄 띠 정보", required = true)
        var bars: List<Navigator>,

        @ApiModelProperty(notes = "최초 화면에 불러올 유저 랭킹들", required = true)
        var userRanking: UserRankingContainer,

        @ApiModelProperty(notes = "랭킹 리스트 API를 호출할 때 사용하는 타임스탬프", required = true)
        var timestamp: Long
) {

    constructor(userRanking: UserRankingContainer, timestamp: Long) : this(
            bars = listOf(
                    Navigator(
                            text = "TOP <b>101 ~</b>",
                            content = 100
                    ),
                    Navigator(
                            text = "TOP <b>501 ~</b>",
                            content = 500
                    )
            ),
            userRanking = userRanking,
            timestamp = timestamp
    )

}

data class UserRankingInfoForApp(
        @ApiModelProperty(notes = "리뷰어 랭킹 제목", required = true)
        val reviewRankingMessage: String,

        @ApiModelProperty(notes = "명예의전당 제목", required = true)
        val topReviewerMessage: String,

        @ApiModelProperty(notes = "후기작성 메세지", required = true)
        val writtenMessage: String,

        @ApiModelProperty(notes = "도움됨 메세지", required = true)
        val helpfulMessage: String,

        @ApiModelProperty(notes = "랭킹 올리는 법", required = true)
        val reviewRanking: Navigator,

        @get:JsonUnwrapped
        val userRankingInfo: UserRankingInfo
) {

    constructor(userRankingInfo: UserRankingInfo) : this(
            reviewRankingMessage = "리뷰어 랭킹",
            topReviewerMessage = "명예의 전당 리뷰어 TOP3",
            writtenMessage = "후기 : ",
            helpfulMessage = "도움 : ",
            reviewRanking = Navigator(
                    text = "리뷰어 랭킹 올리는 방법",
                    content = "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다." +
                              " 또한 실명을 사용하면 상품평에 대한 신뢰도가 올라갑니다.<br/><br/>" +
                              "단, 같은 단어를 복사해서 올리거나 리뷰가 해당 상품과 연관이 없는 경우 랭킹이 하락될 수 있습니다."
            ),
            userRankingInfo = userRankingInfo
    )

}
