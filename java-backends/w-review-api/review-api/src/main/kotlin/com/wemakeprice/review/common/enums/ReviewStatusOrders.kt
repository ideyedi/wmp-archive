package com.wemakeprice.review.common.enums

enum class ReviewStatusOrders(val code: String, val reason: String) {
    WRITABLE(Constants.WRITABLE, "작성 가능한 리뷰"),
    UNABLE_TO_WRITE(Constants.UNABLE_TO_WRITE, "작성 불가능한 리뷰"),
    DELETED_REVIEW(Constants.DELETED_REVIEW, "삭제된 리뷰"),
    WRITTEN(Constants.WRITTEN, "작성된 리뷰");

    object Constants {
        const val WRITABLE = "WRITABLE"
        const val UNABLE_TO_WRITE = "UNABLE_TO_WRITE"
        const val DELETED_REVIEW = "DELETED_REVIEW"
        const val WRITTEN = "WRITTEN"
    }
}