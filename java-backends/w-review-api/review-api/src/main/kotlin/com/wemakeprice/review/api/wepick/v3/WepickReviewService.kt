package com.wemakeprice.review.api.wepick.v3

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.catalog.v3.CatalogSnsService
import com.wemakeprice.review.api.deal.v3.DealSnsService
import com.wemakeprice.review.api.product.dto.ProductOption
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.review.v3.dto.ReviewDetailSns
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.wepick.v3.dto.WepickReview
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewNotFoundOrderProductException
import com.wemakeprice.review.core.exception.v3.ReviewDealProdMismatchException
import com.wemakeprice.review.dao.wmp_public.repository.DealProdRepository
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewOrderShippingInfoRepository
import com.wemakeprice.review.lib.ValidatorUtil
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class WepickReviewService(
        private val env: Environment,
        private val productSnsService: ProductSnsService,
        private val dealSnsService: DealSnsService,
        private val catalogSnsService: CatalogSnsService,
        private val userSnsService: UserSnsService,
        private val tbReviewRepository: TbReviewRepository,
        private val dealProdRepository: DealProdRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil
) {
    fun getProductReviewSns(mId: Long,
                            productNo: BigInteger,
                            reviewSeq: BigInteger,
                            isApp: Boolean,
                            isIncludeParentProd: Boolean = false
    ): WepickReview {
        val reviewList = getWepickReview(
                mId,
                reviewSeq,
                { reviewProdNo -> reviewProdNo != productNo },
                productSnsService.getCatalogId(productNo)?.let {
                    when (it) {
                        -1L  -> productSnsService.getCachedBestReviewsSns(productNo, isIncludeParentProd)
                        else -> catalogSnsService.getCachedBestReviewsSns(it, isIncludeParentProd)
                    }
                },
                isApp)

        return WepickReview(reviewList.size, reviewList)
    }

    fun getDealReviewSns(mId: Long,
                         dealNo: BigInteger,
                         reviewSeq: BigInteger,
                         isApp: Boolean,
                         isIncludeParentProd: Boolean = false
    ): WepickReview {
        val reviewList = getWepickReview(
                mId,
                reviewSeq,
                { reviewProdNo ->
                    dealProdRepository.findByDealNoAndProdNo(dealNo, reviewProdNo) == null
                },
                dealSnsService.getCachedBestReviewsSns(dealNo, isIncludeParentProd),
                isApp
        )

        return WepickReview(reviewList.size, reviewList)
    }

    private fun getWepickReview(mId: Long,
                                reviewSeq: BigInteger,
                                func: (BigInteger) -> Boolean,
                                reviewList: List<ReviewSns>,
                                isApp: Boolean
    ) = mutableListOf(tbReviewRepository.searchByReviewSeqSns(reviewSeq, mId, true)
                              ?.also {
                                  if (func(it.productNo)) throw ReviewDealProdMismatchException()
                              })
            .union(reviewList)
            .filterNotNull()
            .map {
                if (it.isAdult) {
                    validatorUtil.validateMIdOrThrowException(mId)
                    validatorUtil.validateAdultOrThrowException(mId)
                }

                ReviewDetailSns(
                        isApp = isApp,
                        isExposeReview = it.isExposeReview,
                        productOption = tbViewOrderShippingInfoRepository.findByOrderOptNo(it.orderOptNo)
                                                ?.let { tbViewOrderShippingInfo ->
                                                    ProductOption(tbViewOrderShippingInfo,
                                                                  WmpImagePathUtils.getImagePath(
                                                                          tbViewOrderShippingInfo.prodNo.toLong(),
                                                                          env.activeProfiles[0],
                                                                          ImageType.PRODUCT_MAIN_SMALL))
                                                } ?: throw ReviewNotFoundOrderProductException(),
                        review = reviewDtoConverter.convertEntityToReviewDtoSns(isApp,
                                                                                mId,
                                                                                listOf(it))[0],
                        user = userSnsService.getUserSimpleSns(it.mId)
                )
            }.filter { it.isExposeReview && !it.review.isBanned && !it.review.isReported }
}