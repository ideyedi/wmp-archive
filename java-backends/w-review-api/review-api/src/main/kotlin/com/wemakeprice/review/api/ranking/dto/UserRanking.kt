package com.wemakeprice.review.api.ranking.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.wemakeprice.review.common.dto.badge.Badge
import com.wemakeprice.review.core.json.JsonEncryptLongSerializer
import io.swagger.annotations.ApiModelProperty

data class UserRanking(
        @ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:ApiModelProperty(notes = "암호화 된 m_id", required = true)
        @get:JsonSerialize(using = JsonEncryptLongSerializer::class)
        @get:JsonProperty("mId")
        var mId: Long,

        @ApiModelProperty(notes = "유저 랭킹", required = true)
        var userRanking: Long,

        @ApiModelProperty(notes = "프로필 이미지 uri", required = true)
        var profileImageUri: String,

        @ApiModelProperty(notes = "유저명(마스킹ID | 실명)", required = true)
        var userName: String,

        @ApiModelProperty(notes = "후기작성 개수", required = true)
        var reviewCount: Long,

        @ApiModelProperty(notes = "도움 준 개수", required = true)
        var helpfulCount: Long,

        @ApiModelProperty(notes = "랭킹 배지", required = true)
        var badge: Badge? = null,

        @ApiModelProperty(notes = "자신의 랭킹 여부", required = true)
        @get:JsonProperty("isMine")
        var isMine: Boolean = false,

        @ApiModelProperty(notes = "탈퇴 여부", required = true)
        @get:JsonProperty("isWithdraw")
        var isWithdraw: Boolean = false

) {
    fun applyBadge(isApp: Boolean) {
        rankingBadge(isApp)?.also {
            badge = Badge(userRanking = it)
        }
    }

    fun applyIsMine(mId: Long?) {
        isMine = this.mId == mId
    }

    fun rankingBadge(isApp: Boolean): String? {
        return when (userRanking) {
            in 1..3    -> userRanking
            in 4..10   -> userRanking
            in 11..50  -> 50
            in 51..100 -> 100
            else       -> null
        }?.let { rank ->
            if (isApp) {
                when (rank) {
                    in 1..3 -> "${rank}_big"
                    else -> "$rank"
                }.let {
                    "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top${it}.png" // TODO 상위 경로를 config로
                }
            } else {
                "top$rank"
            }
        }
    }
}