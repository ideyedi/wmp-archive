package com.wemakeprice.review.api.review.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.WmpMaskingUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.product.v4.ProductServiceV4
import com.wemakeprice.review.api.product.v4.dto.WriteReviewInfoV4
import com.wemakeprice.review.api.review.ReviewService
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.ReviewSnsService
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.review.v4.ReplyService.Companion.LIMIT_PAGE
import com.wemakeprice.review.api.review.v4.dto.ModifyReviewInfoV4
import com.wemakeprice.review.api.review.v4.dto.ReviewDetailV4
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.review.v4.dto.ReviewSaveResponse
import com.wemakeprice.review.api.survey.answer.SurveyAnswerService
import com.wemakeprice.review.api.topic.v4.TopicServiceV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.user.v4.UserServiceV4
import com.wemakeprice.review.api.util.ServiceTypeUtils
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.OgTagService
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.messageEvent.NewFeedEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.common.enums.PlusMinusSign
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.core.exception.v3.ReviewImagesRegisteredInOtherReviewsSnsException
import com.wemakeprice.review.core.exception.v4.EmptyFeedException
import com.wemakeprice.review.core.exception.v4.FeedNotFoundException
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewViewStatusHistory
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.entity.custom.BasicProdInfo
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveMapperKt
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.event.SaveReviewEvent
import com.wemakeprice.review.lib.ReviewCryptoUtil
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
class ReviewServiceV4(
        private val env: Environment,
        private val tbReviewRepository: TbReviewRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository,
        private val reviewSlaveMapperKt: ReviewSlaveMapperKt,
        private val surveyAnswerService: SurveyAnswerService,
        private val productService: ProductService,
        private val replyService: ReplyService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val productServiceV4: ProductServiceV4,
        private val productSnsService: ProductSnsService,
        private val userSnsService: UserSnsService,
        private val userServiceV4: UserServiceV4,
        private val validatorUtil: ValidatorUtil,
        private val scoreService: ScoreService,
        private val topicServiceV4: TopicServiceV4,
        private val ogTagService: OgTagService,
        private val reviewSnsService: ReviewSnsService,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val logger = LoggerFactory.getLogger(ReviewService::class.java)

    fun getReviewDetail(mId: Long, reviewSeq: BigInteger, isApp: Boolean, limit: Int? = LIMIT_PAGE) =
            reviewSlaveMapperKt.selectReviewDetail(reviewSeq.toLong(), mId)?.let {
                var basicProdInfo: BasicProdInfo? = null

                val isWmpReview = !BigInteger.ZERO.equals(it.productNo) && null != it.orderOptNo

                if (isWmpReview) {
                    basicProdInfo = tbViewBasicProdInfoRepository.searchByProdNo(it.productNo)!!

                    if (YnFlag.isY(basicProdInfo.adultLimitYn)) {
                        validatorUtil.validateMIdOrThrowException(mId)
                        validatorUtil.validateAdultOrThrowException(mId)
                    }
                }

                ReviewDetailV4(
                        isApp = isApp,
                        isExposeReview = basicProdInfo?.isExposeReview ?: true,
                        productOption = if (isWmpReview) {
                            tbViewOrderShippingInfoRepository.findByOrderOptNo(it.orderOptNo)
                                    ?.let { tbViewOrderShippingInfo ->
                                        ProductOption(tbViewOrderShippingInfo,
                                                      WmpImagePathUtils.getImagePath(
                                                              tbViewOrderShippingInfo.prodNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL))
                                    } ?: throw ReviewNotFoundOrderProductException()
                        } else null,
                        review = reviewDtoConverter.convertEntityToDtoV4(isApp,
                                                                         mId == it.mId,
                                                                         false,
                                                                         mId,
                                                                         listOf(it),
                                                                         true)[0],
                        replies = replyService.getReplyList(reviewSeq, mId, limit = limit),
                        reviewUser = userSnsService.getUserSimpleSns(it.mId),
                        profileImageUri = userServiceV4.getUserProfileImageUrl(mId)
                )
            } ?: throw ReviewNotFoundReviewException()

    fun getModifyInfo(mId: Long,
                      reviewSeq: BigInteger,
                      isApp: Boolean,
                      userAgentType: String?
    ): ModifyReviewInfoV4 {
        validatorUtil.validateMIdOrThrowException(mId)

        return reviewSlaveMapperKt.searchByReviewSeqV4(reviewSeq)?.let {
            if (it.mId != mId) {
                throw ReviewNotWrittenUserException()
            }

            if (isProductReview(it.productNo, it.orderOptNo)) {
                ModifyReviewInfoV4(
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
                        review = reviewDtoConverter.convertEntityToReviewModifyDtoV4(isApp,
                                                                                     mId,
                                                                                     it),
                        user = userSnsService.getUserSimpleSns(mId),
                        topicList = productServiceV4.getModifyTopicList(it.productNo, it.reviewSeq)
                )
            } else {
                if (it.mId != mId) {
                    throw ReviewNotWrittenUserException()
                }

                ModifyReviewInfoV4(
                        isApp = isApp,
                        isExposeReview = true,
                        productOption = ProductOption(
                                BigInteger.ZERO,
                                productName = "",
                                optionName = "",
                                thumbnailUri = ""
                        ),
                        review = reviewDtoConverter.convertEntityToReviewModifyDtoV4(isApp,
                                                                                     mId,
                                                                                     it),
                        user = userSnsService.getUserSimpleSns(mId),
                        topicList = productServiceV4.getModifyTopicList(BigInteger.ZERO, it.reviewSeq)
                                .filter { filterChipResponse -> filterChipResponse.chipType != FilterChipType.WMP_REVIEW }
                )
            }
        } ?: throw FeedNotFoundException()
    }

    fun getWritableProductOption(isApp: Boolean, mId: Long, orderOptionNo: BigInteger): WriteReviewInfoV4 {
        tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also { tbReview ->
            if (!isApp) {
                throw ReviewHaveWrittenReviewException()
            } else {
                // App) 엣지케이스로, 기 작성된 리뷰가 있을 경우 리뷰 수정에 필요한 데이터 리턴
                getModifyInfo(mId, tbReview.reviewSeq!!, isApp, null).let {
                    return WriteReviewInfoV4(isApp = isApp,
                                             isExposeReview = it.isExposeReview,
                                             productOption = it.productOption,
                                             user = it.user,
                                             review = it.review,
                                             topicCategoryList = it.topicList
                    )
                }
            }
        }.let {
            validatorUtil.validateMIdOrThrowException(mId)
            productSnsService.getWritableOrderShippingInfo(mId, orderOptionNo).let { tvosi ->
                tbViewBasicProdInfoRepository.searchByProdNoSns(tvosi.prodNo)!!.let { basicProdInfo ->
                    return WriteReviewInfoV4(isApp = isApp,
                                             isExposeReview = basicProdInfo.isExposeReview,
                                             productOption = ProductOption(
                                                     tvosi,
                                                     WmpImagePathUtils.getImagePath(
                                                             basicProdInfo.prodNo.toLong(),
                                                             env.activeProfiles[0],
                                                             ImageType.PRODUCT_MAIN_SMALL)),
                                             user = userSnsService.getUserSimpleSns(mId),
                                             topicCategoryList = productServiceV4.getProductTopicCategoryListByDcateCd(
                                                     basicProdInfo.dcateCd),
                                             writableReviewThumbnails = userSnsService.getUserSnsWritableReviewThumbnailUri(
                                                     mId)
                    )
                }
            }
        }
    }

    fun getWritableGeneralV4(isApp: Boolean, mId: Long): WriteReviewInfoV4 {
        validatorUtil.validateMIdOrThrowException(mId)
        return WriteReviewInfoV4(isApp = isApp,
                                 isExposeReview = true,
                                 productOption = ProductOption(productNo = BigInteger.ZERO,
                                                               productName = "",
                                                               optionName = "",
                                                               thumbnailUri = ""),
                                 user = userSnsService.getUserSimpleSns(mId),
                                 topicCategoryList = topicServiceV4.getTopics()
                                         .filter { it.chipType != FilterChipType.WMP_REVIEW }.map {
                                             ForWriteFilterChipResponse.fromFilterChipResponse(it,
                                                                                               true)
                                         },
                                 writableReviewThumbnails = userSnsService.getUserSnsWritableReviewThumbnailUri(
                                         mId)

        )
    }

    @Transactional
    fun postGeneral(mId: Long,
                    userAgentType: String?,
                    reviewRequest: ReviewRequestV4,
                    preTrimmedContent: String = ""
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbReviewAttachFiles = if (reviewRequest.imageAttachSeqList.isNotEmpty()) {
            tbReviewAttachFileRepository.findInAttachFileByMId(mId, reviewRequest.imageAttachSeqList)
        } else {
            listOf()
        }

        if (reviewRequest.content.trim().isEmpty() && tbReviewAttachFiles.isEmpty()) throw EmptyFeedException()

        val validRequest = validatorUtil.getValidGeneralRequestV4(mId,
                                                                  reviewRequest,
                                                                  tbReviewAttachFiles)
        val basicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(mId)
                              ?: throw ReviewNotFoundUserException()

        return saveGeneral(
                validRequest,
                mId,
                basicMemberInfo,
                userAgentType,
                productSnsService.getAttachCountByType(tbReviewAttachFiles, AttachType.IMG),
                productSnsService.getAttachCountByType(tbReviewAttachFiles, AttachType.VOD)
        ).let {
            topicServiceV4.saveTopicList(reviewRequest.topicList!!, it.reviewSeq!!)
            ogTagService.saveOgTag(reviewRequest.ogTagMetaInfo!!, it.reviewSeq!!)
            scoreService.saveCalculateScore(mId, it.reviewSeq!!, preTrimmedContent)
            applicationEventPublisher.publishEvent(NewFeedEvent(it.reviewSeq!!, it.prodNm, mId))
            applicationEventPublisher.publishEvent(EsUpsertEvent(it.reviewSeq!!))
            DefaultResponse(isSuccess = true)
        }
    }

    @Transactional
    fun saveGeneral(
            validRequest: ReviewRequest,
            mId: Long,
            basicMemberInfo: TbViewBasicMemberInfo,
            userAgentType: String?,
            attachCountIMG: Int,
            attachCountVOD: Int
    ): TbReview {
        return TbReview(
                reviewSeq = null,
                orderNo = BigInteger.ZERO,
                prodNo = BigInteger.ZERO,
                prodNm = "",
                optNo = BigInteger.ZERO,
                orderOptNo = null,
                optTitle = "",
                reviewContent = "",
                content = validRequest.content,
                reviewMId = mId,
                reviewUserId = WmpMaskingUtils.maskingUserIdOrEmail(
                        ReviewCryptoUtil.getDecryptUserId(basicMemberInfo)
                ),
                reviewUserName = WmpMaskingUtils.maskingUserName(basicMemberInfo.userName),
                companyId = "",
                companyName = "",
                blindYn = YnFlag.Const.N,
                exposureYn = YnFlag.Const.Y,
                reportCount = 0,
                likeCount = 0,
                helpfulCount = 0,
                unhelpfulCount = 0,
                experienceGroupYn = YnFlag.Const.N,
                score = 0F,
                totalSatisfaction = 0,
                orderSatisfaction = 0,
                shipSatisfaction = 0,
                userAgentCd = UserAgentUtils.getUserAgentCd(userAgentType),
                attachCount = attachCountIMG,
                delYn = YnFlag.Const.N,
                serviceCd = ServiceTypeUtils.getServiceCodeFromUserAgent(userAgentType),
                regDate = Date(),
                modifyDate = Date(),
                experienceGroupType = 0,
                reviewChannel = null,
                attachVodCount = attachCountVOD,
                replyCount = 0
        ).also {
            tbReviewRepository.save(it)
            applicationEventPublisher.publishEvent(SaveReviewEvent(it))
        }.also {
            validRequest.imageAttachSeqList.forEachIndexed { index, attachSeq ->
                tbReviewAttachFileRepository.save(
                        tbReviewAttachFileRepository.findByAttachSeq(attachSeq)?.apply {
                            reviewSeq = it.reviewSeq!!
                            sortNo = index.toLong() + 1
                        } ?: throw ReviewRegisterFailException()
                )
            }
        }
    }

    @Transactional
    fun putReview(
            mId: Long,
            reviewSeq: BigInteger,
            userAgentType: String?,
            reviewRequest: ReviewRequestV4,
            isApp: Boolean,
            preTrimmedContent: String = ""
    ): ReviewModifyResponse? {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw ReviewNotFoundReviewException()

        val isProductReview = isProductReview(tbReview.prodNo, tbReview.orderOptNo)
        val isExposeReview = if (isProductReview) {
            tbViewBasicProdInfoRepository.isExposeReview(tbReview.prodNo)
        } else {
            true
        }

        /*
        기존 로직상 평점만 노출 상품 리뷰의 경우는 content, images 를 수정하지 않기 때문에 하단 처리가 불필요 하지만
        로직 변동을 고려하여 안전하게 빈값 처리 코드 포함함.
         */
        if (isProductReview && !isExposeReview) {
            reviewRequest.content = ""
            reviewRequest.imageAttachSeqList = listOf()
        }

        if (isProductReview && isExposeReview) {
            setExposeReviewDataV4(mId, reviewSeq, tbReview, reviewRequest, isProductReview)
        } else if (!isProductReview) {
            setExposeReviewDataV4(mId, reviewSeq, tbReview, reviewRequest, isProductReview)
        }

        if (isProductReview) {
            validatorUtil.validateSatisfactionOrThrowException(reviewRequest.satisfaction)
        }

        reviewRequest.satisfaction!!.also {
            tbReview.orderSatisfaction = it
            tbReview.shipSatisfaction = it
            tbReview.totalSatisfaction = it * 2
        }

        if (isProductReview && tbReview.reviewChannel == null) {
            tbViewOrderShippingInfoRepository.findByOrderOptNoAndOrderMId(
                    tbReview.orderOptNo!!, mId
            )?.let { tbViewOrderShippingInfo ->
                tbReview.reviewChannel = ReviewChannel.fromSource(
                        OrderType.from(tbViewOrderShippingInfo.orderType)
                )?.name ?: tbViewOrderShippingInfo.orderType
            }
        }

        tbReview.modifyDate = Date()

        tbReviewRepository.save(tbReview)
        topicServiceV4.modifyTopicList(reviewRequest.topicList!!, tbReview.reviewSeq!!)
        ogTagService.saveOgTag(reviewRequest.ogTagMetaInfo!!, tbReview.reviewSeq!!)

        if (isProductReview) {
            productSnsService.setCalculatedProdInfo(tbReview.prodNo)
            productSnsService.setCalculatedReviewChannelProdInfo(tbReview.prodNo, tbReview.reviewChannel)

            applicationEventPublisher.publishEvent(ParentProdEvent(tbReview.prodNo))
        }

        // 스코어 업데이트
        scoreService.saveCalculateScore(mId, reviewSeq, preTrimmedContent)
        applicationEventPublisher.publishEvent(EsUpsertEvent(tbReview.reviewSeq!!))
        return if (!isApp) {
            userSnsService.getReviewModifyResponse(reviewSeq, mId, isApp)
        } else {
            ReviewModifyResponse(
                    isSuccess = true,
                    review = null
            )
        }
    }

    fun isProductReview(productNo: BigInteger, orderOptNo: BigInteger?) =
            (productNo != BigInteger.ZERO && orderOptNo != null)

    fun setExposeReviewDataV4(mId: Long,
                              reviewSeq: BigInteger,
                              tbReview: TbReview,
                              reviewRequest: ReviewRequestV4,
                              isProductReview: Boolean
    ) {
        val tbReviewAttachFiles = if (reviewRequest.imageAttachSeqList.isNotEmpty()) {
            tbReviewAttachFileRepository.findInAttachFileByMId(mId, reviewRequest.imageAttachSeqList)
        } else {
            listOf()
        }

        if (!isProductReview(tbReview.prodNo, tbReview.orderOptNo) && reviewRequest.content.trim()
                        .isEmpty() && tbReviewAttachFiles.isEmpty()) throw EmptyStackException()

        val validReviewRequest = if (isProductReview) {
            validatorUtil.getValidReviewRequestV4(mId, tbReview.prodNo, reviewRequest, tbReviewAttachFiles)
        } else {
            validatorUtil.getValidGeneralRequestV4(mId, reviewRequest, tbReviewAttachFiles)
        }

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

    @Transactional
    fun deleteReview(mId: Long, reviewSeq: BigInteger): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        // mId 가 작성하고 삭제되지 않은 구매후기 체크
        val tbReview = tbReviewRepository.findByReviewSeqAndReviewMIdAndDelYn(reviewSeq, mId, YnFlag.Const.N)
                       ?: throw FeedNotFoundException()

        tbReview.delYn = YnFlag.Const.Y
        tbReview.modifyDate = Date()
        tbReviewRepository.save(tbReview)

        // 상품 집계 테이블 업데이트. -> 이미 블라인드 상태인 경우 블라인드 처리 시에 업데이트가 되었으므로 상품 집계 업데이트를 하지 않음.
        if (YnFlag.isN(tbReview.blindYn) && isProductReview(tbReview.prodNo, tbReview.orderOptNo)) {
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

    @Transactional
    fun putReviewReportCancelWrap(mId: Long, reviewSeq: BigInteger, isApp: Boolean): ReviewSaveResponse {
        reviewSnsService.putReviewReportCancel(mId, reviewSeq, isApp)

        return userServiceV4.getReviewSaveResponse(reviewSeq, mId, isApp, false, false, true)
    }
}