package com.wemakeprice.review.api.category.v3

import com.wemakeprice.review.api.category.v3.dto.CategoryResponse
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.common.CommonService
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.repository.TbCategoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ValidatorUtil
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import javax.annotation.PostConstruct

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class CategoryService(
        private val applicationContext: ApplicationContext,
        private val commonService: CommonService,
        private val tbCategoryRepository: TbCategoryRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil
) {

    private lateinit var self: CategoryService

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(CategoryService::class.java)
    }

    fun getCategories(): List<CategoryResponse> =
            tbCategoryRepository.findByUseYnOrderByPriorityAsc(YnFlag.Const.Y).map {
                CategoryResponse.fromEntity(it)
            }

    fun getCategoryReviewByLastSeq(isApp: Boolean,
                                   mId: Long,
                                   gCateCd: Long,
                                   lastReviewSeq: Long,
                                   limit: Long
    ): List<ReviewResponseSns> =
            self.getCategoryReviewByLastSeqCache(gCateCd, lastReviewSeq, limit).let {
                reviewDtoConverter.convertEntityToReviewDtoSns(isApp,
                                                               mId,
                                                               it)
            }

    @Cacheable(cacheNames = [RedisCacheConfig.CATEGORY_REVIEWS_CACHE_KEY],
               key = "#gCateCd.toString().concat('-').concat(#limit.toString())",
               condition = "#lastReviewSeq == -1",
               unless = "#result.size() == 0")
    fun getCategoryReviewByLastSeqCache(gCateCd: Long, lastReviewSeq: Long, limit: Long): List<ReviewSns> {
        if (gCateCd > 0) {
            validatorUtil.validateGcateCdOrThrowException(gCateCd)
        }

        val firstReviewSeq = commonService.getReviewSeqByRegDate(LocalDate.now().minusMonths(3))?.toLong()
        return tbReviewRepository.searchByGCateCdAndLastReviewSeq(gCateCd, firstReviewSeq, lastReviewSeq, limit)
    }
}