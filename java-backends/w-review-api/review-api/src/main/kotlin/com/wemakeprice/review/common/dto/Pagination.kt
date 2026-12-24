package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

data class Pagination(
        @ApiModelProperty(notes = "블럭 시작 번호", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val blockStart: Long? = null,

        @ApiModelProperty(notes = "블럭 끝 번호", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val blockEnd: Long? = null,

        @ApiModelProperty(notes = "현재 페이지", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val page: Long? = null,

        @ApiModelProperty(notes = "페이지당 게시물 수", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val limit: Long? = null,

        @ApiModelProperty(notes = "전체 게시물 수", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val totalCount: Long? = null,

        @ApiModelProperty(notes = "전체 페이지 수", required = false)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        val totalPage: Long? = null
)