package com.wemakeprice.review.common.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.ApiModelProperty

@JsonInclude(JsonInclude.Include.NON_NULL)
open class Navigator(
        @ApiModelProperty(notes = "노출 텍스트", required = false)
        open var text: String? = null,
        @ApiModelProperty(notes = "텍스트에 담긴 내용", required = false)
        open var content: Any? = null,
        @ApiModelProperty(notes = "이미지 주소", required = false)
        open var imageUri: String? = null
)