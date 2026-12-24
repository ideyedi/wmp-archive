package com.wemakeprice.review.api.review.v3

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.config.constants.Constants
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.product.v3.dto.WriteReviewInfoSns
import com.wemakeprice.review.api.review.ReviewService
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.dto.ModifyReviewInfoSns
import com.wemakeprice.review.api.review.v3.dto.ReviewDetailSns
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.EmptyProduct
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.core.exception.v3.ReviewAlreadyReportCanceled
import com.wemakeprice.review.core.exception.v3.ReviewImagesRegisteredInOtherReviewsSnsException
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundReport
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewViewStatusHistory
import com.wemakeprice.review.dao.wmp_review.entity.custom.BasicProdInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.score.ScoreService
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.util.*

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class ReviewSnsService(
        private val env: Environment,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewReportRepository: TbReviewReportRepository,
        private val tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val productSnsService: ProductSnsService,
        private val scoreService: ScoreService,
        private val validatorUtil: ValidatorUtil,
        private val userSnsService: UserSnsService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val logger = LoggerFactory.getLogger(ReviewService::class.java)

    fun getReviewDetailSns(mId: Long, reviewSeq: BigInteger, isApp: Boolean, userAgentType: String) =
            tbReviewRepository.searchByReviewSeqSnsV4(reviewSeq, mId, true)?.let {
                var basicProdInfo: BasicProdInfo? = null

                val isWmpReview = !BigInteger.ZERO.equals(it.productNo) && null != it.orderOptNo

                if (isWmpReview) {
                    basicProdInfo = productSnsService.getBasicProdInfoSns(it.productNo)!!

                    if (YnFlag.isY(basicProdInfo.adultLimitYn)) {
                        validatorUtil.validateMIdOrThrowException(mId)
                        validatorUtil.validateAdultOrThrowException(mId)
                    }
                }

                ReviewDetailSns(
                        isApp = isApp,
                        isExposeReview = basicProdInfo?.isExposeReview ?: true,
                        productOption = if (isWmpReview) {
                            tbViewOrderShippingInfoRepository.findByOrderOptNo(it.orderOptNo)
                                    ?.let { tbViewOrderShippingInfo ->
                                        ProductOption(tbViewOrderShippingInfo,
                                                      WmpImagePathUtils.getImagePath(tbViewOrderShippingInfo.prodNo.toLong(),
                                                                                     env.activeProfiles[0],
                                                                                     ImageType.PRODUCT_MAIN_SMALL))
                                    } ?: throw ReviewNotFoundOrderProductException()
                        } else ProductOption.fromEmptyProduct(),
                        review = reviewDtoConverter.convertEntityToReviewDtoSns(isApp,
                                                                                mId,
                                                                                listOf(it))[0]
                                .apply {
                                    if (BigInteger.ZERO.equals(this.productNo)) {
                                        this.productName = EmptyProduct.PRODUCT_NAME
                                        this.optionName = EmptyProduct.OPTION_NAME
                                        this.thumbnailUri = EmptyProduct.THUMBNAIL_URI
                                    }
                                },
                        user = userSnsService.getUserSimpleSns(it.mId)
                )
            } ?: throw ReviewNotFoundReviewException()

    fun getReviewModifySns(mId: Long,
                           reviewSeq: BigInteger,
                           isApp: Boolean,
                           userAgentType: String?
    ): ModifyReviewInfoSns {
        validatorUtil.validateMIdOrThrowException(mId)

        return tbReviewRepository.searchByReviewSeqSns(reviewSeq, mId, false)?.let {
            if (it.mId != mId) {
                throw ReviewNotWrittenUserException()
            }

            ModifyReviewInfoSns(
                    isApp = isApp,
                    isExposeReview = productSnsService.getBasicProdInfoSns(it.productNo)!!.isExposeReview,
                    productOption = tbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId(
                            it.orderOptNo, mId
                    )?.let { tbViewOrderShippingInfo ->
                        ProductOption(tbViewOrderShippingInfo,
                                      WmpImagePathUtils.getImagePath(tbViewOrderShippingInfo.prodNo.toLong(),
                                                                     env.activeProfiles[0],
                                                                     ImageType.PRODUCT_MAIN_SMALL))
                    } ?: throw ReviewNotFoundOrderProductException(),
                    review = reviewDtoConverter.convertEntityToReviewModifyDtoSns(isApp,
                                                                                  mId,
                                                                                  it,
                                                                                  UserAgentUtils.getUserAgentCd(
                                                                                          userAgentType)),
                    user = userSnsService.getUserSimpleSns(mId)
            )
        } ?: throw ReviewNotFoundReviewException()
    }

    @Transactional
    fun putReviewReportCancel(mId: Long, reviewSeq: BigInteger, isApp: Boolean): ReviewModifyResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(mId, UserStatus.withdrawStatus())
        ?: throw ReviewInActiveUserException()

        // 리뷰 노출(삭제, 노출, 블라인드) 여부를 무시하고 조회
        val tbReview = tbReviewRepository.findByReviewSeq(reviewSeq) ?: throw ReviewNotFoundReviewException()
        val preBlindYn = tbReview.blindYn

        // 본인 리뷰가 아닌지 체크
        if (mId == tbReview.reviewMId) {
            throw ReviewUnableToReportHisReviewException()
        }

        val tbReviewReport =
                tbReviewReportRepository.findByReviewSeqAndReportMId(reviewSeq, mId) ?: throw ReviewNotFoundReport()

        tbReviewReport.let {
            if (YnFlag.Const.Y == it.delYn) {
                // 이미 신고 해제한 경우
                throw ReviewAlreadyReportCanceled()
            } else {
                tbReviewReport.apply {
                    delYn = YnFlag.Const.Y
                    modifyDate = Date()
                }.let { tbReviewReport ->
                    tbReviewReportRepository.save(tbReviewReport)
                }

                // 구매후기 테이블에 신고건수 count
                val tobeReportCount = tbReviewReportRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N).size

                val isBlindReview = isBlindReviewCheck(tobeReportCount)

                // 블라인드 -> Non 블라인드 상황 체크
                // Non 블라인드 처리는 3미만일떄 되고
                // 신고수가 3이상 이지만 Non 블라인드 상태일 경우는, 그대로 Non 블라인드 상태로 둔다
                val isBlindToNonBlind = YnFlag.isY(preBlindYn) && !isBlindReview

                tbReview.apply {
                    reportCount = tobeReportCount
                    if (isBlindToNonBlind) {
                        blindYn = YnFlag.Const.N
                        modifyDate = Date()
                    }
                }.also {
                    tbReviewRepository.save(it)
                }
                applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
                applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))

                if (isBlindToNonBlind && YnFlag.isN(tbReview.delYn)) {
                    // 블라인드 -> Non 블라인드 상태 변경 기록
                    tbReviewViewStatusHistoryRepository.save(TbReviewViewStatusHistory(
                            viewStatusHistorySeq = null,
                            reviewSeq = reviewSeq,
                            viewStatusCd = ReviewCommonCode.ReviewViewStatusVisible.code.toLong(),
                            actionCd = ReviewCommonCode.ReviewActionCdReportCancelExposure.code.toLong(),
                            reasonContent = ReviewCommonCode.ReviewActionCdReportCancelExposure.display,
                            empNo = "",
                            empNm = "",
                            empEmail = "",
                            viewStatusUpdateDate = Date(),
                            delYn = YnFlag.Const.N,
                            regDate = Date(),
                            modifyDate = Date()
                    ))

                    scoreService.saveCalculateScore(mId, reviewSeq)
                    productSnsService.setCalculatedProdInfo(tbReview.prodNo)
                }

                return userSnsService.getReviewModifyResponse(reviewSeq, mId, isApp)
            }
        }
    }

    fun isBlindReviewCheck(tobeReportCount: Int): Boolean {
        return tobeReportCount >= Constants.REPORT_LIMIT_FOR_BLIND
    }

    @Transactional
    fun putReviewSns(mId: Long,
                     reviewSeq: BigInteger,
                     userAgentType: String?,
                     reviewRequest: ReviewRequest,
                     isApp: Boolean,
                     preTrimmedContent: String = ""
    ): ReviewModifyResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw ReviewNotFoundReviewException()

        if (tbViewBasicProdInfoRepository.isExposeReview(tbReview.prodNo)) {
            setExposeReviewDataSns(mId, reviewSeq, tbReview, reviewRequest)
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
        productSnsService.setCalculatedProdInfo(tbReview.prodNo)
        productSnsService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

        // 스코어 업데이트
        scoreService.saveCalculateScore(mId, reviewSeq, preTrimmedContent)

        applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
        applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))

        return if (!isApp) {
            userSnsService.getReviewModifyResponse(reviewSeq, mId, isApp)
        } else {
            ReviewModifyResponse(
                    isSuccess = true,
                    review = null
            )
        }
    }

    fun setExposeReviewDataSns(mId: Long,
                               reviewSeq: BigInteger,
                               tbReview: TbReview,
                               reviewRequest: ReviewRequest
    ) {
        val tbReviewAttachFiles = if (reviewRequest.imageAttachSeqList.isNotEmpty()) {
            tbReviewAttachFileRepository.findInAttachFileByMId(mId, reviewRequest.imageAttachSeqList)
        } else {
            listOf()
        }

        val validReviewRequest =
                validatorUtil.getValidReviewRequestSns(mId, tbReview.prodNo, reviewRequest, tbReviewAttachFiles)

        try {
            when (validReviewRequest.imageAttachSeqList.count()) {
                0    -> {
                    // 기 등록된 이미지 모두 삭제 처리, Front 와 협의함
                    tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N)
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
                                throw ReviewImagesRegisteredInOtherReviewsSnsException()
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
            tbReview.attachCount = productSnsService.getAttachCountByType(tbReviewAttachFiles, AttachType.IMG)
            tbReview.attachVodCount = productSnsService.getAttachCountByType(tbReviewAttachFiles, AttachType.VOD)
        } catch (e: ReviewImagesRegisteredInOtherReviewsSnsException) {
            throw ReviewImagesRegisteredInOtherReviewsSnsException()
        } catch (e: Exception) {
            logger.error("validReviewRequest = ${ObjectMapper().writeValueAsString(validReviewRequest)}")
            logger.error(e.message, e)
            throw ReviewUpdateFailException()
        }
    }


    fun getWritableProductOptionSns(isApp: Boolean, mId: Long, orderOptionNo: BigInteger): WriteReviewInfoSns {
        tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
            if (!isApp) {
                throw ReviewHaveWrittenReviewException()
            } else {
                // App) 엣지케이스로, 기 작성된 리뷰가 있을 경우 리뷰 수정에 필요한 데이터 리턴
                getReviewModifySns(mId, it.reviewSeq!!, isApp, null).let {
                    return WriteReviewInfoSns(isApp = isApp,
                                              isExposeReview = it.isExposeReview,
                                              productOption = it.productOption,
                                              user = it.user,
                                              review = it.review)
                }
            }
        }.let {
            validatorUtil.validateMIdOrThrowException(mId)

            productSnsService.getWritableOrderShippingInfo(mId, orderOptionNo).let { tvosi ->
                tbViewBasicProdInfoRepository.searchByProdNoSns(tvosi.prodNo)!!.let { basicProdInfo ->
                    return WriteReviewInfoSns(isApp = isApp,
                                              isExposeReview = basicProdInfo.isExposeReview,
                                              productOption = ProductOption(
                                                      tvosi,
                                                      WmpImagePathUtils.getImagePath(
                                                              basicProdInfo.prodNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL)),
                                              user = userSnsService.getUserSimpleSns(mId))
                }
            }
        }
    }
}