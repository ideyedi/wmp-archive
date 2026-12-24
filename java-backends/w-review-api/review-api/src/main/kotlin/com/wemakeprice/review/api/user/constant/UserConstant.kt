package com.wemakeprice.review.api.user.constant

object UserConstant {
    const val defaultWebReviewLimit = 12L
    const val defaultWebWritableLimit = 10L
    const val defaultWebWritableSnsLimit = 3L
    const val defaultWebProfileLimit = 20
    const val defaultWebCategoryReviewLimit = 10L
    const val defaultAppReviewLimit = 20
    const val defaultAppExperienceGroupLimit = 20

    const val minimumStartDate = "2018-04-01"

    object UserProfileInfo {
        // 앱 사용
        const val emptyReviewTitle = "작성한 구매후기가 없습니다."
        const val emptyReviewContent = "구매후기를 작성하고 리뷰어가 되어보세요!"
        const val emptyWritableReview = "작성 가능한 후기가 없습니다."
        const val moveHallOfFameMessage = "명예의 전당 바로가기"
        const val moveTicketReviewMessage = "공연티켓 후기 바로가기"
        const val writableReviewMessage = "작성 가능 후기"
        const val experienceGroupMessage = "체험단"
        const val writeReviewMessage = "작성한 후기"
        const val useNicknameMessage = "닉네임 사용"
        const val requireNicknameMessage = "한글/영문/숫자(특수문자 제외) 6자 이내"
        const val useRealNameMessage = "실명 사용"
        const val experienceGroupBenefitMessage = "활발한 후기활동을 통해 <strong>위메프 체험단의 혜택</strong>을 누려보세요"
        const val notInvitationUserExperienceGroupMessage = "체험단 초대 멤버가 아닙니다."

        // 공통 사용
        fun realNameWarningMessageForApp(userName: String) =
                "<font color='#333333'>" +
                "고객님의 후기에 ${userName}(으)로 노출됩니다.<br><br>" +
                "</font>" +
                "<font color='#999999'>" +
                "고객님께서 \"실명 사용\"을 설정(동의)하시는 경우, 고객님께서 과거에 작성한 후기와 앞으로 작성하는 모든 후기에 고객님의 실명이 노출됩니다.<br><br>" +
                "본 설정(동의)에 따른 고객님의 실명 정보는 다른 용도로 사용되지 않으며, 오직 후기에서만 사용됩니다. " +
                "또한, 실명 이외의 다른 개인 정보는 노출되지 않습니다.<br><br>" +
                "\"실명 사용\"을 하시는 경우 고객님이 작성한 후기에 \"실명리뷰어\" 뱃지가 노출이 되며, 고객님의 후기가 보다 신뢰도를 갖게 됩니다.<br><br>" +
                "고객님께서 \"실명 사용\" 철회를 원하시는 경우, 설정에서 \"닉네임 사용\"을 선택하시면 과거에 작성한 후기와 앞으로 작성하는 모든 후기에 더 이상 실명이 노출되지 않으며 닉네임이 노출됩니다." +
                "</font>"

        fun realNameWarningMessageForWeb(userName: String) =
                "<strong>고객님의 후기에 ${userName}(으)로 노출됩니다.</strong><br><br>" +
                "고객님께서 \"실명 사용\"을 설정(동의)하시는 경우, 고객님께서 과거에 작성한 후기와 앞으로 작성하는 모든 후기에 고객님의 실명이 노출됩니다.<br><br>" +
                "본 설정(동의)에 따른 고객님의 실명 정보는 다른 용도로 사용되지 않으며, 오직 후기에서만 사용됩니다. " +
                "또한, 실명 이외의 다른 개인 정보는 노출되지 않습니다.<br><br>" +
                "\"실명 사용\"을 하시는 경우 고객님이 작성한 후기에 \"실명리뷰어\" 뱃지가 노출이 되며, 고객님의 후기가 보다 신뢰도를 갖게 됩니다.<br><br>" +
                "고객님께서 \"실명 사용\" 철회를 원하시는 경우, 설정에서 \"닉네임 사용\"을 선택하시면 과거에 작성한 후기와 앞으로 작성하는 모든 후기에 더 이상 실명이 노출되지 않으며 닉네임이 노출됩니다.\n"
    }

    object UserProfileSnsInfo {
        const val emptyReviewTitle = "작성한 리뷰가 없습니다."
        const val emptyReviewContent = "리뷰 작성을 통해 나의 쇼핑 경험을 공유해주세요."
        const val emptyWritableReview = "작성 가능한 리뷰가 없습니다."
        const val moveHallOfFameMessage = "명예의 전당 바로가기"
        const val moveTicketReviewMessage = "공연티켓 리뷰 바로가기"
        const val writableReviewMessage = "리뷰 작성하기"
        const val writeReviewMessage = "내 피드"
        const val categoryReviewMessage = "모아보기"
        const val useNicknameMessage = "닉네임 사용"
        const val requireNicknameMessage = "한글/영문/숫자(특수문자 제외) 6자 이내"
    }

    object UserProfileInfo40 {
        const val feedMessage = "게시물"
        const val followingMessage = "팔로잉"
        const val followerMessage = "팔로워"
        const val followMessage = "팔로우"
        const val feedTabMessage = "게시물"
        const val storeTabMessage = "스토어"
        const val writeFeedMessage = "작성하기"
        const val doFollowMessage = "팔로우 하기"
        const val photoReviewOnlyMessage = "사진/동영상만 보기"
        const val emptyFeedMessage = "작성된 게시물이 없습니다."
        const val requireNicknameMessage = "한글/영문/숫자(특수문자 제외) 12자 이내"
        const val emptyReviewContent = "게시물 작성을 통해 나의 쇼핑 경험을 공유해주세요."
        const val nicknameMessage = "닉네임"
        const val introductionMessage = "자기소개"
        const val websiteAndSocialMessage = "웹사이트 및 소셜 링크"
        const val addLinkMessage = "링크 추가하기"
        const val addStoreMessage = "스토어 추가하기"
        const val introduceMessage = "님 자기소개를 작성해주세요."
        const val nicknamePossibleMessage = "사용 가능한 닉네임입니다."
        const val introductionLimitMessage = "100자 이내"
        const val noFollowerMessage = "팔로워가 없습니다."
        const val noFollowingMessage = "팔로잉하는 유저가 없습니다."
        const val explanationFollowMessage = "다양한 유저들과 쇼핑 경험을 주고받으세요."
    }

    object User {
        const val myRankingMessage = "내 랭킹"
        const val rankingMessage = "랭킹"
        const val helpfulMessage = "도움 수"
        const val setProfileMessage = "프로필 설정"
    }

    object UserSns {
        const val myRankingMessage = "내 랭킹"
        const val rankingMessage = "랭킹"
        const val reviewMessage = "리뷰"
        const val helpfulMessage = "좋아요"
        const val setProfileMessage = "프로필 설정"
    }
}