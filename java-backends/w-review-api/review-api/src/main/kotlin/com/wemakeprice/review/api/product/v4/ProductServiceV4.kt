package com.wemakeprice.review.api.product.v4

import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.topic.v4.TopicServiceV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.ForWriteFilterChipResponse
import com.wemakeprice.review.common.OgTagService
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.esEvent.EsUpsertEvent
import com.wemakeprice.review.common.dto.messageEvent.NewFeedEvent
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewHaveWrittenReviewException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.core.exception.ReviewNotOrderedUserException
import com.wemakeprice.review.core.exception.v4.TopicInfoNotExistException
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.score.ScoreService
import org.springframework.cache.annotation.CacheConfig
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class ProductServiceV4(
        private val applicationContext: ApplicationContext,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbCategoryRepository: TbCategoryRepository,
        private val tbTopicReviewRepository: TbTopicReviewRepository,
        private val tbTopicRepository: TbTopicRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val validatorUtil: ValidatorUtil,
        private val scoreService: ScoreService,
        private val productSnsService: ProductSnsService,
        private val topicServiceV4: TopicServiceV4,
        private val ogTagService: OgTagService,
        private val applicationEventPublisher: ApplicationEventPublisher
) {
    private lateinit var self: ProductSnsService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(ProductSnsService::class.java)
    }

    fun getProductTopicCategoryListByDcateCd(dcateCd: Long): List<ForWriteFilterChipResponse> =
            tbCategoryRepository.findByDcateCd(dcateCd).map {
                ForWriteFilterChipResponse.fromCategoryGroup(it)
            }.plus(topicServiceV4.getTopics().map {
                ForWriteFilterChipResponse.fromFilterChipResponse(it, true)
            })

    fun getProductTopicCategoryListByProdNo(prodNo: BigInteger): List<ForWriteFilterChipResponse> =
            tbCategoryRepository.findByProdNo(prodNo).map {
                ForWriteFilterChipResponse.fromCategoryGroup(it)
            }.plus(topicServiceV4.getTopics().map {
                ForWriteFilterChipResponse.fromFilterChipResponse(it, true)
            })

    fun getModifyTopicList(prodNo: BigInteger, reviewSeq: BigInteger): List<ForWriteFilterChipResponse> =
            getProductTopicCategoryListByProdNo(prodNo).let {
                val topicInReview = tbTopicReviewRepository.findByReviewSeq(reviewSeq)

                val topicSeqInReview = topicInReview.map { it.topicSeq }

                it.filter { topicSeqInReview.contains(it.chipCd.toBigInteger()) }
                        .forEach { filterChip -> filterChip.useYn = true }

                val topicInReviewAndUseN = topicSeqInReview.subtract(it.map { it.chipCd.toBigInteger() }.toSet())

                it.plus(
                        topicInReview.filter { topicInReviewAndUseN.contains(it.topicSeq) }.map {
                            tbTopicRepository.findByTopicSeq(it.topicSeq)?.let { topic ->
                                ForWriteFilterChipResponse(
                                        chipEditable = false,
                                        chipNm = topic.topicName,
                                        chipCd = topic.topicSeq!!.toLong(),
                                        chipType = FilterChipType.TOPIC,
                                        useYn = true
                                )
                            } ?: throw TopicInfoNotExistException()
                        }
                )
            }

    @Transactional
    fun postReview(mId: Long,
                   userAgentType: String?,
                   orderOptionNo: BigInteger,
                   reviewRequest: ReviewRequestV4,
                   preTrimmedContent: String = ""
    ): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return self.getWritableOrderShippingInfo(mId, orderOptionNo).let { tbViewOrderShippingInfo ->
            if (tbViewOrderShippingInfo.orderMId != mId) {
                throw ReviewNotOrderedUserException()
            }

            tbReviewRepository.findByOrderOptNo(orderOptionNo)?.also {
                throw ReviewHaveWrittenReviewException()
            }

            if (!tbViewBasicProdInfoRepository.isExposeReview(tbViewOrderShippingInfo.prodNo)) {
                reviewRequest.content = ""
                reviewRequest.imageAttachSeqList = listOf()
            }

            val tbReviewAttachFiles = if (reviewRequest.imageAttachSeqList.isNotEmpty()) {
                tbReviewAttachFileRepository.findInAttachFileByMId(mId, reviewRequest.imageAttachSeqList)
            } else {
                listOf()
            }

            val validRequest = validatorUtil.getValidReviewRequestV4(mId,
                                                                     tbViewOrderShippingInfo.prodNo,
                                                                     reviewRequest,
                                                                     tbReviewAttachFiles)

            val basicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(mId)
                                  ?: throw ReviewNotFoundUserException()

            productSnsService.saveReview(tbViewOrderShippingInfo,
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
                applicationEventPublisher.publishEvent(ParentProdEvent(it.prodNo))
                DefaultResponse(isSuccess = true)
            }
        }
    }
}