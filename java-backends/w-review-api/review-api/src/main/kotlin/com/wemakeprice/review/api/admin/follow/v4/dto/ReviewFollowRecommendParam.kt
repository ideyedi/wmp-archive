package com.wemakeprice.review.api.admin.follow.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import io.swagger.annotations.ApiModelProperty

data class ReviewFollowRecommendParam(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일", required = true)
        var dispStartDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일", required = true)
        var dispEndDt: String,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "검색조건", required = true)
        var searchType: String?,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "mid", required = true)
        var mId: Long = 0L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "닉네임", required = true)
        var nickname: String = "",

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String? = ""
) {
    constructor(dispStartDt: String,
                dispEndDt: String,
                searchEnumType: FollowRecommendSearchEnumType?,
                searchContent: String?,
                useYn: String?
    ) : this(
            dispStartDt = dispStartDt,
            dispEndDt = dispEndDt,
            useYn = useYn,
            searchType = searchEnumType?.let { searchEnumType!!.code }
    ) {
        if (FollowRecommendSearchEnumType.MID.code == this.searchType && searchContent != null && searchContent != "") {
            try {
                this.mId = searchContent?.let { it.toLong() }!!
            } catch (e: Exception) {
                throw ReviewAdminValidationException(ResponseCode.NOT_VALID_MID)
            }
        } else if (FollowRecommendSearchEnumType.NICKNAME.code == this.searchType && searchContent != null) {
            this.nickname = searchContent.toString()
        }
    }
}

