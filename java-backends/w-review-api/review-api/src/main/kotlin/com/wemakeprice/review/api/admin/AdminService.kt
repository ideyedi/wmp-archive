package com.wemakeprice.review.api.admin

import com.wemakeprice.review.api.exception.SpecNotAllowException
import com.wemakeprice.review.api.mapper.AdminMasterMapper
import com.wemakeprice.review.api.mapper.AdminSlaveMapper
import com.wemakeprice.review.api.mapper.MyPageMapper
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.service.ReviewService
import com.wemakeprice.review.api.survey.answer.SurveyAnswerService
import com.wemakeprice.review.api.util.ReviewStringUtils
import com.wemakeprice.review.api.util.ValidationUtils
import com.wemakeprice.review.api.util.WmpUriUtils
import com.wemakeprice.review.common.ParentProdService
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.common.enums.PlusMinusSign
import com.wemakeprice.review.dao.es.query.ReviewEsQueryClient
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewBlindRequestRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.dto.model.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.RegexUtil
import com.wemakeprice.review.lib.score.ScoreService
import lombok.extern.slf4j.Slf4j
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.util.ObjectUtils
import java.math.BigInteger

@Slf4j
@Service
class AdminService(
        private val adminSlaveMapper: AdminSlaveMapper,
        private val adminMasterMapper: AdminMasterMapper,
        private val myPageMapper: MyPageMapper,
        private val reviewService: ReviewService,
        private val tbReviewBlindRequestRepository: TbReviewBlindRequestRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val scoreService: ScoreService,
        private val productService: ProductService,
        private val surveyAnswerService: SurveyAnswerService,
        private val reviewEsQueryClient: ReviewEsQueryClient,
        private val parentProdService: ParentProdService
) {
    fun getAdminReviewList(param: AdminSearchParam): ReviewAdminRegistedView {
        if (ValidationUtils.checkOverPeriodByMonth(param.startDate, param.endDate, 1)) {
            throw SpecNotAllowException("1개월 이내만 검색 가능합니다.")
        }

        return param.apply {
            searchDateType = param.searchDateType ?: 1
            searchValue = WmpUriUtils.decode(param.searchValue) ?: ""
            topicName = WmpUriUtils.decode(param.topicName) ?: ""
            userAgent = param.userAgent ?: 0
        }.let {
            adminSlaveMapper.getAdminReviewList(it)
        }.let { list ->
            ReviewAdminRegistedView().apply {
                setData(
                        ReviewAdminListPo().apply { this.list = list }
                )
            }
        }
    }

    fun getAdminReviewReportedList(param: AdminReportSearchParam?): ReviewAdminReportedView {
        return adminSlaveMapper.getAdminReviewReportedList(param).also { list ->
            list.forEach {
                it.reportUserId = "${ReviewStringUtils.getMaskingUserId(it.reportUserId)} (${it.reportMId})"
                it.reportTypeCdText = ReviewCommonCode.getCommonCode(it.reportTypeCd).display
            }
        }.let { list ->
            ReviewAdminReportedView().apply {
                data = ReviewAdminReportPo().apply { reportList = list }
            }
        }
    }

    /**
     *
     *
     * 구매후기 전시상태 변경 히스토리 목록
     *
     *
     * @param reviewSeq
     * @return
     */
    fun getAdminReviewHistoryList(reviewSeq: Long?): ReviewAdminRegistedHistoryView {
        return adminSlaveMapper.getAdminReviewHistoryList(reviewSeq).also { list ->
            list.forEach {
                it.actionCdText = ReviewCommonCode.getCommonCode(it.actionCd).description
                it.viewStatusCdText = ReviewCommonCode.getCommonCode(it.viewStatusCd).display
            }
        }.let { list ->
            ReviewAdminRegistedHistoryView().apply {
                setData(list)
            }
        }
    }

    // Admin 전시상태 변경 처리
    fun updateAdminStatus(reviewSeq: Long, param: AdminStatusChangeParam): Int {
        validateFlagParams(reviewSeq, param)

        // 기존 구매후기 정보 추출.
        val prevReview = myPageMapper.getReviewInfo(Review(reviewSeq))

        // 기존 상태가 노출중지일 경우 아무런 조치를 취할 수 없음.
        if (YnFlag.Const.N == prevReview.exposureYn) {
            throw SpecNotAllowException("노출중지인 구매후기는 변경 불가합니다.", "exposureYn is 'n' - reviewSeq:$reviewSeq")
        }

        // 상품 집계 업데이트가 필요한 경우 체크.
        val isProdInfoUpdate = if (YnFlag.Const.N == param.exposureYn) {
            // 노출중지를 시킬 경우에는 기존에 블라인드이면 이미 상품 집계에 빠져 있으므로 업데이트가 필요 없음.
            YnFlag.Const.N == prevReview.blindYn
        } else {
            // 블라인드 처리일 경우에는 기존에 블라인드이면 이미 상품 집계에 빠져 있으므로 업데이트가 필요 없음.
            param.blindYn != prevReview.blindYn
        }

        return Review().apply {
            this.reviewSeq = reviewSeq
            blindYn = param.blindYn
            exposureYn = param.exposureYn
        }.let { review ->
            adminMasterMapper.updateReviewBlind(review).also {
                //히스토리 테이블 insert
                saveReviewStatusHistory(review, param)

                // 상품 정보 집계 업데이트
                if (isProdInfoUpdate) {
                    val prodNo = prevReview.prodNo.toBigInteger()
                    productService.setCalculatedProdInfo(prodNo)
                    productService.setCalculatedReviewChannelProdInfo(prodNo, prevReview.reviewChannel)

                    if (YnFlag.Const.Y == param.blindYn
                        || YnFlag.Const.N == param.exposureYn) {
                        surveyAnswerService.setCalculatedSurveyProdInfo(prodNo,
                                                                        reviewSeq.toBigInteger(),
                                                                        PlusMinusSign.MINUS)
                        surveyAnswerService.setCalculatedSurveyChannelProdInfo(prodNo,
                                                                               reviewSeq.toBigInteger(),
                                                                               PlusMinusSign.MINUS,
                                                                               prevReview.reviewChannel)
                    } else if (YnFlag.Const.N == param.blindYn) {
                        surveyAnswerService.setCalculatedSurveyProdInfo(prodNo,
                                                                        reviewSeq.toBigInteger(),
                                                                        PlusMinusSign.PLUS)
                        surveyAnswerService.setCalculatedSurveyChannelProdInfo(prodNo,
                                                                               reviewSeq.toBigInteger(),
                                                                               PlusMinusSign.PLUS,
                                                                               prevReview.reviewChannel)
                    }
                }
            }
        }
    }

    /**
     * 구매후기 전시상태 변경시, 화면에서 입력된 상태 값의 검증.
     *
     * @param reviewSeq
     * @param param
     */
    private fun validateFlagParams(reviewSeq: Long, param: AdminStatusChangeParam) {
        if (!param.blindYn.isNullOrEmpty()
            && YnFlag.Const.Y != param.blindYn && YnFlag.Const.N != param.blindYn) {
            throw SpecNotAllowException("블라인드 여부 인자는 'y' 또는 'n'만 가능합니다.",
                                        "blind status value is 'y' or 'n'! empNo:"
                                        + param.empNo + ", reviewSeq:"
                                        + reviewSeq + ", blindYn parameter:" + param.blindYn)
        }

        if (!param.exposureYn.isNullOrEmpty() && YnFlag.Const.N != param.exposureYn) {
            throw SpecNotAllowException("노출중지 여부 인자는 'n'만 가능합니다.",
                                        "exposure status value is only 'n'! empNo:"
                                        + param.empNo + ", reviewSeq:"
                                        + reviewSeq + ", exposureYn parameter:" + param.exposureYn)
        }

        if (param.blindYn.isNullOrEmpty() && param.exposureYn.isNullOrEmpty()) {
            throw SpecNotAllowException("블라인드 혹은 노출중지를 선택해야 합니다.",
                                        "blindYn exposureYn all empty! empNo:"
                                        + param.empNo + ", reviewSeq:" + reviewSeq)
        }
    }

    /**
     * 구매후기 전시상태 변경에 대한 히스토리를 기록한다.
     *
     * @param review 구매후기 정보 객체
     * @param param  관리자에 의해 구매후기 전시상태 변경에 대한 클라이언트 파라미터
     */
    private fun saveReviewStatusHistory(review: Review, param: AdminStatusChangeParam) {
        ReviewStatusHistory().apply {
            this.review = review
            empNo = param.empNo
            empNm = param.empNm
            empEmail = param.empEmail
            delYn = YnFlag.Const.N
            reasonContent = param.reasonContent

            when (true) {
                YnFlag.Const.N == param.blindYn    -> {
                    viewStatusCd = ReviewCommonCode.ReviewViewStatusVisible.code
                    actionCd = ReviewCommonCode.ReviewActionCdAdminBlindCancel.code
                }

                YnFlag.Const.Y == param.blindYn    -> {
                    viewStatusCd = ReviewCommonCode.ReviewViewStatusBlind.code
                    actionCd = ReviewCommonCode.ReviewActionCdAdminBlind.code
                }

                YnFlag.Const.N == param.exposureYn -> {
                    viewStatusCd = ReviewCommonCode.ReviewViewStatusExposureHidden.code
                    actionCd = ReviewCommonCode.ReviewActionCdAdminExposureN.code
                }
            }
        }.run {
            myPageMapper.setReviewHistory(this)
        }
    }

    @Transactional
    fun blindApproval(param: BlindApprovalParam) {
        validateBlindApprovalParam(param)

        // 블라인드 요청이 있는지 확인
        val reviewBlindRequestDto = adminSlaveMapper.getBlindRequest(param.blindSeq)
        if (ObjectUtils.isEmpty(reviewBlindRequestDto)) {
            throw SpecNotAllowException("해당 블라인드 요청이 없습니다.",
                                        "not exist blind request! blindSeq(" + param.blindSeq + ")")
        }

        // 블라인드 요청이 이미 처리되었는지 확인
        if (YnFlag.Const.Y == reviewBlindRequestDto.approvalYn
            || YnFlag.Const.N == reviewBlindRequestDto.approvalYn) {
            throw SpecNotAllowException("이미 블라인드 요청에 대한 처리가 되어 있습니다.",
                                        "already approval processed! blindSeq(" + param.blindSeq + ")")
        }

        // 기존 구매후기 정보 추출.
        val prevReview = myPageMapper.getReviewInfo(Review(reviewBlindRequestDto.reviewSeq))

        // 블라인드 승인 여부에 따른 업데이트 처리.
        ReviewBlindRequestDto(param.blindSeq).apply {
            empNo = param.empNo
            empNm = param.empNm
            approvalYn = param.approvalYn
        }.also {
            adminMasterMapper.updateReviewBlindRequest(it)
        }

        // 블라인드 승인 여부에 따른 전시상태 변경 히스토리 저장.
        ReviewStatusHistory().apply {
            empNo = param.empNo
            empNm = param.empNm
            empEmail = param.empEmail
            review = Review(reviewBlindRequestDto.reviewSeq)
            reasonContent = if (param.reason.isNullOrEmpty()) "" else param.reason
        }.also {
            // 블라인드 승인 여부에 따른 블라인드 처리
            if (YnFlag.Const.Y == param.approvalYn) {
                Review(reviewBlindRequestDto.reviewSeq).apply {
                    blindYn = YnFlag.Const.Y
                }.also { review ->
                    adminMasterMapper.updateReviewBlind(review)
                }
            }
        }.apply {
            // 블라인드 승인 여부에 따른 블라인드 처리
            if (YnFlag.Const.Y == param.approvalYn) {
                actionCd = ReviewCommonCode.ReviewActionCdAdminRequestY.code
                viewStatusCd = ReviewCommonCode.ReviewViewStatusBlind.code
            } else if (YnFlag.Const.N == param.approvalYn) {
                actionCd = ReviewCommonCode.ReviewActionCdAdminRequestN.code
                viewStatusCd = ReviewCommonCode.ReviewViewStatusVisible.code
            }
        }.also { history ->
            val isApprovalRequestBlind = YnFlag.isY(param.approvalYn)
            val isAlreadyProdInfoUpdated: Boolean = YnFlag.Const.Y == prevReview.blindYn
            // 상품 정보 집계 업데이트
            if (!isAlreadyProdInfoUpdated && isApprovalRequestBlind) {
                val prodNo = prevReview.prodNo.toBigInteger()
                productService.setCalculatedProdInfo(prodNo)
                productService.setCalculatedReviewChannelProdInfo(prodNo, prevReview.reviewChannel)

                surveyAnswerService.setCalculatedSurveyProdInfo(prodNo,
                                                                reviewBlindRequestDto.reviewSeq.toBigInteger(),
                                                                PlusMinusSign.MINUS)
                surveyAnswerService.setCalculatedSurveyChannelProdInfo(prodNo,
                                                                       reviewBlindRequestDto.reviewSeq.toBigInteger(),
                                                                       PlusMinusSign.MINUS,
                                                                       prevReview.reviewChannel)
            }

            myPageMapper.setReviewHistory(history)
        }
    }

    private fun validateBlindApprovalParam(param: BlindApprovalParam) {
        if (param.approvalYn.isNullOrEmpty()) {
            throw SpecNotAllowException("필수 값이 누락되었습니다. (블라인드 요청 처리 값)")
        }

        if (param.approvalYn != YnFlag.Const.Y && param.approvalYn != YnFlag.Const.N) {
            throw SpecNotAllowException("승인 반려 값 확인 필요 (블라인드 요청 처리 값)")
        }

        if (param.blindSeq == null || param.blindSeq == 0L) {
            throw SpecNotAllowException("선택된 블라인드 요청이 없습니다.",
                                        "blindSeq is not valid! blindSeq(" + param.blindSeq + ")")
        }
    }

    fun modifyReviewDetail(reviewAdminModifyParam: ReviewAdminModifyParam): ResultMessagePo {
        // 필요 인자 체크.
        checkParam(reviewAdminModifyParam)

        var reviewSeq = reviewAdminModifyParam.reviewSeq

        // 설정 수정 시에 블라인드 요청에 대한 처리가 우선이며 그 후에 전시상태 업데이트를 실행한다.
        val message = when (true) {
            isBlindRequestModify(reviewAdminModifyParam) -> {
                reviewSeq = tbReviewBlindRequestRepository.findByBlindSeq(
                        reviewAdminModifyParam.blindSeq.toBigInteger()
                )!!.reviewSeq.toLong()

                val param = setBlindRequestParam(reviewAdminModifyParam)
                blindApproval(param)

                "블라인드 요청 승인/반려 처리가 정상적으로 완료되었습니다."
            }


            isViewStatusModify(reviewAdminModifyParam)   -> {
                val adminStatusChangeParam = setAdminStatusChangeParam(reviewAdminModifyParam)
                updateAdminStatus(reviewAdminModifyParam.reviewSeq, adminStatusChangeParam)

                "전시상태 변경 처리가 정상적으로 완료되었습니다."
            }

            else                                         -> throw SpecNotAllowException("처리할 내용이 없습니다.")
        }

        val tbReview = tbReviewRepository.findByReviewSeq(BigInteger.valueOf(reviewSeq))!!
        val mId = tbReview.reviewMId
        scoreService.saveCalculateScore(mId, reviewSeq.toBigInteger())
        reviewEsQueryClient.upsertReviewEs(tbReview.reviewSeq!!)

        parentProdService.setCalculatedParentProdInfoDirect(ParentProdEvent(tbReview.prodNo))

        return ResultMessagePo().apply {
            result = "success"
            this.message = message
        }
    }

    private fun checkParam(reviewAdminModifyParam: ReviewAdminModifyParam) {
        if (reviewAdminModifyParam.empNo.isNullOrEmpty()) {
            throw SpecNotAllowException("어드민 로그인 후 사용 가능합니다.#empNo")
        }

        if (reviewAdminModifyParam.empNm.isNullOrEmpty()) {
            throw SpecNotAllowException("어드민 로그인 후 사용 가능합니다.#empNm")
        }

        if (reviewAdminModifyParam.empEmail.isNullOrEmpty()) {
            throw SpecNotAllowException("어드민 로그인 후 사용 가능합니다.#empEmail")
        }
    }

    private fun setBlindRequestParam(reviewAdminModifyParam: ReviewAdminModifyParam): BlindApprovalParam {
        return BlindApprovalParam(reviewAdminModifyParam.blindSeq).apply {
            empNo = reviewAdminModifyParam.empNo
            empNm = reviewAdminModifyParam.empNm
            empEmail = reviewAdminModifyParam.empEmail
            approvalYn = reviewAdminModifyParam.blindRequestApprovalYn
            reason = reviewAdminModifyParam.blindRequestApprovalReason
        }
    }

    /**
     * 블라인드 승인/반려 처리인지 확인한여 true, false 반환.
     */
    private fun isBlindRequestModify(reviewAdminModifyParam: ReviewAdminModifyParam): Boolean {
        return reviewAdminModifyParam.blindSeq != null && reviewAdminModifyParam.blindSeq > 0
               && !reviewAdminModifyParam.blindRequestApprovalYn.isNullOrEmpty()
    }

    /**
     * 전시 상태 변경 요청인지 확인하여 true, false 반환.
     */
    private fun isViewStatusModify(reviewAdminModifyParam: ReviewAdminModifyParam): Boolean {
        return reviewAdminModifyParam.reviewSeq != null && reviewAdminModifyParam.reviewSeq > 0
               && !(reviewAdminModifyParam.viewStatusCd?.toString()).isNullOrEmpty()
    }

    fun getReviewInfo(reviewSnsInfoParam: ReviewSnsInfoParam): ReviewInfoDto {
        return reviewService.getReviewInfoDtoV4(reviewSnsInfoParam).apply {
            if (!reviewContent.isNullOrEmpty()) {
                reviewContent = RegexUtil.newLineToTag(reviewContent)
            }
            pointHistory = adminSlaveMapper.getLastPointHistory(reviewSnsInfoParam.reviewSeq)
        }
    }

    private fun setAdminStatusChangeParam(reviewAdminModifyParam: ReviewAdminModifyParam): AdminStatusChangeParam {
        return AdminStatusChangeParam().apply {
            empNo = reviewAdminModifyParam.empNo
            empNm = reviewAdminModifyParam.empNm
            empEmail = reviewAdminModifyParam.empEmail

            when (reviewAdminModifyParam.viewStatusCd) {
                1 -> {
                    blindYn = YnFlag.Const.N
                    reasonContent = reviewAdminModifyParam.viewStatusReason
                }

                2 -> {
                    blindYn = YnFlag.Const.Y
                    reasonContent = reviewAdminModifyParam.viewStatusReason
                }

                3 -> {
                    exposureYn = YnFlag.Const.N
                    reasonContent = reviewAdminModifyParam.viewStatusReason
                }
            }
        }

    }
}