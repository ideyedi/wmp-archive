package com.wemakeprice.review.api.brandStore

abstract class AbstractBrandStoreService {
    /**
     * feature/PSD-1064 1~2개는 미표시, 3~5개는 상위 3개, 6~8개는 상위 6개, 9개 이상은 상위 9개만 반환
     */
    fun <T> getFulledPagingList(reviewList: List<T>, limit: Int): List<T> {
        val totalCount = reviewList.size
        return (reviewList.subList(0, totalCount - (totalCount % limit)))
    }
}