package com.wemakeprice.review.api.admin.topic.v4.feed.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import io.swagger.annotations.ApiModelProperty

data class ReviewTopicTeedParam(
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
        @ApiModelProperty(notes = "토픽 SEQ", required = true)
        var topicSeq: Long = 0L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽명", required = true)
        var topicName: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "대대카테고리 코드", required = true)
        var gcateCd: Long = 0L,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String? = ""
) {
    constructor(dispStartDt: String,
                dispEndDt: String,
                searchType: TopicFeedSearchEnumType?,
                searchContent: String?,
                useYn: String?
    ) : this(
            dispStartDt = dispStartDt,
            dispEndDt = dispEndDt,
            useYn = useYn,
            searchType = searchType?.let { searchType.code }
    ) {
        if (TopicFeedSearchEnumType.TOPIC_SEQ.code == this.searchType && !searchContent.isNullOrBlank()) {
            try {
                this.topicSeq = searchContent.toLong()
            } catch (e: Exception) {
                throw ReviewAdminValidationException(ResponseCode.NOT_VALID_SEARCH_CONTENT)
            }
        } else if (TopicFeedSearchEnumType.TOPIC_NAME.code == this.searchType && !searchContent.isNullOrBlank()) {
            this.topicName = searchContent.toString()
        } else if (TopicFeedSearchEnumType.G_CATE_CD.code == this.searchType && !searchContent.isNullOrBlank()) {
            this.gcateCd = searchContent.toLong()
        }
    }
}

