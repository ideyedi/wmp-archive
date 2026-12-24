package com.wemakeprice.review.api.catalog.v4

import com.wemakeprice.review.api.brandStore.constant.BrandStoreConstant.defaultPage
import com.wemakeprice.review.api.catalog.v3.CatalogSnsService
import com.wemakeprice.review.api.catalog.v4.dto.AllReviewCatalogInfo
import com.wemakeprice.review.api.catalog.v4.dto.CatalogSearchFilter
import com.wemakeprice.review.api.catalog.v4.dto.ReviewCatalogList
import com.wemakeprice.review.api.catalog.v4.dto.ReviewResponseCatalog
import com.wemakeprice.review.api.product.dto.SatisfactionRate
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.EpReviewConst.WMP_REVIEW
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.mongo.entity.EpReview
import com.wemakeprice.review.dao.mongo.repository.CustomEpReviewRepository
import com.wemakeprice.review.dao.wmp_review.entity.custom.PreSatisfactionRate
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewProdInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wsin.repository.CtlgWsProdMapRepository
import com.wemakeprice.review.lib.ProductUtil
import com.wemakeprice.review.lib.ceil
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import java.math.BigInteger
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class CatalogV4Service(
        private val applicationContext: ApplicationContext,
        private val catalogSnsService: CatalogSnsService,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val tbReviewProdInfoRepository: TbReviewProdInfoRepository,
        private val ctlgWsProdMapRepository: CtlgWsProdMapRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val customEpReviewRepository: CustomEpReviewRepository
) {
    private val logger = LoggerFactory.getLogger(CatalogV4Service::class.java)

    private lateinit var self: CatalogV4Service

    @PostConstruct
    fun init() {
        self = applicationContext.getBean(CatalogV4Service::class.java)
    }

    fun getAllReviewsCatalog(mId: Long, catalogId: Long, limit: Long, isIncludeEp: Boolean, isIncludeParentProd: Boolean = false) =
            AllReviewCatalogInfo<ReviewResponseCatalog>().apply {
                this.legacyReviewCount = 0
                val wsProdSeqList: List<String> =
                        ctlgWsProdMapRepository.findByCtlgSeq(catalogId.toBigInteger()).map { it.wsProdSeq }
                val epReviewCount =
                        if (wsProdSeqList.isNotEmpty()) getCatalogReviewEpCountByCatalogId(wsProdSeqList)
                        else 0
                val wmpReviewCount = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogIdWithParentProd(catalogId)
                var totalReviewCount = wmpReviewCount
                if (isIncludeEp) {
                    totalReviewCount += epReviewCount
                }
                if (totalReviewCount == 0L) {
                    return this.apply {
                        isExposeReview = true
                    }
                }
                var originTotalReviewCount = tbReviewProdInfoRepository.sumOriginReviewCountByCatalogId(catalogId)

                val epReviewRate =
                        if (isIncludeEp && epReviewCount > 0) getEpReviewSatisfaction(wsProdSeqList)
                        else Mono.just(PreSatisfactionRate())
                val reviewEp =
                        if (isIncludeEp && epReviewCount > 0) getReviewEp(wsProdSeqList,
                                                                          ReviewSnsSortType.RECENTLY,
                                                                          limit,
                                                                          0L,
                                                                          "")!!
                        else Mono.just(mutableListOf())

                val wmpReviewRate =
                        if (wmpReviewCount > 0) Mono.just(self.getSatisfactionCount(catalogId, isIncludeParentProd))
                        else Mono.just(PreSatisfactionRate())
                val reviewBest =
                        if (wmpReviewCount > 0) reviewDtoConverter.convertEntityToReviewDtoCatalog(mId,
                                                                                                   catalogSnsService.getCachedBestReviewsSns(
                                                                                                           catalogId, isIncludeParentProd))
                        else listOf()
                val reviewWmp =
                        if (wmpReviewCount - reviewBest.size > 0)
                            Mono.just(reviewDtoConverter.convertEntityToReviewDtoCatalog(
                                    mId,
                                    when (isIncludeParentProd) {
                                        true  -> tbReviewRepository.searchByCatalogIdSnsWithParentProd(
                                                catalogId,
                                                ReviewSnsSortType.RECENTLY,
                                                defaultPage,
                                                limit,
                                                false,
                                                reviewBest.map { it.reviewSeq })

                                        false -> tbReviewRepository.searchByCatalogIdSns(
                                                catalogId,
                                                ReviewSnsSortType.RECENTLY,
                                                defaultPage,
                                                limit,
                                                false,
                                                reviewBest.map { it.reviewSeq })
                                    }
                            ))
                        else Mono.just(listOf())

                this.isExposeReview = catalogSnsService.getIsExposeReviewByCtlgSeq(catalogId, isIncludeParentProd)
                this.isExistBothWmpAndEp = wmpReviewCount > 0 && epReviewCount > 0
                this.reviewList =
                        Mono.zip(reviewEp, reviewWmp, epReviewRate, wmpReviewRate).subscribeOn(Schedulers.parallel())
                                .block()?.let {
                                    val transReviewEp = ReviewResponseCatalog.fromEpReview(it.t1)

                                    this.satisfactionRate =
                                            getSatisfactionRate(it.t3,
                                                                it.t4,
                                                                totalReviewCount.toInt())
                                    val totalReviewList =
                                            getSortedTotalReviewListLeavingBest(
                                                    transReviewEp,
                                                    it.t2,
                                                    ReviewSnsSortType.RECENTLY,
                                                    limit,
                                                    reviewBest.size)
                                    val bestPlusReviewList = expressToBest(reviewBest).plus(totalReviewList)
                                    val lastReviewEpSeq = getLastReviewEpSeq(totalReviewList)
                                    val lastReviewWmpSeq = getLastReviewWmpSeq(totalReviewList)
                                    ReviewCatalogList(
                                            reviewCount = totalReviewCount,
                                            originReviewCount = originTotalReviewCount,
                                            reviews = bestPlusReviewList,
                                            lastReviewSeqEP = when (it.t1.isEmpty()) {
                                                true  -> "-1"
                                                false -> lastReviewEpSeq
                                            },
                                            lastReviewSeqWMP = when (it.t2.isEmpty()) {
                                                true  -> BigInteger.valueOf(-1)
                                                false -> lastReviewWmpSeq
                                            },
                                            lastCommonInfo = if (totalReviewList.isNotEmpty()) totalReviewList[totalReviewList.lastIndex].reviewDateOri else null
                                    )
                                } ?: ReviewCatalogList()
            }

    fun getCatalogReviewEpCountByCatalogId(wsProdSeqList: List<String>, photoReviewOnly: Boolean = false): Long {
        return customEpReviewRepository.countByProductIdIn(wsProdSeqList, photoReviewOnly)
                       .doOnError {
                           logger.error("Error on getting from EP. ", it)
                       }
                       .onErrorReturn(0)
                       .block() ?: 0L
    }

    fun getEpReviewSatisfaction(productList: List<String>): Mono<PreSatisfactionRate> {
        return customEpReviewRepository.aggregateSatisfaction(productList)
                .collectMap({ it._id }, { it.count }).map {
                    PreSatisfactionRate(
                            score1 = it[1] ?: 0,
                            score2 = it[2] ?: 0,
                            score3 = it[3] ?: 0,
                            score4 = it[4] ?: 0,
                            score5 = it[5] ?: 0
                    )
                }
                .doOnError {
                    logger.error("Error on getting from EP. ", it)
                }
                .onErrorReturn(PreSatisfactionRate())
    }

    fun getSatisfactionRate(epReviewRate: PreSatisfactionRate,
                            wmpReviewRate: PreSatisfactionRate,
                            totalReviewCount: Int
    ): SatisfactionRate =
            SatisfactionRate(
                    satisfaction = (self.getTotalSumForAvg(epReviewRate) + self.getTotalSumForAvg(wmpReviewRate)) / totalReviewCount.toFloat()
                            .ceil(1),
                    rateItems = ProductUtil.convertSatisfactionRate(
                            PreSatisfactionRate( // ${viewScoreType.satisfaction}, 1, 0)) / COUNT(*) * 100)
                                    score5 = ((epReviewRate.score5 + wmpReviewRate.score5).toFloat() / totalReviewCount * 100).toInt(),
                                    score4 = ((epReviewRate.score4 + wmpReviewRate.score4).toFloat() / totalReviewCount * 100).toInt(),
                                    score3 = ((epReviewRate.score3 + wmpReviewRate.score3).toFloat() / totalReviewCount * 100).toInt(),
                                    score2 = ((epReviewRate.score2 + wmpReviewRate.score2).toFloat() / totalReviewCount * 100).toInt(),
                                    score1 = ((epReviewRate.score1 + wmpReviewRate.score1).toFloat() / totalReviewCount * 100).toInt()
                            )
                    )
            )

    // TODO : 캐시 적용 여부 확인
    fun getReviewEp(wsProdSeqList: List<String>,
                    sortType: ReviewSnsSortType,
                    limit: Long,
                    lastParameter: Long,
                    lastReviewId: String,
                    photoReviewOnly: Boolean = false
    ): Mono<MutableList<EpReview>>? {
        return customEpReviewRepository.findByProductIdIn(wsProdSeqList,
                                                          sortType,
                                                          limit,
                                                          lastParameter,
                                                          lastReviewId,
                                                          photoReviewOnly)
                .collectList()
                .doOnError {
                    logger.error("Error on getting from EP. ", it)
                }
                .onErrorReturn(mutableListOf())
    }

    private fun getLastReviewEpSeq(totalReviewList: List<ReviewResponseCatalog>) =
            totalReviewList.filter { totalList -> totalList.mallId != WMP_REVIEW }
                    .let { result ->
                        if (result.isNotEmpty()) {
                            result[result.lastIndex].reviewSeqEp.toString()
                        } else {
                            null
                        }
                    }

    private fun getLastReviewWmpSeq(totalReviewList: List<ReviewResponseCatalog>) =
            totalReviewList.filter { totalList -> totalList.mallId == WMP_REVIEW }
                    .let { result ->
                        if (result.isNotEmpty()) {
                            result[result.lastIndex].reviewSeq
                        } else {
                            null
                        }
                    }

    fun getCatalogReviews(mId: Long,
                          catalogId: Long,
                          catalogSearchFilter: CatalogSearchFilter,
                          isIncludeParentProd: Boolean = false
    ): ReviewCatalogList<ReviewResponseCatalog> =
            ReviewCatalogList<ReviewResponseCatalog>().apply {
                val wsProdSeqList: List<String> =
                        ctlgWsProdMapRepository.findByCtlgSeq(catalogId.toBigInteger()).map { it.wsProdSeq }

                var epReviewCount = 0L
                val wmpReviewCount = when (isIncludeParentProd) {
                    true -> tbReviewRepository.countExposingReviewByCatalogIdSnsWithParentProd(catalogId,
                                                                                               catalogSearchFilter.photoReviewOnly)

                    else -> tbReviewRepository.countExposingReviewByCatalogIdSns(catalogId,
                                                                                 catalogSearchFilter.photoReviewOnly)
                }


                var totalReviewCount = wmpReviewCount
                if (catalogSearchFilter.isIncludeEp) {
                    epReviewCount =
                            if (wsProdSeqList.isNotEmpty()) getCatalogReviewEpCountByCatalogId(wsProdSeqList,
                                                                                               catalogSearchFilter.photoReviewOnly)
                            else 0
                    totalReviewCount += epReviewCount
                }
                if (totalReviewCount == 0L) {
                    return ReviewCatalogList()
                }

                val reviewEp =
                        // catalogSearchFilter.lastReviewSeqEP가 == -1 인경우 조죄할 필요 X
                        if (catalogSearchFilter.lastReviewSeqEP == "-1" || (catalogSearchFilter.isIncludeEp && epReviewCount <= 0) || !catalogSearchFilter.isIncludeEp) {
                            Mono.just(mutableListOf())
                        } else {
                            getReviewEp(wsProdSeqList,
                                        catalogSearchFilter.sortType,
                                        catalogSearchFilter.limit,
                                        catalogSearchFilter.lastCommonInfo ?: 0L,
                                        catalogSearchFilter.lastReviewSeqEP ?: "",
                                        catalogSearchFilter.photoReviewOnly)!!
                        }
                val reviewBest =
                        if (ReviewSnsSortType.BEST_PLUS_RECENTLY == catalogSearchFilter.sortType && wmpReviewCount > 0 && catalogSearchFilter.lastCommonInfo == null)
                            reviewDtoConverter.convertEntityToReviewDtoCatalog(
                                    mId,
                                    catalogSnsService.getCachedBestReviewsSns(
                                            catalogId, isIncludeParentProd))
                        else listOf()
                val reviewWmp =
                        // catalogSearchFilter.lastReviewSeqWMP == -1 인경우 조죄할 필요 X
                        if (catalogSearchFilter.lastReviewSeqWMP == BigInteger.valueOf(-1) || wmpReviewCount - reviewBest.size <= 0) {
                            Mono.just(listOf())
                        } else {
                            Mono.just(reviewDtoConverter.convertEntityToReviewDtoCatalog(
                                    mId,
                                    when (isIncludeParentProd) {
                                        true -> tbReviewRepository.searchByCatalogIdSnsAndLastReviewSeqWithParentProd(
                                                catalogId,
                                                catalogSearchFilter.sortType,
                                                defaultPage,
                                                catalogSearchFilter.limit,
                                                catalogSearchFilter.photoReviewOnly,
                                                getBestReviewSeqsForExclude(catalogSearchFilter, reviewBest),
                                                catalogSearchFilter.lastReviewSeqWMP,
                                                catalogSearchFilter.lastCommonInfo)

                                        else -> tbReviewRepository.searchByCatalogIdSnsAndLastReviewSeq(
                                                catalogId,
                                                catalogSearchFilter.sortType,
                                                defaultPage,
                                                catalogSearchFilter.limit,
                                                catalogSearchFilter.photoReviewOnly,
                                                getBestReviewSeqsForExclude(catalogSearchFilter, reviewBest),
                                                catalogSearchFilter.lastReviewSeqWMP,
                                                catalogSearchFilter.lastCommonInfo)
                                    }
                            ))
                        }
                return Mono.zip(reviewEp, reviewWmp).subscribeOn(Schedulers.parallel())
                               .block()?.let {
                            val transReviewEp = ReviewResponseCatalog.fromEpReview(it.t1)
                            val totalReviewListExceptBest =
                                    getSortedTotalReviewListLeavingBest(
                                            transReviewEp,
                                            it.t2,
                                            catalogSearchFilter.sortType,
                                            catalogSearchFilter.limit,
                                            reviewBest.size)

                            val totalReviewList = expressToBest(reviewBest).plus(totalReviewListExceptBest)
                            val lastReviewEpSeq = getLastReviewEpSeq(totalReviewListExceptBest)
                            val lastReviewWmpSeq = getLastReviewWmpSeq(totalReviewListExceptBest)
                            var lastCommonInfo: Long? = null
                            if (totalReviewListExceptBest.isNotEmpty()) {
                                lastCommonInfo = when (catalogSearchFilter.sortType) {
                                    ReviewSnsSortType.RECENTLY, ReviewSnsSortType.BEST_PLUS_RECENTLY
                                         -> totalReviewListExceptBest.last().reviewDateOri

                                    else ->
                                        totalReviewListExceptBest.last().satisfaction.toLong()
                                }
                            }
                            ReviewCatalogList(
                                    reviewCount = totalReviewCount,
                                    reviews = totalReviewList,
                                    lastReviewSeqEP = when (it.t1.isEmpty()) {
                                        true  -> "-1"
                                        false -> lastReviewEpSeq ?: catalogSearchFilter.lastReviewSeqEP
                                    },
                                    lastReviewSeqWMP = when (it.t2.isEmpty()) {
                                        true  -> BigInteger.valueOf(-1)
                                        false -> lastReviewWmpSeq ?: catalogSearchFilter.lastReviewSeqWMP
                                    },
                                    lastCommonInfo = lastCommonInfo
                            )
                        } ?: ReviewCatalogList()
            }

    fun getTotalSumForAvg(preSatisfactionCount: PreSatisfactionRate): Int {
        return 1 * preSatisfactionCount.score1 + 2 * preSatisfactionCount.score2 + 3 * preSatisfactionCount.score3 + 4 * preSatisfactionCount.score4 + 5 * preSatisfactionCount.score5
    }

    // TODO Cacheable
    fun getSatisfactionCount(catalogId: Long, isIncludeParentProd: Boolean = false) = if (isIncludeParentProd) {
        tbReviewRepository.countEachSatisfactionByCatalogIdWithParentProd(catalogId) ?: PreSatisfactionRate()
    } else {
        tbReviewRepository.countEachSatisfactionByCatalogId(catalogId) ?: PreSatisfactionRate()
    }

    private fun expressToBest(bestReviews: List<ReviewResponseCatalog>): List<ReviewResponseCatalog> {
        return bestReviews.onEach {
            it.isBest = true
        }
    }

    private fun getSortedTotalReviewListLeavingBest(epReviewList: List<ReviewResponseCatalog>,
                                                    wmpReviewList: List<ReviewResponseCatalog>,
                                                    sortType: ReviewSnsSortType,
                                                    limit: Long,
                                                    reviewBestSize: Int
    ) = when (sortType) {
        ReviewSnsSortType.LOWER_SATISFACTION  -> {
            epReviewList.plus(wmpReviewList).sortedWith(
                    compareBy<ReviewResponseCatalog> { reviewResponseCatalog -> reviewResponseCatalog.satisfaction }
                            .thenByDescending { reviewResponseCatalog ->
                                getCriterialStringForSorting(reviewResponseCatalog)
                            })
        }

        ReviewSnsSortType.HIGHER_SATISFACTION -> {
            epReviewList.plus(wmpReviewList).sortedWith(
                    compareByDescending<ReviewResponseCatalog> { reviewResponseCatalog -> reviewResponseCatalog.satisfaction }
                            .thenByDescending { reviewResponseCatalog ->
                                getCriterialStringForSorting(reviewResponseCatalog)
                            })
        }

        else                                  -> {
            epReviewList.plus(wmpReviewList).sortedWith(
                    compareByDescending<ReviewResponseCatalog> { reviewResponseCatalog -> reviewResponseCatalog.reviewDateOri }
                            .thenByDescending { reviewResponseCatalog ->
                                getCriterialStringForSorting(reviewResponseCatalog)
                            })
        }
    }.take(limit.toInt() - reviewBestSize)

    private fun getCriterialStringForSorting(reviewResponseCatalog: ReviewResponseCatalog) =
            when (reviewResponseCatalog.mallId) {
                WMP_REVIEW -> String.format("%012d", reviewResponseCatalog.reviewSeq)
                else       -> reviewResponseCatalog.reviewSeqEp
            }

    fun getBestReviewSeqsForExclude(catalogSearchFilter: CatalogSearchFilter,
                                    reviewBest: List<ReviewResponseCatalog>
    ): List<BigInteger>? =
            if (ReviewSnsSortType.BEST_PLUS_RECENTLY == catalogSearchFilter.sortType) {
                if (catalogSearchFilter.lastCommonInfo == null) {
                    reviewBest.map { it.reviewSeq }
                } else catalogSearchFilter.bestReviewSeqs
            } else {
                null
            }
}