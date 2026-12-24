package com.wemakeprice.review.dao.wmp_review.entity.custom

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import com.wemakeprice.review.enums.AttachType
import io.swagger.annotations.ApiModelProperty
import java.math.BigInteger
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class PhotoReviewImageForProduct(
        @Id
        @Column(name = "attach_seq")
        @ApiModelProperty(notes = "첨부파일 키", required = true)
        var attachSeq: BigInteger = (-1).toBigInteger(),

        @Column(name = "review_seq")
        @ApiModelProperty(notes = "리뷰 키", required = true)
        var reviewSeq: BigInteger = (-1).toBigInteger(),

        @Column(name = "profile_image_uri")
        @ApiModelProperty(notes = "유저 이미지 uri", required = true)
        var profileImageUri: String = "",

        @Column(name = "user_name")
        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        var userName: String = "",

        @Column(name = "attach_url")
        @ApiModelProperty(notes = "이미지 uri", required = true)
        var uri: String = "",

        @Column(name = "attach_width")
        @ApiModelProperty(notes = "이미지 넓이", required = true)
        var width: Long = -1,

        @Column(name = "attach_height")
        @ApiModelProperty(notes = "이미지 높이", required = true)
        var height: Long = -1,

        @Column(name = "attach_type")
        @ApiModelProperty(notes = "구매후기 첨부파일 종류", required = true)
        var attachType: String = AttachType.IMG.name,

        @Column(name = "m_id")
        @ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:JsonSerialize(using = JsonEncryptLongSerializer::class)
        @get:JsonProperty("mId")
        var mId: Long = -1,

        @Column(name = "is_mine")
        @ApiModelProperty(notes = "본인 리뷰 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean = false,

        @Column(name = "is_withdraw")
        @ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:JsonProperty("isWithdraw")
        var isWithdraw: Boolean = false
)