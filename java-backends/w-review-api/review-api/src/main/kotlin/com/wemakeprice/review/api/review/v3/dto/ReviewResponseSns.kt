package com.wemakeprice.review.api.review.v3.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.common.dto.badge.BadgeSns
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import com.wemakeprice.review.core.json.JsonDecryptLongDeserializer
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*

data class ReviewResponseSns(
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상품번호", required = true)
        var productNo: BigInteger = BigInteger.valueOf(-1),

        @ApiModelProperty(notes = "상품명", required = true)
        var productName: String,

        @ApiModelProperty(notes = "옵션명", required = true)
        var optionName: String,

        @ApiModelProperty(notes = "암호화 된 리뷰어 m_id", required = true)
        @get:ApiModelProperty(notes = "암호화 된 리뷰어 m_id", required = true)
        @get:JsonSerialize(using = JsonEncryptLongSerializer::class)
        @get:JsonDeserialize(using = JsonDecryptLongDeserializer::class)
        @get:JsonProperty("mId")
        var mId: Long,

        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        var userName: String,

        @ApiModelProperty(notes = "성인 상품 여부", required = true)
        @get:ApiModelProperty(notes = "성인 상품 여부", required = true)
        @get:JsonProperty("isAdult")
        var isAdult: Boolean,

        @ApiModelProperty(notes = "본인 신고 여부", required = true)
        @get:ApiModelProperty(notes = "본인 신고 여부", required = true)
        @get:JsonProperty("isReported")
        var isReported: Boolean,

        @ApiModelProperty(notes = "블라인드 여부", required = true)
        @get:ApiModelProperty(notes = "블라인드 여부", required = true)
        @get:JsonProperty("isBlind")
        var isBlind: Boolean,

        @ApiModelProperty(notes = "차단 여부", required = true)
        @get:ApiModelProperty(notes = "차단 여부", required = true)
        @get:JsonProperty("isBanned")
        var isBanned: Boolean,

        @ApiModelProperty(notes = "자신이 작성한 여부", required = true)
        @get:ApiModelProperty(notes = "자신이 작성한 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean,

        @ApiModelProperty(notes = "도움이 돼요 눌림 여부", required = true)
        @get:ApiModelProperty(notes = "도움이 돼요 눌림 여부", required = true)
        @get:JsonProperty("isHelpful")
        var isHelpful: Boolean,

        @ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:JsonProperty("isWithdraw")
        var isWithdraw: Boolean,

        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String,

        @ApiModelProperty(notes = "상품 만족도", required = true)
        var satisfaction: Int,

        @ApiModelProperty(notes = "리뷰 작성일", required = true)
        var reviewDate: Date,

        @ApiModelProperty(notes = "유저가 가진 배지들", required = true)
        var badge: BadgeSns = BadgeSns(),

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var reviewContent: String,

        @ApiModelProperty(notes = "도움된 회수", required = true)
        var helpfulCount: Long,

        @ApiModelProperty(notes = "리뷰에 포함된 이미지 uri들", required = true)
        var reviewImages: List<SortedReviewImageSns>,

        @ApiModelProperty(notes = "위시 상품 여부", required = true)
        @get:ApiModelProperty(notes = "위시 상품 여부", required = true)
        @get:JsonProperty("isWishlist")
        var isWishlist: Boolean,

        @ApiModelProperty(notes = "베스트 리뷰 여부", required = false)
        @get:ApiModelProperty(notes = "베스트 리뷰 여부", required = false)
        @get:JsonProperty("isBest")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        var isBest: Boolean?,

        @ApiModelProperty(notes = "상품 섬네일 이미지 주소", required = true)
        var thumbnailUri: String,

        @ApiModelProperty(notes = "리뷰 공유 링크 정보", required = true)
        var linkShareReview: LinkTypeUrl,

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
)