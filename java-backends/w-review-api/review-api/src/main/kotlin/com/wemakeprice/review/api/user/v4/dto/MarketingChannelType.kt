package com.wemakeprice.review.api.user.v4.dto

enum class MarketingChannelType(val code: String, val text: String, val baseUrl: String, val imgUrl: String) {
    EXTERNAL(Const.EXTERNAL, "웹사이트", "", "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_home_1.png"),
    YOUTUBE(Const.YOUTUBE, "유튜브", "https://www.youtube.com", "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_youtube_1.png"),
    FACEBOOK(Const.FACEBOOK, "페이스북", "https://www.facebook.com", "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_face_1.png"),
    INSTAGRAM(Const.INSTAGRAM, "인스타그램", "https://www.instagram.com", "https://internal.example.com/images/resources_v2/mobile/app/review/reviewer_insta_1.png");

    object Const {
        const val EXTERNAL = "EXTERNAL"
        const val YOUTUBE = "YOUTUBE"
        const val FACEBOOK = "FACEBOOK"
        const val INSTAGRAM = "INSTAGRAM"
    }
}