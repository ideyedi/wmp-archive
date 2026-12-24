package com.wemakeprice.review.api.product.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.wemakeprice.review.common.dto.Pagination
import io.swagger.annotations.ApiModelProperty

data class ProductPhotoReviewList(
        @ApiModelProperty(notes = "포토후기 개수", required = true)
        var photoReviewCount: Long = 0,

        @ApiModelProperty(notes = "포토후기 리스트", required = true)
        var photoReviewImages: List<PhotoReviewImageForProductDto> = listOf(),

        @ApiModelProperty(notes = "포토후기 페이지 정보", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var pagination: Pagination? = null
)