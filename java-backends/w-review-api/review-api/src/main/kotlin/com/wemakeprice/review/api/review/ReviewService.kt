package com.wemakeprice.review.api.review

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.WmpMaskingUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.review.dto.*
import com.wemakeprice.review.api.survey.SurveyService
import com.wemakeprice.review.api.survey.answer.SurveyAnswerService
import com.wemakeprice.review.api.survey.question.SurveyQuestionService
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.messageEvent.LikeEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.common.enums.PlusMinusSign
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewHelpful
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewReport
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewViewStatusHistory
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewChannelUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.score.ScoreService
import com.wemakeprice.review.lib.score.user.UserScoreComponent
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationEventPublisher
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.util.*
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class ReviewService(
        private val env: Environment,
        private val applicationContext: ApplicationContext,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewHelpfulRepository: TbReviewHelpfulRepository,
        private val tbReviewReportRepository: TbReviewReportRepository,
        private val tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val productService: ProductService,
        private val scoreService: ScoreService,
        private val userScoreComponent: UserScoreComponent,
        private val validatorUtil: ValidatorUtil,
        private val surveyService: SurveyService,
        private val surveyQuestionService: SurveyQuestionService,
        private val surveyAnswerService: SurveyAnswerService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val logger = LoggerFactory.getLogger(ReviewService::class.java)

    private lateinit var self: ReviewService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(ReviewService::class.java)
    }

    fun getReviewDetail(mId: Long, reviewSeq: BigInteger, isApp: Boolean, userAgentType: String) =
            tbReviewRepository.searchByReviewSeq(reviewSeq, mId, true)?.let {
                val basicProdInfo = tbViewBasicProdInfoRepository.searchByProdNo(it.productNo)!!

                ReviewDetail(
                        isApp = isApp,
                        isExposeReview = basicProdInfo.isExposeReview,
                        productOption = tbViewOrderShippingInfoRepository.findByOrderOptNo(it.orderOptNo)
                                                ?.let { tbViewOrderShippingInfo ->
                                                    ProductOption(tbViewOrderShippingInfo,
                                                                  WmpImagePathUtils.getImagePath(tbViewOrderShippingInfo.prodNo.toLong(),
                                                                                                 env.activeProfiles[0],
                                                                                                 ImageType.PRODUCT_MAIN_SMALL))
                                                } ?: throw ReviewNotFoundOrderProductException(),
                        review = reviewDtoConverter.convertEntityToMustExposeReviewDto(isApp,
                                                                                       mId,
                                                                                       it,
                                                                                       UserAgentUtils.getUserAgentCd(
                                                                                               userAgentType))
                )
            } ?: throw ReviewNotFoundReviewException()

    fun getReviewDetailV2(mId: Long, reviewSeq: BigInteger, isApp: Boolean, userAgentType: String) =
            getReviewDetail(mId, reviewSeq, isApp, userAgentType).apply {
                surveyAnswers = surveyService.getSurveyAnswer(
                        review.reviewSeq,
                        surveyService.getSurveyMappedCateCd(productOption.productNo)
                )
            }

    fun getReviewPhoto(mId: Long?, reviewSeq: BigInteger) =
            tbReviewRepository.findByReviewSeq(reviewSeq)?.let {
                if (YnFlag.isY(it.delYn) || YnFlag.isN(it.exposureYn)) {
                    throw ReviewNotFoundReviewException()
                }

                // 블라인드 된 리뷰인데 타인이 조회하려고 할 경우
                if (YnFlag.isY(it.blindYn) && (mId == null || mId != it.reviewMId)) {
                    throw ReviewNotFoundReviewException()
                }

                tbReviewAttachFileRepository.findByReviewSeqAndDelYnOrderBySortNo(reviewSeq, YnFlag.Const.N)
                        .filter { it.attachType == AttachType.IMG.name }
                        .map {
                            ReviewImageResponse.makeImageFromAttachfile(it)
                        }
            } ?: throw ReviewNotFoundReviewException()

    fun getReviewModify(mId: Long,
                        reviewSeq: BigInteger,
                        isApp: Boolean,
                        userAgentType: String?
    ): ModifyReviewInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return tbReviewRepository.searchByReviewSeq(reviewSeq, mId, false)?.let {
            if (it.mId != mId) {
                throw ReviewNotWrittenUserException()
            }

            val basicProdInfo = tbViewBasicProdInfoRepository.searchByProdNo(it.productNo)!!

            ModifyReviewInfo(
                    isApp = isApp,
                    isExposeReview = basicProdInfo.isExposeReview,
                    productOption = tbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId(
                            it.orderOptNo, mId
                    )?.let { tbViewOrderShippingInfo ->
                        ProductOption(tbViewOrderShippingInfo,
                                      WmpImagePathUtils.getImagePath(tbViewOrderShippingInfo.prodNo.toLong(),
                                                                     env.activeProfiles[0],
                                                                     ImageType.PRODUCT_MAIN_SMALL))
                    } ?: throw ReviewNotFoundOrderProductException(),
                    review = Review20ModifyReview(it,
                                                  tbReviewAttachFileRepository.findByReviewSeqAndDelYnOrderBySortNo(
                                                          it.reviewSeq,
                                                          YnFlag.Const.N
                                                  ).filter {
                                                      it.attachType == AttachType.IMG.name
                                                  }.map {
                                                      SortedReviewImage.makeFromTbReviewAttachFile(it)
                                                  }
                    ),
                    isExperienceGroupTarget = YnFlag.isY(it.experienceGroupYn)
            )
        } ?: throw ReviewNotFoundReviewException()
    }

    fun getReviewModifyV2(mId: Long,
                          reviewSeq: BigInteger,
                          isApp: Boolean,
                          userAgentType: String?
    ): ModifyReviewInfo {
        return getReviewModify(mId, reviewSeq, isApp, userAgentType).apply {
            survey = surveyQuestionService.getSurveyQuestion(productOption.productNo,
                                                             reviewSeq,
                                                             isApp,
                                                             isExposeReview)
        }
    }

    /**
     * @see DealProdInfoServiceImpl.setReviewProdInfo 로직을 그대로 옮김
     */
    @Transactional
    fun postReviewReport(mId: Long,
                         reviewSeq: BigInteger,
                         reportRequest: ReportRequest
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        // 존재하는 구매후기인지 확인
        val tbReview =
                tbReviewRepository.findByReviewSeq(reviewSeq) ?: throw ReviewNotFoundReviewException()
        val preBlindYn = tbReview.blindYn

        // 본인 리뷰가 아닌지 체크
        if (mId == tbReview.reviewMId) {
            throw ReviewUnableToReportHisReviewException()
        }

        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(
                mId, UserStatus.withdrawStatus()
        )?.let { tbViewBasicMemberInfo ->
            val tbReviewReport = tbReviewReportRepository.findByReviewSeqAndReportMId(reviewSeq, mId)

            if (null == tbReviewReport) {
                // insert
                TbReviewReport(
                        reportSeq = null,
                        reviewSeq = reviewSeq,
                        domainCd = ReviewCommonCode.ReviewReportDomainCd.code.toLong(),
                        reportTypeCd = reportRequest.reportType.value,
                        reportContent = validatorUtil.getReplacedEmoticonString(reportRequest.comment),
                        reportMId = tbViewBasicMemberInfo.mId,
                        reportUserId = WmpMaskingUtils.maskingUserIdOrEmail(ReviewCryptoUtil.getDecryptUserId(
                                tbViewBasicMemberInfo)),
                        reportUserName = WmpMaskingUtils.maskingUserName(tbViewBasicMemberInfo.userName),
                        delYn = YnFlag.Const.N,
                        regDate = Date(),
                        modifyDate = Date()
                )
            } else {
                // 이미 신고가 되있는지 확인
                if (YnFlag.Const.N == tbReviewReport.delYn) {
                    throw ReviewAlreadyExistsReportException()
                }
                // update
                tbReviewReport.apply {
                    domainCd = ReviewCommonCode.ReviewReportDomainCd.code.toLong()
                    reportTypeCd = reportRequest.reportType.value
                    reportContent = validatorUtil.getReplacedEmoticonString(reportRequest.comment)
                    reportUserId = WmpMaskingUtils.maskingUserIdOrEmail(ReviewCryptoUtil.getDecryptUserId(
                            tbViewBasicMemberInfo))
                    reportUserName = WmpMaskingUtils.maskingUserName(tbViewBasicMemberInfo.userName)
                    delYn = YnFlag.Const.N
                    modifyDate = Date()
                }
            }.let {
                tbReviewReportRepository.save(it)
            }

            // 해당 리뷰의 신고누적 카운트가 3 이상일 경우 블라인드 처리
            val isBlindReview = isBlindReviewCheck(tbReview.reportCount + 1)
            if (isBlindReview) {
                tbReview.blindYn = YnFlag.Const.Y
                tbReview.modifyDate = Date()
            }

            // 구매후기 테이블에 신고건수 count 업데이트
            tbReview.reportCount += 1
            tbReviewRepository.save(tbReview)

            if (isBlindReview) {
                // 스코어 업데이트
                scoreService.saveCalculateScore(mId, reviewSeq)

                // ES 수정
                applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
            }

            // 업데이트 하기전 신고 건수가 블라인드 대상이면서
            // 블라인드 상태가 n 일 경우에 상태 히스토리에 블라인드 정보 입력.
            // 이미 삭제된 후기는 상품 정보 업데이트를 하지 않음.
            if (isBlindReview && YnFlag.isN(preBlindYn) && YnFlag.isN(tbReview.delYn)) {

                // 블라인드 대상이 아니었다가 블라인드 대상으로 바뀔 때 상태 변경 테이블에도 입력 필요.
                tbReviewViewStatusHistoryRepository.save(TbReviewViewStatusHistory(
                        viewStatusHistorySeq = null,
                        reviewSeq = reviewSeq,
                        viewStatusCd = ReviewCommonCode.ReviewViewStatusBlind.code.toLong(),
                        actionCd = ReviewCommonCode.ReviewActionCdReportBlind.code.toLong(),
                        reasonContent = ReviewCommonCode.ReviewActionCdReportBlind.display,
                        empNo = "",
                        empNm = "",
                        empEmail = "",
                        viewStatusUpdateDate = Date(),
                        delYn = YnFlag.Const.N,
                        regDate = Date(),
                        modifyDate = Date()
                ))

                productService.setCalculatedProdInfo(tbReview.prodNo)
                productService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

                surveyAnswerService.setCalculatedSurveyProdInfo(tbReview.prodNo, reviewSeq, PlusMinusSign.MINUS)
                surveyAnswerService.setCalculatedSurveyChannelProdInfo(tbReview.prodNo,
                                                                       reviewSeq,
                                                                       PlusMinusSign.MINUS,
                                                                       tbReview.reviewChannel)

                applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))
            }

            return DefaultResponse(isSuccess = true)
        } ?: throw ReviewInActiveUserException()
    }

    fun isBlindReviewCheck(tobeReportCount: Int): Boolean {
        return tobeReportCount >= Constants.REPORT_LIMIT_FOR_BLIND
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun putReview(mId: Long,
                  reviewSeq: BigInteger,
                  userAgentType: String?,
                  reviewRequest: ReviewRequest,
                  preTrimmedContent: String = ""
    ): DefaultResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw ReviewNotFoundReviewException()

        if (tbViewBasicProdInfoRepository.isExposeReview(tbReview.prodNo)) {
            setExposeReviewData(mId, reviewSeq, tbReview, reviewRequest)
        }

        validatorUtil.validateSatisfactionOrThrowException(reviewRequest.satisfaction)

        reviewRequest.satisfaction!!.also {
            tbReview.orderSatisfaction = it
            tbReview.shipSatisfaction = it
            tbReview.totalSatisfaction = it * 2
        }

        if (tbReview.reviewChannel == null) {
            tbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId(
                    tbReview.orderOptNo, mId
            )?.let { tbViewOrderShippingInfo ->
                tbReview.reviewChannel = ReviewChannel.fromSource(
                        OrderType.from(tbViewOrderShippingInfo.orderType)
                )?.name ?: tbViewOrderShippingInfo.orderType
            }
        }

        tbReview.modifyDate = Date()

        tbReviewRepository.save(tbReview)
        productService.setCalculatedProdInfo(tbReview.prodNo)
        productService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

        // 스코어 업데이트
        scoreService.saveCalculateScore(mId, reviewSeq, preTrimmedContent)

        applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
        applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))

        return DefaultResponse(isSuccess = true)
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun putReviewSurvey(mId: Long,
                        reviewSeq: BigInteger,
                        userAgentType: String?,
                        reviewSurveyRequest: ReviewSurveyRequest,
                        preTrimmedContent: String = ""
    ): DefaultResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw ReviewNotFoundReviewException()

        if (tbViewBasicProdInfoRepository.isExposeReview(tbReview.prodNo)) {
            setExposeReviewData(mId, reviewSeq, tbReview, ReviewRequest(
                    satisfaction = reviewSurveyRequest.satisfaction,
                    content = reviewSurveyRequest.content,
                    imageAttachSeqList = reviewSurveyRequest.imageAttachSeqList
            ))
        } else {
            if (reviewSurveyRequest.surveyAnswers != null && reviewSurveyRequest.surveyAnswers.isNotEmpty())
                throw ReviewCanNotWritableProductException()
        }

        validatorUtil.validateSatisfactionOrThrowException(reviewSurveyRequest.satisfaction)

        reviewSurveyRequest.satisfaction!!.also {
            tbReview.orderSatisfaction = it
            tbReview.shipSatisfaction = it
            tbReview.totalSatisfaction = it * 2
        }

        val validSurveyAnswer = reviewSurveyRequest.surveyAnswers?.run {
            surveyAnswerService.getValidSurveyAnswer(reviewSurveyRequest.surveyAnswers, tbReview.prodNo)
        }

        if (tbReview.reviewChannel == null) {
            tbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId(
                    tbReview.orderOptNo, mId
            )?.let { tbViewOrderShippingInfo ->
                tbReview.reviewChannel =
                        ReviewChannelUtil.getReviewChannelByOrderType(tbViewOrderShippingInfo.orderType)
            }
        }

        tbReview.modifyDate = Date()

        tbReviewRepository.save(tbReview)
        productService.setCalculatedProdInfo(tbReview.prodNo)
        productService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

        // survey update
        if (validSurveyAnswer != null) {
            surveyAnswerService.saveSurveyAnswer(reviewSeq,
                                                 tbReview.prodNo,
                                                 validSurveyAnswer,
                                                 tbReview.reviewChannel!!)
        }

        // 스코어 업데이트
        scoreService.saveCalculateScore(mId, reviewSeq, preTrimmedContent)

        applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
        applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))

        return DefaultResponse(isSuccess = true)
    }

    fun setExposeReviewData(mId: Long,
                            reviewSeq: BigInteger,
                            tbReview: TbReview,
                            reviewRequest: ReviewRequest
    ) {
        val validReviewRequest = validatorUtil.getValidReviewRequest(mId, tbReview.prodNo, reviewRequest)

        try {
            when (validReviewRequest.imageAttachSeqList.count()) {
                0    -> {
                    // 기 등록된 이미지 모두 삭제 처리, Front 와 협의함
                    tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N)
                            .filter { it.attachType == AttachType.IMG.name }
                            .forEach { presentAttachFile ->
                                presentAttachFile.delYn = YnFlag.Const.Y
                                tbReviewAttachFileRepository.save(presentAttachFile)
                            }
                }

                else -> {
                    // 기 등록된 이미지 삭제처리
                    tbReviewAttachFileRepository.findByReviewSeqAndAttachSeqNotInAndDelYn(reviewSeq,
                                                                                          validReviewRequest.imageAttachSeqList,
                                                                                          YnFlag.Const.N)
                            .filter { it.attachType == AttachType.IMG.name }
                            .forEach { presentAttachFile ->
                                presentAttachFile.delYn = YnFlag.Const.Y
                                tbReviewAttachFileRepository.save(presentAttachFile)
                            }

                    var sortNo = 1L

                    // 새로 등록한 이미지 처리
                    validReviewRequest.imageAttachSeqList.forEach {
                        tbReviewAttachFileRepository.findByAttachSeq(it)?.also { tbReviewAttachFile ->
                            // 새로 등록할 이미지는 reviewSeq 가 0 이거나 기존 구매후기 여야 한다.
                            if (!(tbReviewAttachFile.reviewSeq in listOf(0.toBigInteger(), reviewSeq))) {
                                throw ReviewImagesRegisteredInOtherReviewsException()
                            }

                            if (YnFlag.isN(tbReviewAttachFile.delYn)) {
                                tbReviewAttachFile.reviewSeq = reviewSeq
                                tbReviewAttachFile.sortNo = sortNo++
                                tbReviewAttachFile.modifyDate = Date()
                                tbReviewAttachFileRepository.save(tbReviewAttachFile)
                            }
                        } ?: throw ReviewNotRegisteredImageException()
                    }
                }
            }

            tbReview.content = validReviewRequest.content
            tbReview.attachCount = validReviewRequest.imageAttachSeqList.size
        } catch (e: ReviewImagesRegisteredInOtherReviewsException) {
            throw ReviewImagesRegisteredInOtherReviewsException()
        } catch (e: Exception) {
            logger.error("validReviewRequest = ${ObjectMapper().writeValueAsString(validReviewRequest)}")
            logger.error(e.message, e)
            throw ReviewUpdateFailException()
        }
    }

    @Transactional
    fun putReviewHelpful(mId: Long, reviewSeq: BigInteger): ReviewHelpfulResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return getHelpfulButtonActive(YnFlag.Const.Y, mId, reviewSeq).let {
            if (it == null) {
                ReviewHelpfulResponse(
                        isSuccess = false,
                        helpfulCount = 0L,
                        isHelpful = false,
                        isUnhelpful = false
                )
            } else {
                applicationEventPublisher.publishEvent(LikeEvent(reviewSeq, mId))

                ReviewHelpfulResponse(
                        isSuccess = true,
                        helpfulCount = tbReviewRepository.findByReviewSeq(reviewSeq)?.helpfulCount
                                       ?: throw ReviewNotFoundReviewException(),
                        isHelpful = it,
                        isUnhelpful = false
                )
            }
        }
    }

    @Transactional
    fun putReviewUnHelpful(mId: Long, reviewSeq: BigInteger): ReviewHelpfulResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return getHelpfulButtonActive(YnFlag.Const.N, mId, reviewSeq).let {
            if (it == null) {
                ReviewHelpfulResponse(
                        isSuccess = false,
                        helpfulCount = 0L,
                        isHelpful = false,
                        isUnhelpful = false
                )
            } else {
                ReviewHelpfulResponse(
                        isSuccess = true,
                        helpfulCount = tbReviewRepository.findByReviewSeq(reviewSeq)?.helpfulCount
                                       ?: throw ReviewNotFoundReviewException(),
                        isHelpful = false,
                        isUnhelpful = it
                )
            }
        }
    }

    private fun getHelpfulButtonActive(helpfulYn: String, mId: Long, reviewSeq: BigInteger) =
            tbReviewRepository.findByReviewSeq(reviewSeq)?.let { tbReview ->
                if (tbReview.reviewMId != mId &&
                    !(tbReview.exposureYn == YnFlag.Const.Y &&
                      tbReview.blindYn == YnFlag.Const.N &&
                      tbReview.delYn == YnFlag.Const.N)) {
                    return null
                }

                var isButtonActive = true

                TbReviewHelpful(
                        mId = mId,
                        reviewSeq = reviewSeq,
                        helpfulYn = helpfulYn,
                        regDt = Date(),
                        chgDt = Date()
                ).apply {
                    tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)
                            ?.let { tbReviewHelpful ->
                                when (tbReviewHelpful.helpfulYn) {
                                    helpfulYn -> {
                                        this.helpfulYn = null
                                        isButtonActive = false
                                    }
                                }
                                this.regDt = tbReviewHelpful.regDt
                            }

                    tbReviewHelpfulRepository.save(this)
                }

                // 업데이트 스코어
                if (mId != tbReview.reviewMId) {
                    userScoreComponent.saveScore(mId)
                }
                scoreService.saveCalculateScore(tbReview.reviewMId, reviewSeq, isScoreCalc = false)

                isButtonActive
            }

    /**
     * @see DefaultMyPageServiceImpl.updateReviewDeleteProc
     */
    @Transactional
    fun deleteReview(mId: Long, reviewSeq: BigInteger): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw ReviewNotFoundReviewException()

        tbReview.delYn = YnFlag.Const.Y
        tbReview.modifyDate = Date()
        tbReviewRepository.save(tbReview)

        // 상품 집계 테이블 업데이트. -> 이미 블라인드 상태인 경우 블라인드 처리 시에 업데이트가 되었으므로 상품 집계 업데이트를 하지 않음.
        if (YnFlag.isN(tbReview.blindYn)) {
            productService.setCalculatedProdInfo(tbReview.prodNo)
            productService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

            surveyAnswerService.setCalculatedSurveyProdInfo(tbReview.prodNo, reviewSeq, PlusMinusSign.MINUS)
            surveyAnswerService.setCalculatedSurveyChannelProdInfo(tbReview.prodNo,
                                                                   reviewSeq,
                                                                   PlusMinusSign.MINUS,
                                                                   tbReview.reviewChannel)

            applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))
        }

        // 업데이트 스코어
        scoreService.saveCalculateScore(mId, reviewSeq)

        // 히스토리
        tbReviewViewStatusHistoryRepository.save(TbReviewViewStatusHistory(
                viewStatusHistorySeq = null,
                reviewSeq = reviewSeq,
                viewStatusCd = ReviewCommonCode.ReviewViewStatusDelete.code.toLong(),
                actionCd = ReviewCommonCode.ReviewActionCdUserDelete.code.toLong(),
                reasonContent = ReviewCommonCode.ReviewActionCdUserDelete.display,
                // 본인이 삭제한 경우 처리자 정보를 넣지 않기로 정리되었다고 원 소스에 명시됨
                empNo = "",
                empNm = "",
                empEmail = "",
                viewStatusUpdateDate = Date(),
                delYn = YnFlag.Const.Y,
                regDate = Date(),
                modifyDate = Date()
        ))
        applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
        return DefaultResponse(isSuccess = true)
    }

}
