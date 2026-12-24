package com.wemakeprice.review.lib

import com.wemakeprice.green.web.client.model.ResponseObject
import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v4.dto.ReplyRequest
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.service.StopwordService
import com.wemakeprice.review.api.user.v3.dto.UserApi
import com.wemakeprice.review.common.ApiCallService
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.core.exception.v3.*
import com.wemakeprice.review.core.exception.v4.ReplyNotValidReplyLengthException
import com.wemakeprice.review.core.exception.v4.TopicInfoNotExistException
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import org.apache.commons.validator.routines.UrlValidator
import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Component
import java.math.BigInteger
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.regex.Pattern

@Component
class ValidatorUtil(
        private val tbUserRepository: TbUserRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbCategoryRepository: TbCategoryRepository,
        private val tbTopicRepository: TbTopicRepository,
        private val stopwordService: StopwordService,
        private val resourceClient: ApiCallService,
        private val tbUserReportRepository: TbUserReportRepository
) {
    companion object {
        private const val REPLY_MAX_LENGTH = 900
    }

    private val emoticonPattern = Pattern.compile("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+")
    private val emoticonReplaceStr = "?"

    /**
     * 닉네임 중복, 유효성 검사 후 유효한 닉네임을 반환
     *
     * @param nickname
     * @param mId
     *
     * @exception ReviewHaveNotRequireParameterException 닉네임 미입력
     * @exception ReviewNotAvailableSpecialCharacterException 사용 불가능한 문자 포함
     * @exception ReviewNotValidRangeException 닉네임 글자수가 6자 이상
     */
    fun getValidNickname(nickname: String?, mId: Long) =
            nickname.let {
                // 닉네임 미입력
                if (it.isNullOrEmpty()) {
                    throw ReviewHaveNotRequireParameterException("닉네임을 입력하세요.")
                }

                it.trim()
            }.also {
                // 입력 가능 문자 체크
                if (it.hasSpecialCharacter()) {
                    throw ReviewNotAvailableSpecialCharacterException()
                }

                // 닉네임 최대 입력 글자수 체크
                if (it.length > 6) {
                    throw ReviewNotValidRangeException("")
                }

                // 금칙어 체크
                stopwordService.stopWordList.forEach { stopWordModel ->
                    if (it.contains(stopWordModel.keyword)) throw ReviewIncludeBannedWordException()
                }
            }.let {
                // 닉네임 중복 체크
                tbUserRepository.findExistNickname(it, mId)?.also {
                    throw ReviewExistUserNameException()
                }
                it
            }

    fun getValidNicknameV4(nickname: String?, mId: Long) =
            nickname.let {
                // 닉네임 미입력
                if (it.isNullOrEmpty()) {
                    throw ReviewHaveNotRequireParameterException("닉네임을 입력하세요.")
                }

                it.trim()
            }.also {
                // 입력 가능 문자 체크
                if (it.hasSpecialCharacterExceptBlank()) {
                    throw ReviewNotAvailableSpecialCharacterException()
                }

                // 닉네임 최대 입력 글자수 체크
                if (it.length > 12) {
                    throw ReviewNotValidRangeException("")
                }

                // 금칙어 체크
                stopwordService.stopWordList.forEach { stopWordModel ->
                    if (it.contains(stopWordModel.keyword)) throw ReviewIncludeBannedWordException()
                }
            }.let {
                // 닉네임 중복 체크
                tbUserRepository.findExistNickname(it, mId)?.also {
                    throw ReviewExistUserNameException()
                }
                it
            }

    /**
     * 헤더에 있는 m_id의 유효성 검사 후 유효한 m_id를 반환
     *
     * @param mId 헤더에서 받는 m_id (cf팀에서 넣어줌)
     *
     * @exception ReviewRequireLoginException 헤더에 m_id가 없음 (로그인 필요)
     * @exception ReviewInActiveUserException 탈퇴 유저
     * @exception ReviewNotValidRangeException m_id는 0보다 커야 함
     */
    fun validateMIdOrThrowException(mId: Long) {
        mId.also {
            if (it <= 0) {
                throw ReviewNotValidRangeException().apply {
                    addPostMessage(" (m_id)")
                }
            }
        }

        // 탈퇴 m_id 체크
        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ?: throw ReviewInActiveUserException()
    }

    /**
     * 리뷰 등록/수정 vo를 받아서 유효한지 검사 후 유효한 vo를 반환
     *
     * @param productNo 상품 번호
     * @param reviewRequest 등록/수정 vo
     *
     * @exception ReviewCanNotWritableProductException 노출제한 상품에 내용 또는 이미지가 들어가 있음
     * @exception ReviewNeedReviewSatisfactionException 상품만족도가 없음
     * @exception ReviewNotValidReviewSatisfactionException 상품만족도가 범위를 넘어감
     * @exception ReviewNotValidReviewLengthException 리뷰 내용 길이가 범위를 넘어감
     */
    fun getValidReviewRequest(mId: Long, productNo: BigInteger, reviewRequest: ReviewRequest) =
            Unit.let {
                val content = reviewRequest.content.trim().also {
                    if (tbViewBasicProdInfoRepository.isExposeReview(productNo)) {
                        // 구매후기 노출 상품이면 글자수 체크
                        if (it.length < 10 || it.length > 65000) {
                            throw ReviewNotValidReviewLengthException()
                        }
                    } else {
                        // 평점만 노출 상품이면 내용 등록 불가
                        hasContent(reviewRequest)
                    }
                }.let {
                    getReplacedEmoticonString(it)
                }.let {
                    stopwordService.replaceStopWord(it)
                }

                if (!isSelfAttachFileList(mId, reviewRequest.imageAttachSeqList)) {
                    throw ReviewImagesRegisteredInOtherReviewsException()
                }

                validateSatisfactionOrThrowException(reviewRequest.satisfaction)

                ReviewRequest(
                        satisfaction = reviewRequest.satisfaction,
                        content = content,
                        imageAttachSeqList = reviewRequest.imageAttachSeqList
                )
            }

    fun getValidReviewRequestSns(mId: Long,
                                 productNo: BigInteger,
                                 reviewRequest: ReviewRequest,
                                 tbReviewAttachFiles: List<TbReviewAttachFile>
    ) =
            Unit.let {
                val content = reviewRequest.content.trim().also {
                    if (tbViewBasicProdInfoRepository.isExposeReview(productNo)) {
                        // 구매후기 노출 상품이면 글자수 체크
                        if (it.length > 65000) {
                            throw ReviewNotValidReviewSnsLengthException()
                        }
                    } else {
                        // 평점만 노출 상품이면 내용 등록 불가
                        hasContentSns(reviewRequest)
                    }
                }.let {
                    getReplacedEmoticonString(it)
                }.let {
                    stopwordService.replaceStopWord(it)
                }

                if (!isSelfAttachFileListSns(reviewRequest.imageAttachSeqList, tbReviewAttachFiles)) {
                    throw ReviewImagesRegisteredInOtherReviewsSnsException()
                }

                validateSatisfactionOrThrowException(reviewRequest.satisfaction)

                ReviewRequest(
                        satisfaction = reviewRequest.satisfaction,
                        content = content,
                        imageAttachSeqList = reviewRequest.imageAttachSeqList
                )
            }

    fun getValidReviewRequestV4(mId: Long,
                                productNo: BigInteger,
                                reviewRequest: ReviewRequestV4,
                                tbReviewAttachFiles: List<TbReviewAttachFile>
    ): ReviewRequest {
        val content = reviewRequest.content.trim().also {
            // 구매후기 노출 상품이면 글자수 체크
            if (it.length > 65000) {
                throw ReviewNotValidReviewSnsLengthException()
            }
        }.let {
            stopwordService.replaceStopWord(it)
        }

        if (!isSelfAttachFileListSns(reviewRequest.imageAttachSeqList, tbReviewAttachFiles)) {
            throw ReviewImagesRegisteredInOtherReviewsSnsException()
        }

        validateSatisfactionOrThrowException(reviewRequest.satisfaction)

        return ReviewRequest(
                satisfaction = reviewRequest.satisfaction,
                content = content,
                imageAttachSeqList = reviewRequest.imageAttachSeqList
        )
    }

    fun getValidGeneralRequestV4(mId: Long,
                                 reviewRequest: ReviewRequestV4,
                                 tbReviewAttachFiles: List<TbReviewAttachFile>
    ): ReviewRequest {
        val content = reviewRequest.content.trim().also {
            if (it.length > 65000) {
                throw ReviewNotValidReviewSnsLengthException()
            }
        }.let {
            stopwordService.replaceStopWord(it)
        }

        if (!isSelfAttachFileListSns(reviewRequest.imageAttachSeqList, tbReviewAttachFiles)) {
            throw ReviewImagesRegisteredInOtherReviewsSnsException()
        }

        return ReviewRequest(
                satisfaction = null,
                content = content,
                imageAttachSeqList = reviewRequest.imageAttachSeqList
        )
    }

    fun validateSatisfactionOrThrowException(satisfaction: Int?) {
        satisfaction.also {
            if (it == null) {
                throw ReviewNeedReviewSatisfactionException()
            } else if (it < 1 || it > 5) {
                throw ReviewNotValidReviewSatisfactionException()
            }
        }!!
    }

    private fun hasContent(reviewRequest: ReviewRequest) =
            if (reviewRequest.content.isNotEmpty() || reviewRequest.imageAttachSeqList.isNotEmpty()) {
                throw ReviewCanNotWritableProductException()
            } else {
                true
            }

    private fun hasContentSns(reviewRequest: ReviewRequest) =
            if (reviewRequest.content.isNotEmpty() || reviewRequest.imageAttachSeqList.isNotEmpty()) {
                throw ReviewCanNotWritableProductSnsException()
            } else {
                true
            }

    private fun hasContentV4(reviewRequest: ReviewRequestV4) =
            if (reviewRequest.content.isNotEmpty() || reviewRequest.imageAttachSeqList.isNotEmpty()) {
                throw ReviewCanNotWritableProductSnsException()
            } else {
                true
            }

    private fun isSelfAttachFileList(mId: Long, imageAttachSeqList: List<BigInteger>) =
            if (imageAttachSeqList.isEmpty()) {
                true
            } else {
                tbReviewAttachFileRepository.countInAttachFileByMIdAndAttachType(mId,
                                                                                 imageAttachSeqList,
                                                                                 AttachType.IMG.name) == imageAttachSeqList.size
            }

    private fun isSelfAttachFileListSns(imageAttachSeqList: List<BigInteger>,
                                        tbReviewAttachFiles: List<TbReviewAttachFile>
    ) =
            if (imageAttachSeqList.isEmpty()) {
                true
            } else {
                tbReviewAttachFiles.size == imageAttachSeqList.size
            }

    fun getReplacedEmoticonString(str: String) =
            emoticonPattern.matcher(str).replaceAll(emoticonReplaceStr)
            ?: throw ReviewNotValidReviewContentException()

    fun getValidHeaderCompanyId(companyId: String?): String =
            if (companyId.isNullOrEmpty()) throw ReviewInvalidPartnerException()
            else companyId

    fun checkValidURL(url: String) {
        if (!UrlValidator().isValid(url)) {
            throw ReviewInvalidReviewException()
        }
    }

    fun validateProfileAccessibleOrThrowException(mId: Long) {
        if (YnFlag.isN(tbUserRepository.findByMId(mId)?.profileAccessibleYn ?: "")) {
            throw ReviewNotAccessibleProfileException()
        }
    }

    fun validateMaxPeriodOrThrowException(start: LocalDate?, end: LocalDate?, month: Long) {
        val startDate = start ?: LocalDate.now()
        val endDate = end ?: LocalDate.now()

        if (startDate.isAfter(endDate) || month < ChronoUnit.MONTHS.between(startDate, endDate)) {
            throw ReviewNotValidRangeException()
        }
    }

    fun validateMinimumDateOrThrowException(date: LocalDate?, limit: LocalDate) {
        if ((date ?: LocalDate.now()).isBefore(limit)) {
            throw ReviewNotValidRangeException()
        }
    }

    fun validateGcateCdOrThrowException(gCateCd: Long) {
        if (tbCategoryRepository.findByGcateCdAndUseYn(gCateCd, YnFlag.Const.Y).isEmpty()) {
            throw ReviewNotFoundCategoryException()
        }
    }

    fun validateAdultOrThrowException(mId: Long) {
        val loginDto = try {
            resourceClient.getForResponseObject(ResourceRouteName.USER,
                                                "/common/find/getUserDetailByMid?mid=$mId&masking=n",
                                                object :
                                                        ParameterizedTypeReference<ResponseObject<Map<String, UserApi>>>() {})
        } catch (e: Exception) {
            throw ReviewFailApiCallException()
        }

        if (loginDto != null && loginDto.data != null && loginDto.data["userDto"]?.isAdult != true) {
            throw ReviewUnauthorizedAdultException()
        }
    }

    fun validateBanMIdOrThrowException(selfMId: Long, targetMId: Long): Long {
        if (selfMId == targetMId) {
            throw ReviewCanNotBanMyselfException()
        }

        validateMIdOrThrowException(selfMId)
        validateMIdOrThrowException(targetMId)

        return selfMId
    }

    fun validateTopicSeqOrThrowException(topicSeq: BigInteger) {
        if (tbTopicRepository.findByTopicSeqAndUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqual(
                        topicSeq, YnFlag.Const.Y, LocalDateTime.now().toDate(), LocalDateTime.now().toDate())
                        .isEmpty()) {
            throw TopicInfoNotExistException()
        }

    }

    fun validateReply(replyRequest: ReplyRequest) {
        if (replyRequest.comment.length > REPLY_MAX_LENGTH) throw ReplyNotValidReplyLengthException()
    }

    fun validationUserReport(targetMId: Long, mId: Long) {
        val isUserReported = null != tbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn(targetMId,
                                                                                                  mId,
                                                                                                  YnFlag.Const.N)
        if (isUserReported) {
            throw ReviewInActiveUserException()
        }
    }

    fun validateAndTrimContent(content: String): String {
        if (content.trim().length > 65000) {
            throw ReviewNotValidReviewSnsLengthException()
        } else {
            return content.trimWhiteSpaceAndDuplicateWord()
        }
    }
}
