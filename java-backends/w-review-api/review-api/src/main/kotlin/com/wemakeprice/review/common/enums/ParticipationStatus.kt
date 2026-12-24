package com.wemakeprice.review.common.enums

enum class ParticipationStatus(val status: String, val text: String) {
    EXPERIENCE_AVAILABLE("1", "체험신청"),
    OUT_OF_STOCK("2", "재고소진"),
    EXPERIENCE("3", "체험중"),
    UNABLE_TO_APPLY("4", "신청불가");

    companion object {
        fun from(status: String): ParticipationStatus {
            return values().find { it.status == status } ?: throw IllegalArgumentException(status)
        }
    }
}