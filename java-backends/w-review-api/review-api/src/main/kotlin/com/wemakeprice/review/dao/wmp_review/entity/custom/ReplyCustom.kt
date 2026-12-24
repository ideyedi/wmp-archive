package com.wemakeprice.review.dao.wmp_review.entity.custom

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class ReplyCustom(
        @ApiModelProperty(notes = "댓글 대댓글 키", required = true)
        @Id
        @Column(name = "replySeq")
        var replySeq: BigInteger = 0.toBigInteger(),

        @Column(name = "mId")
        @ApiModelProperty(notes = "mId", required = true)
        var mId: Long = 0.toLong(),

        @Column(name = "nickName")
        @ApiModelProperty(notes = "유저 닉네임", required = true)
        var nickName: String = "",

        @Column(name = "imageUri")
        @ApiModelProperty(notes = "유저 프로필 이미지", required = true)
        var imageUri: String = "",

        @Column(name = "regDt")
        @ApiModelProperty(notes = "등록 일시", required = true)
        var regDt: Date = Date(),

        @Column(name = "helpfulCount")
        @ApiModelProperty(notes = "좋아요 수", required = true)
        var helpfulCount: Int = 0,

        @Column(name = "replySeqParent")
        @ApiModelProperty(notes = "부모댓글 키 -> 댓글 : 0 , 대댓글 : 부모댓글", required = true)
        var replySeqParent: BigInteger = 0.toBigInteger(),

        @Column(name = "content")
        @ApiModelProperty(notes = "댓글 대댓글 내용", required = true)
        var content: String = "",

        @Column(name = "isMine")
        @ApiModelProperty(notes = "본인 글 여부", required = true)
        @get:ApiModelProperty(notes = "본인 글 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean = false,

        @Column(name = "isLike")
        @ApiModelProperty(notes = "본인 좋아요 여부", required = true)
        @get:ApiModelProperty(notes = "본인 좋아요 여부", required = true)
        @get:JsonProperty("isLike")
        var isLike: Boolean = false,

        @Column(name = "isReport")
        @ApiModelProperty(notes = "본인 신고 여부", required = true)
        @get:ApiModelProperty(notes = "본인 신고 여부", required = true)
        var isReport: Boolean = false,

        @Column(name = "isBanUser")
        @ApiModelProperty(notes = "본인 차단 유저 여부", required = true)
        @get:ApiModelProperty(notes = "본인 차단 유저 여부", required = true)
        var isBanUser: Boolean = false,

        @Column(name = "delYn")
        @ApiModelProperty(notes = "삭제 여부", required = true)
        var delYn: String = "",

        @Column(name = "blindYn")
        @ApiModelProperty(notes = "블라인드 여부", required = true)
        var blindYn: String = "",

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
)