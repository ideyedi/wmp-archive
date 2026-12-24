package com.wemakeprice.review.api.user.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.core.json.JsonDecryptLongDeserializer
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import io.swagger.annotations.ApiModelProperty

data class UserInfoResponse(
        @ApiModelProperty(notes = "암호화 된 리뷰어 m_id", required = true)
        @get:ApiModelProperty(notes = "암호화 된 리뷰어 m_id", required = true)
        @get:JsonSerialize(using = JsonEncryptLongSerializer::class)
        @get:JsonDeserialize(using = JsonDecryptLongDeserializer::class)
        @get:JsonProperty("mId")
        var mId: Long
)