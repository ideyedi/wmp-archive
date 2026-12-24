package com.wemakeprice.review.common.dto.badge

data class BadgeViewInfoForAppSns(
        val userRankingBadge: String = "<strong>TOP 리뷰어</strong> : " +
                                       "정보성과 신뢰도가 높은 리뷰들을 작성한 고객들을 대상으로 " +
                                       "활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다."
)