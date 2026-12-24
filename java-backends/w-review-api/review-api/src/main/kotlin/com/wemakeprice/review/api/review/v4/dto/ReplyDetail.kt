package com.wemakeprice.review.api.review.v4.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.wemakeprice.review.common.dto.badge.BadgeSns
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*

data class ReplyDetail(
        @ApiModelProperty(notes = "댓글 대댓글 키", required = true)
        var replySeq: BigInteger = 0.toBigInteger(),

        @ApiModelProperty(notes = "암호화 mId", required = true)
        @get:ApiModelProperty(notes = "암호화 mId", required = true)
        @get:JsonProperty("mId")
        var mId: String = "",

        @ApiModelProperty(notes = "유저 닉네임", required = true)
        var nickName: String = "",

        @ApiModelProperty(notes = "유저 프로필 이미지", required = true)
        var imageUri: String = "",

        @ApiModelProperty(notes = "등록 일시", required = true)
        var regDt: Date = Date(),

        @ApiModelProperty(notes = "등록 일시 -> ~~ 시간 전 변환 텍스트", required = true)
        var regDate: String? = "",

        @ApiModelProperty(notes = "좋아요 수", required = true)
        var helpfulCount: Int = 0,

        @ApiModelProperty(notes = "부모댓글 키 -> 댓글 : 0 , 대댓글 : 부모댓글", required = true)
        var replySeqParent: BigInteger = 0.toBigInteger(),

        @ApiModelProperty(notes = "댓글 대댓글 내용", required = true)
        var content: String = "",

        @ApiModelProperty(notes = "본인 글 여부", required = true)
        @get:ApiModelProperty(notes = "본인 글 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean = false,

        @ApiModelProperty(notes = "본인 좋아요 여부", required = true)
        @get:ApiModelProperty(notes = "본인 좋아요 여부", required = true)
        @get:JsonProperty("isLike")
        var isLike: Boolean = false,

        @ApiModelProperty(notes = "본인 신고 여부", required = true)
        @get:ApiModelProperty(notes = "본인 신고 여부", required = true)
        @get:JsonProperty("isReport")
        var isReport: Boolean = false,

        @ApiModelProperty(notes = "본인 차단 유저 여부", required = true)
        @get:ApiModelProperty(notes = "본인 차단 유저 여부", required = true)
        @get:JsonProperty("isBanUser")
        var isBanUser: Boolean = false,

        @ApiModelProperty(notes = "삭제 여부", required = true)
        @get:ApiModelProperty(notes = "삭제 여부", required = true)
        @get:JsonProperty("isDeleted")
        var isDeleted: Boolean = false,

        @ApiModelProperty(notes = "블라인드 여부", required = true)
        @get:ApiModelProperty(notes = "블라인드 여부", required = true)
        @get:JsonProperty("isBlind")
        var isBlind: Boolean = false,

        @ApiModelProperty(notes = "유저가 가진 배지들", required = true)
        var badge: BadgeSns = BadgeSns(),

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
)
