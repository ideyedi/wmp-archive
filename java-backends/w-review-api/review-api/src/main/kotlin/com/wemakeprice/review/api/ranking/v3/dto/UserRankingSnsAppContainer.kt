package com.wemakeprice.review.api.ranking.v3.dto

import io.swagger.annotations.ApiModelProperty

data class UserRankingSnsAppContainer(
        @ApiModelProperty(notes = "유저 랭킹", required = true)
        val userRanking: UserRankingSnsContainer
)