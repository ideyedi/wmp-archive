package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.util.*

interface SummarizedExperienceGroupPhase {
    val phaseNo: Long
    val phaseStartDt: Date
    val phaseEndDt: Date
    val prodRegStartDt: Date
    val prodRegEndDt: Date
    val prodInspectionStartDt: Date
    val prodInspectionEndDt: Date
    val expGroupSelectStartDt: Date
    val expGroupSelectEndDt: Date
    val orderStartDt: Date
    val orderEndDt: Date
    val reviewWriteStartDt: Date
    val reviewWriteEndDt: Date
    val reviewInspectionStartDt: Date
    val reviewInspectionEndDt: Date
    val nonInspectionProdCount: Long
    val registeredProdCount: Long
    val nonInspectionReviewCount: Long
    val registeredReviewCount: Long
    val salesCount: Long
    val stockCount: Long
}