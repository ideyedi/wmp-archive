package com.wemakeprice.review.api.partner

import com.wemakeprice.review.api.exception.SpecNotAllowException
import com.wemakeprice.review.api.mapper.BizMasterMapper
import com.wemakeprice.review.api.mapper.BizSlaveMapper
import com.wemakeprice.review.api.mapper.ReviewSlaveMapper
import com.wemakeprice.review.api.service.ReviewService
import com.wemakeprice.review.api.service.UserApiService
import com.wemakeprice.review.api.util.PointUtils
import com.wemakeprice.review.api.util.ReviewStringUtils
import com.wemakeprice.review.dto.model.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.RegexUtil
import com.wemakeprice.review.lib.StringUtil
import org.apache.commons.lang3.exception.ExceptionUtils
import org.apache.commons.lang3.time.DateUtils
import org.springframework.stereotype.Service
import org.springframework.util.ObjectUtils
import org.springframework.util.StringUtils
import java.text.ParseException
import java.util.*

@Service
class PartnerService(
        private var reviewSlaveMapper: ReviewSlaveMapper,
        private var bizMasterMapper: BizMasterMapper,
        private var bizSlaveMapper: BizSlaveMapper,
        private var userApiService: UserApiService,
        private var reviewService: ReviewService
) {
    /**
     * 파트너 구매후기 목록 조회
     *
     * @param param
     * @return
     */
    fun getBizReviewList(param: BizSearchParam): ReviewBizReviewListView {
        checkValidation(param)
        // 사용자 ID 검색일 경우 MID 추출하여 검색 값을 변경하여 검색한다.
        if ("5" == param.searchKey.toString() && !StringUtils.isEmpty(param.searchValue)) {
            param.searchValue = userApiService.getUserMidFromUserId(param.searchValue).toString()
        }
        // 파트너 구매후기 목록 조회
        return bizSlaveMapper.getBizReviewList(param).apply {
            forEach { review ->
                review.blindStatusName = convertBlindStatusCode(review.blindStatusCode)
                review.reviewUserId = ReviewStringUtils.getMaskingUserId(review.reviewUserId)
                review.totalSatisfactionPoint = PointUtils.calcTotalPoint(review.totalSatisfaction, 1)
                review.reviewUserId = StringUtil.checkOverNickName(review.reviewUserId)
                review.reviewUserName = StringUtil.checkOverNickName(review.reviewUserName)
            }
        }.let {
            ReviewBizReviewDataPo().apply {
                list = it
            }
        }.let {
            ReviewBizReviewListView().apply {
                setData(it)
            }
        }
    }

    /**
     * 조회날짜 유효성 검사
     *
     * @param param
     */
    private fun checkValidation(param: BizSearchParam) {
        try {
            val startDate =
                    DateUtils.parseDateStrictly(param.startDate,
                                                Locale.KOREA,
                                                "yyyyMMdd")
            val endDate = DateUtils.parseDateStrictly(param.endDate,
                                                      Locale.KOREA,
                                                      "yyyyMMdd")
            val dayDiff = getDayDiff(startDate, endDate)
            if (dayDiff > 31) {
                throw SpecNotAllowException("조회기간은 최대 1개월 범위까지만 가능합니다.")
            }
        } catch (e: ParseException) {
            throw SpecNotAllowException("검색 조건 체크 중 오류 발생",
                                        ExceptionUtils.getStackTrace(e))
        }
    }

    /**
     * 블라인드 상태 코드명 반환
     *
     * @param code
     * @return
     */
    private fun convertBlindStatusCode(code: Int): String {
        return when (code) {
            1    -> "미신청"
            2    -> "신청"
            3    -> "반려"
            4    -> "승인"
            else -> "미신청"
        }
    }

    fun requestBlind(param: BlindRequestParam) {
        if (param.reviewSeq == null || param.reviewSeq == 0L) {
            throw SpecNotAllowException("선택된 구매후기가 없습니다.")
        }
        // 블라인드 요청이 불가능한 경우.
        val reviewInfoDto = reviewSlaveMapper.selectOneReview(param.reviewSeq)
        if (reviewInfoDto.companyId != param.companyId) {
            throw SpecNotAllowException("블라인드 요청 권한이 없습니다.",
                                        "reviewSeq (" + param.reviewSeq + ") companyId is " + param.companyId)
        }
        if (YnFlag.Const.Y == reviewInfoDto.delYn) {
            throw SpecNotAllowException("이미 삭제된 구매후기입니다.", "reviewSeq (" + param.reviewSeq + ") delYn is y!")
        }
        if (YnFlag.Const.N == reviewInfoDto.exposureYn) {
            throw SpecNotAllowException("이미 삭제된 구매후기입니다.", "reviewSeq (" + param.reviewSeq + ") exposureYn is n!")
        }
        if (YnFlag.Const.Y == reviewInfoDto.blindYn) {
            throw SpecNotAllowException("이미 블라인드 처리된 구매후기입니다.", "reviewSeq (" + param.reviewSeq + ") delYn is y!")
        }
        // 이미 요청해서 처리안된 건이 있는지 확인.
        val preRequestHistory = bizSlaveMapper.getLastBlindRequest(param.reviewSeq)
        if (preRequestHistory != null && "" == preRequestHistory.approvalYn) {
            throw SpecNotAllowException("이미 블라인드 요청된 구매후기입니다.",
                                        "reviewSeq (" + param.reviewSeq + ") is requested! blindSeq:" + preRequestHistory.blindSeq)
        }

        ReviewBlindRequestDto().apply {
            blindReason = param.blindReason
            requestCompanyId = param.companyId
            requestCompanyNm = param.companyName
            reviewSeq = param.reviewSeq
        }.let {
            bizMasterMapper.insertBlindRequest(it)
        }
    }

    /**
     * 블라인드 최신 요청 정보 조회
     *
     * @param param
     * @return
     */
    fun getLastRequestBlind(param: BlindRequestParam): ReviewBlindRequestDto { // 블라인드 최신 요청 정보 조회
        return run {
            bizSlaveMapper.getLastBlindRequest(param.reviewSeq) ?: ReviewBlindRequestDto().apply {
                if (ObjectUtils.isEmpty(blindStatusCode)) {
                    reviewSeq = param.reviewSeq
                    blindStatusCode = 1
                }
            }
        }.apply {
            blindStatusName = convertBlindStatusCode(blindStatusCode)
        }
    }

    /**
     * 구매후기 정보 조회
     *
     * @param reviewSnsInfoParam
     * @return
     */
    fun getReviewInfo(reviewSnsInfoParam: ReviewSnsInfoParam?): ReviewInfoDto { // 구매후기 기본정보 조회
        return reviewService.getReviewInfoDto(reviewSnsInfoParam).apply {
            if (!StringUtils.isEmpty(reviewContent)) {
                reviewContent = RegexUtil.newLineToTag(reviewContent)
            }
        }
    }

    /**
     * 시작과 종료 날짜를 입력하면 두 날짜의 차이를 일수로 반환.
     */
    private fun getDayDiff(start: Date, end: Date): Int {
        val gap = end.time - start.time
        return Math.round(gap / 86400 / 1000.toFloat())
    }
}