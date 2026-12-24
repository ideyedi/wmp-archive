package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.enums.HistoryAction
import java.util.*

fun TbViewOrderShippingInfo.optTitle(isIncludeTextOption: Boolean): String {
    return OptionUtil.makeOptTitle(sopt1Val, sopt2Val, topt1Title, topt1Val, topt2Title, topt2Val, isIncludeTextOption)
}

fun TbViewBasicProdInfo.isExposeReview() = reviewDisp == ReviewExposeFlag.Expose

fun TbExperienceGroupBlacklist.makeHistoryEntity() =
        TbExperienceGroupBlacklistHistory(
                historyNo = null,
                mId = this.mId,
                blacklistYn = this.blacklistYn,
                reasonCd = this.reasonCd,
                reviewSeq = this.reviewSeq,
                regEmpNo = this.chgEmpNo,
                regDt = this.chgDt
        )

fun TbExperienceGroupProd.makeHistory(): TbExperienceGroupProdInspectionHistory {
    return TbExperienceGroupProdInspectionHistory(
            historyNo = null,
            phaseNo = phaseNo,
            orgProdNo = orgProdNo,
            orgProdNm = orgProdNm,
            orgSalePrice = orgSalePrice,
            prodNo = prodNo,
            companyId = companyId,
            shipPolicyNo = shipPolicyNo,
            supplyFreeProductAgreementYn = supplyFreeProductAgreementYn,
            displayReviewAgreementYn = displayReviewAgreementYn,
            unableToModifyProductAgreementYn = unableToModifyProductAgreementYn,
            inspectionStatusCd = inspectionStatusCd,
            inspectionResultCd = inspectionResultCd,
            taxProcInfoRecvYn = taxProcInfoRecvYn,
            regEmpNo = this.chgEmpNo,
            regDt = Date()
    )
}

fun TbSurveyQuestionCategoryMapping.makeHistory(
        historyAction: HistoryAction,
        regEmpNo: String
): TbSurveyQuestionCategoryMappingHistory =
        TbSurveyQuestionCategoryMappingHistory(
                historyNo = null,
                actionCd = historyAction.code,
                mappingSeq = mappingSeq!!,
                cateCd = cateCd,
                questionSeq = questionSeq,
                priority = priority,
                regEmpNo = regEmpNo,
                regDt = Date()
        )