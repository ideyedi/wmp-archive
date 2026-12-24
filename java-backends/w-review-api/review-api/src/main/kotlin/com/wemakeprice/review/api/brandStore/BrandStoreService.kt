package com.wemakeprice.review.api.brandStore

import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultLimit
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPage
import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPageCount
import com.wemakeprice.review.api.brandStore.dto.BrandStoreReviewResponse
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.lib.PaginationUtil
import org.springframework.stereotype.Service
import java.math.BigInteger

@Service
class BrandStoreService(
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
            var exposeList = it
            if (PC == userAgentType) {
                exposeList = getFulledPagingList(it, limit.toInt())
            }
            BrandStoreReviewResponse(
                    reviews = exposeList.chunked(limit.toInt())[page.toInt() - 1]
                            .let {
                                reviewDtoConverter.convertEntityToBrandStoreReviewDto(mId,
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