package com.wemakeprice.review.api.brandStore.v3

import com.wemakeprice.review.api.brandStore.AbstractBrandStoreService
import com.wemakeprice.review.api.brandStore.BrandStoreCacheService
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultLimit
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPage
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPageCount
import com.wemakeprice.review.api.brandStore.v3.dto.BrandStoreReviewResponse
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.lib.PaginationUtil
import org.springframework.stereotype.Service
import java.math.BigInteger

@Service
class BrandStoreSnsService(
        private val brandStoreCacheService: BrandStoreCacheService,
        private val reviewDtoConverter: ReviewDtoConverter
) : AbstractBrandStoreService() {
    fun getBestReviews(mId: Long,
                       userAgentType: String,
                       brandStoreSeq: BigInteger,
                       page: Long = defaultPage,
                       limit: Long = defaultLimit
    ): BrandStoreReviewResponse {
        val reviews = brandStoreCacheService.getBestReviewsCache(brandStoreSeq)
        return reviews.takeIf {
            // 전체 조회이거나 첫페이지가 꽉 채워질때만 리턴
            it.isNotEmpty() && (limit == defaultLimit || it.size >= limit)
        }?.let { it ->
            var exposeList: List<ReviewSns> = it.map { review20 ->
                ReviewSns(
                        reviewSeq = review20.reviewSeq,
                        productNo = review20.productNo,
                        orderOptNo = review20.orderOptNo,
                        productName = review20.productName,
                        optionName = review20.optionName,
                        mId = review20.mId,
                        blindYn = review20.blindYn,
                        experienceGroupYn = review20.experienceGroupYn,
                        satisfaction = review20.satisfaction,
                        isAdult = review20.isAdult,
                        isExposeReview = review20.isExposeReview,
                        review10Content = review20.review10Content,
                        review20Content = review20.review20Content,
                        helpfulCount = review20.helpfulCount,
                        reviewDate = review20.reviewDate,
                        exposeNameYn = review20.exposeNameYn,
                        nickname = review20.nickname,
                        profileImageUri = review20.profileImageUri,
                        userName = review20.userName,
                        userStatus = review20.userStatus)
            }

            if (PC == userAgentType) {
                exposeList = getFulledPagingList(exposeList, limit.toInt())
            }
            BrandStoreReviewResponse(
                    reviews = exposeList.chunked(limit.toInt())[page.toInt() - 1]
                            .let {
                                reviewDtoConverter.convertEntityToBrandStoreReviewDtoSns(mId,
                                                                                         it,
                                                                                         userAgentType)
                            },
                    pagination = PaginationUtil.createPagination(page,
                                                                 limit,
                                                                 defaultPageCount,
                                                                 exposeList.size.toLong())
            )
        } ?: BrandStoreReviewResponse()
    }
}