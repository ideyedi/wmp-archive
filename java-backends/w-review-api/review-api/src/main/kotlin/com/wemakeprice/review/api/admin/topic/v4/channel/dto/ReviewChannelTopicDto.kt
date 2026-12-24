package com.wemakeprice.review.api.admin.topic.v4.channel.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.dao.wmp_review.entity.TbTopic
import com.wemakeprice.review.lib.toLocalDateTime
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.time.format.DateTimeFormatter

data class ReviewChannelTopicDto(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽 시퀀스", required = true)
        var topicSeq: BigInteger = 0.toBigInteger(),
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "토픽명", required = true)
        var topicName: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시순서", required = true)
        var priority: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 시작일(yyyy-MM-dd HH:mm)", required = true)
        var dispStartDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전시 종료일(yyyy-MM-dd HH:mm)", required = true)
        var dispEndDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "사용여부", required = true)
        var useYn: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록피드 수", required = true)
        var feedCount: Long = 0L,
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록자 이름", required = true)
        var regEmpNm: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "수정자 이름", required = true)
        var chgEmpNm: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "등록일시", required = true)
        var regDt: String = "",
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "수정일시", required = true)
        var chgDt: String = ""
) {
    constructor(tbTopic: TbTopic) : this(
            topicSeq = tbTopic.topicSeq!!,
            topicName = tbTopic.topicName,
            priority = tbTopic.priority,
            dispStartDt = tbTopic.dispStartDt.toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).toString(),
            dispEndDt = tbTopic.dispEndDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            useYn = tbTopic.useYn,
            regEmpNm = tbTopic.regEmpNm,
            chgEmpNm = tbTopic.chgEmpNm,
            regDt = tbTopic.regDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString(),
            chgDt = tbTopic.chgDt.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .toString()
    )
}