package com.wemakeprice.review.api.admin.common.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.annotations.Api
import io.swagger.annotations.ApiModelProperty
import lombok.Data

@Data
@Api(description = "Admin 공통 결과메세지")
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ResultMessageAdmin(
        @ApiModelProperty(notes = "성공 여부 문자열", required = true)
        var result: String = "success",

        @ApiModelProperty(notes = "출력할 메시지", required = true)
        var message: String? = null
)
