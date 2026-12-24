package com.wemakeprice.review.api.topic.v4.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.api.review.v3.dto.SortedReviewImageSns
import com.wemakeprice.review.common.dto.OgTagInfo
import com.wemakeprice.review.common.dto.badge.BadgeSns
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import com.wemakeprice.review.core.json.JsonDecryptLongDeserializer
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import java.util.*

data class TopicFeedResponse(
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger,

        @ApiModelProperty(notes = "위메프 리뷰 여부", required = true)
        @get:ApiModelProperty(notes = "위메프 리뷰 여부", required = true)
        @get:JsonProperty("isWmpReview")
        var isWmpReview: Boolean,

        @ApiModelProperty(notes = "상품번호", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_DEFAULT)
        var productNo: BigInteger = BigInteger.ZERO,

        @ApiModelProperty(notes = "상품명", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var productName: String?,

        @ApiModelProperty(notes = "옵션명", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var optionName: String?,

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

        @ApiModelProperty(notes = "상품 만족도", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var satisfaction: Int?,

        @ApiModelProperty(notes = "리뷰 작성일", required = true)
        var reviewDate: Date,

        @ApiModelProperty(notes = "리뷰 작성일 Mod", required = true)
        var reviewDateMod: String,

        @ApiModelProperty(notes = "유저가 가진 배지들", required = true)
        var badge: BadgeSns = BadgeSns(),

        @ApiModelProperty(notes = "리뷰 내용", required = true)
        var reviewContent: String,

        @ApiModelProperty(notes = "도움된 회수", required = true)
        var helpfulCount: Long,

        @ApiModelProperty(notes = "답글 개수", required = true)
        var replyCount: Long,

        @ApiModelProperty(notes = "리뷰에 포함된 이미지 uri들", required = true)
        var reviewImages: List<SortedReviewImageSns>,

        @ApiModelProperty(notes = "리뷰에 포함된 토픽들", required = true)
        var reviewTopics: List<FilterChipResponse>,

        @ApiModelProperty(notes = "위시 상품 여부", required = false)
        @get:ApiModelProperty(notes = "위시 상품 여부", required = false)
        @get:JsonProperty("isWishlist")
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var isWishlist: Boolean?,

        @ApiModelProperty(notes = "상품 섬네일 이미지 주소", required = true)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var thumbnailUri: String?,

        @ApiModelProperty(notes = "리뷰 공유 링크 정보", required = true)
        var linkShareReview: LinkTypeUrl,

        @ApiModelProperty(notes = "OG TAG 메타 정보", required = false)
        @get:JsonInclude(JsonInclude.Include.NON_NULL)
        var ogTagMetaInfo: OgTagInfo? = null,

        @ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:ApiModelProperty(notes = "유저 신고 여부", required = true)
        @get:JsonProperty("isUserReported")
        var isUserReported: Boolean = false
)