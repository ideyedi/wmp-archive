package com.wemakeprice.review.api.user.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class UserWritableProductList(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "작성가능 후기 개수", required = true)
        var writableCount: Long = -1L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "작성가능 후기", required = true)
        var userWritableProducts: List<UserWritableProduct> = emptyList(),

        @ApiModelProperty(notes = "페이지 정보", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var pagination: Pagination? = null
)