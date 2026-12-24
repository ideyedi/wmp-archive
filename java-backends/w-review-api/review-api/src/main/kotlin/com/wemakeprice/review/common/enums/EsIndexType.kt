package com.wemakeprice.review.common.enums


enum class EsIndexType(val index: String) {
    REVIEW_INDEX_NORI(Const.REVIEW_INDEX_NORI);

    object Const {
        const val REVIEW_INDEX_NORI = "review_index_nori"
    }
}