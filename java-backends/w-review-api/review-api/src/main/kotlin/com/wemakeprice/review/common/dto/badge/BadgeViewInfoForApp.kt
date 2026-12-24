package com.wemakeprice.review.common.dto.badge

import com.wemakeprice.review.common.dto.DefaultImage

data class BadgeViewInfoForApp(
        val experienceGroupBadge: List<DefaultImage> = listOf(
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_1.png",
                        width = 576,
                        height = 340
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_2.png",
                        width = 576,
                        height = 330
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_3.png",
                        width = 576,
                        height = 400
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_4.png",
                        width = 576,
                        height = 320
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_5.png",
                        width = 576,
                        height = 355
                )
        ),
        val brandnewItemExperienceGroupBadge: List<DefaultImage> = listOf(
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_1.png",
                        width = 620,
                        height = 245
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_2.png",
                        width = 620,
                        height = 460
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_3.png",
                        width = 620,
                        height = 270
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_4.png",
                        width = 620,
                        height = 365
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_5.png",
                        width = 620,
                        height = 345
                ),
                DefaultImage(
                        uri = "http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide1_app_6.png",
                        width = 620,
                        height = 522
                )
        ),
        val realNameBadge: String = "<strong>TOP 리뷰어</strong> : " +
                                    "정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 " +
                                    "활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다." +
                                    "<br/><br/>" +
                                    "<strong>실명 리뷰어</strong> : " +
                                    "마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. " +
                                    "실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.",
        val userRankingBadge: String = "<strong>TOP 리뷰어</strong> : " +
                                       "정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 " +
                                       "활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다." +
                                       "<br/><br/>" +
                                       "<strong>실명 리뷰어</strong> : " +
                                       "마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. " +
                                       "실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다."
)