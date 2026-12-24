package com.wemakeprice.review.common.constants

object ReviewInformation {
    const val REGISTER_GUIDE_MESSAGE = "작성시 유의사항"

    const val REGISTER_GUIDE_MESSAGE_V4 = "작성 유의사항"

    @kotlin.jvm.JvmField
    val REGISTER_GUIDE_MESSAGE_DETAIL = listOf("작성한 구매후기가 운영원칙에 위배될 경우 노출되지 않습니다.",
                                               "구매후기 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.",
                                               "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.",
                                               "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.",
                                               "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")

    @kotlin.jvm.JvmField
    val REGISTER_GUIDE_MESSAGE_DETAIL_SNS = listOf("작성한 리뷰가 운영원칙에 위배될 경우 노출되지 않습니다.",
                                                   "리뷰 내용에 대한 책임은 작성자에게 있으며, 등록된 상품 페이지에 노출될 수 있습니다.",
                                                   "본인이 작성하지 않았거나, 상품과 관련없는 이미지, 판매자가 등록한 상품 이미지, 광고, 비방, 무의미한 단어 반복의 경우 통보없이 비공개로 변경될 수 있습니다.",
                                                   "특정 성분에 관한 효능에 있어 오해의 소지가 있는 내용은 비공개로 변경될 수 있으며, 법적 처벌 대상이 될 수 있습니다.",
                                                   "주민번호, 카드번호, 전화번호 등은 제 3자에게 노출되면 악용될 수 있으므로 개인정보 노출 시 통보없이 비공개 될 수 있습니다.")

    @kotlin.jvm.JvmField
    val REGISTER_GUIDE_MESSAGE_DETAIL_V4 = listOf("게시물에 대한 모든 법적 책임은 작성자에게 있으며, 등록된 상품 등에 노출될 수 있습니다.",
                                                  "정보통신망법 위반 등 허위, 비방의 우려가 있는 경우 게시물은 삭제 또는 비노출 조치됩니다.",
                                                  "개인 정보 또는 타인의 지식 재산권을 침해, 우려가 있는 경우 게시물은 삭제 조치됩니다.",
                                                  "기타 사회통념 또는 위메프 이용 약관에 위반된 게시물은 삭제 또는 비노출 조치됩니다.",
                                                  "대가성 광고를 의무 표기 없이 하거나 반복하는 경우 삭제 또는 비노출 조치됩니다.")


    const val SATISFACTION_GUIDE_MESSAGE = "별점을 눌러 상품을 평가해주세요."

    val SATISFACTION_SCORE_GUIDE_MESSAGE_DETAIL = listOf("그저 그래요",
                                                         "조금 아쉬워요",
                                                         "보통이에요",
                                                         "아주 좋아요!",
                                                         "강추 최고에요!")

    const val CONTENT_TITLE_GUIDE_MESSAGE = "후기를 작성해 주세요."

    const val CONTENT_TITLE_GUIDE_MESSAGE_SNS = "리뷰를 작성해 주세요."

    const val CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE = "위메프 사용자 분들에게 도움이 되는 리뷰를 남겨주세요."

    const val CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE_SNS = "리뷰를 남겨주세요."

    const val CONTENT_DEFAULT_EXPOSE_REVIEW_GUIDE_MESSAGE_V4 = "님 자유롭게 작성해주세요!"

    const val CONTENT_DEFAULT_UNEXPOSE_REVIEW_GUIDE_MESSAGE =
            "본 상품은 타인의 주관적인 의견으로 상품의 기능 및 효과에 대하여 오인의 소지가 있어 후기 작성이 제한되어있는 상품입니다."

    const val CONTENT_DEFAULT_UNEXPOSE_REVIEW_GUIDE_MESSAGE_SNS =
            "본 상품은 리뷰 작성이 제한되어 있는 상품입니다."

    const val REMOVE_REPLY = "작성자가 삭제한 댓글입니다."

    const val BLIND_REPLY = "관리자에 의해 삭제된 댓글입니다."

    const val BLOCKED_USER_REPLY = "내가 차단한 유저입니다."

    const val REPORTED_REPLY = "내가 신고한 댓글입니다."

    val INFLUENCER_URI_GUIDE_MESSAGE = listOf("이 후기가 등록된 외부 페이지 (블로그나 인스타 등)가 있다면 URL을 입력해주세요.",
                                              "외부 링크는 비노출될 수도 있습니다.")
}