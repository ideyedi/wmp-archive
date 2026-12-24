package com.wemakeprice.review.api.ranking.dto

import io.swagger.annotations.ApiModelProperty

data class UserRankingAppContainer(
        @ApiModelProperty(notes = "유저 랭킹", required = true)
        val userRanking: UserRankingContainer
)