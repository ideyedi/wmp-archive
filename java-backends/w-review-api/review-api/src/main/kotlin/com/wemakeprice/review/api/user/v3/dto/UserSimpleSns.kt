package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import io.swagger.annotations.ApiModelProperty

data class UserSimpleSns(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "유저명(마스킹ID)", required = true)
        var userName: String = ""
) {
    constructor(tbUser: TbUser) : this() {
        profileImageUri = tbUser.profileImageUri
        userName = tbUser.nickname
    }
}