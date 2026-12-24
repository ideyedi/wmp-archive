package com.wemakeprice.review.api.review.v4.dto

import io.swagger.annotations.ApiModelProperty

data class ReplyRequest(
        @ApiModelProperty(notes = "댓글/ 대댓글 내용", required = true)
        val comment: String
)
