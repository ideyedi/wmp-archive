package com.wemakeprice.review.api.review.v4.dto

import com.wemakeprice.review.api.topic.v4.dto.TopicRequest
import com.wemakeprice.review.common.dto.OgTagInfo
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger


data class ReviewRequestV4(
        @ApiModelProperty(notes = "상품 만족도", required = true)
        val satisfaction: Int?,

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var content: String,

        @ApiModelProperty(notes = "첨부 이미지 리스트", required = true)
        var imageAttachSeqList: List<BigInteger>,

        @ApiModelProperty(notes = "토픽 리스트", required = false)
        var topicList: List<TopicRequest>? = listOf(),

        @ApiModelProperty(notes = "OG TAG 메타 정보", required = false)
        var ogTagMetaInfo: OgTagInfo? = OgTagInfo()
)