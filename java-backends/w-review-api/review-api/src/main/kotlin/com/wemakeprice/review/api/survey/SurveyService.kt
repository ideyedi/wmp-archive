package com.wemakeprice.review.api.survey

import com.wemakeprice.review.api.survey.dto.SurveyTypes
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.SurveyConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerObjectiveSummary
import com.wemakeprice.review.dao.wmp_review.entity.custom.SurveyAnswerRatingSummary
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.SurveyInputType
import com.wemakeprice.review.enums.SurveyType
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.math.RoundingMode

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class SurveyService(
        private val tbSurveyQuestionRepository: TbSurveyQuestionRepository,
        private val tbReviewSurveyAnswerRepository: TbReviewSurveyAnswerRepository,
        private val tbReviewSurveyObjectiveSummaryByProdRepository: TbReviewSurveyObjectiveSummaryByProdRepository,
        private val tbReviewSurveyRatingSummaryByProdRepository: TbReviewSurveyRatingSummaryByProdRepository,
        private val tbViewCategoryDivideRepository: TbViewCategoryDivideRepository,
        private val surveyConfig: SurveyConfig
) {

    fun getHighLevelObjectiveSummaryForProductQuestion(
            lowLevelSummary: List<SurveyTypes.LowLevelSummaryItem>
    ): List<SurveyTypes.HighLevelSummaryItem> {
        return lowLevelSummary.mapNotNull { item ->
            item.maxAnswerItem?.let { mostItem ->
                SurveyTypes.HighLevelSummaryItem(
                        questionText = item.questionText,
                        answerItem = SurveyTypes.AnswerSummaryItem(
                                answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                answerTextValue = mostItem.answerItem.answerTextValue,
                                answerTextPct = mostItem.answerItem.answerTextPct,
                                answerRatingValue = 0.0f
                        )
                )
            }
        }
    }

    fun getHighLevelRatingSummaryForProductQuestion(
            ratingSummary: List<SurveyAnswerRatingSummary>
    ): List<SurveyTypes.HighLevelSummaryItem> {
        return ratingSummary.groupBy(
                { Pair(it.questionSeq, it.name) },
                { Pair(it.ratingValue * it.totalRatingCount, it.totalRatingCount) }
        ).mapNotNull { entry ->
            entry.value.fold(0L) { sum, it -> sum + it.second }.takeIf {
                it >= surveyConfig.summaryImpressionMinimumAnswer
            }?.let { totalRatingCountSum ->
                val totalRatingValueSum = entry.value.fold(0L) { sum, it -> sum + it.first }

                SurveyTypes.HighLevelSummaryItem(
                        questionText = entry.key.second,
                        answerItem = SurveyTypes.AnswerSummaryItem(
                                answerType = SurveyTypes.AnswerSummaryItem.AnswerType.RATING,
                                answerTextValue = "",
                                answerTextPct = "",
                                answerRatingValue = if (totalRatingCountSum != 0L) {
                                    (totalRatingValueSum / totalRatingCountSum.toDouble()).toBigDecimal()
                                            .setScale(0, RoundingMode.FLOOR).toFloat()
                                } else 0.0f
                        )
                )
            }
        }
    }

    fun getLowLevelObjectiveSummaryForProductQuestion(
            objectiveSummary: List<SurveyAnswerObjectiveSummary>
    ): List<SurveyTypes.LowLevelSummaryItem> {
        return objectiveSummary.groupBy(
                { Pair(it.questionSeq, it.name) },
                { Pair(it.itemValue, it.totalChosenCount) }
        ).mapNotNull { entry ->
            entry.value.fold(0L) { sum, it -> sum + it.second }.takeIf {
                it >= surveyConfig.summaryImpressionMinimumAnswer
            }?.let { totalChosenCountSum ->
                val lastItem = entry.value.findLast { it.second >= 1 }
                var totalPct = 0L
                var maxPct = 0L
                var maxItem: SurveyTypes.AnswerSummaryItemWithMaxMark? = null

                SurveyTypes.LowLevelSummaryItem(
                        questionText = entry.key.second,
                        answers = entry.value.map { item ->
                            var pct = if (totalChosenCountSum != 0L) {
                                ((item.second / totalChosenCountSum.toDouble()) * 100L).toBigDecimal()
                                        .setScale(0, RoundingMode.FLOOR).toLong()
                            } else 0

                            totalPct += pct

                            if (lastItem == item && 100 - totalPct > 0) {
                                pct += 100 - totalPct
                            }

                            SurveyTypes.AnswerSummaryItemWithMaxMark(
                                    answerItem = SurveyTypes.AnswerSummaryItem(
                                            answerType = SurveyTypes.AnswerSummaryItem.AnswerType.TEXT,
                                            answerTextValue = item.first,
                                            answerTextPct = "$pct%",
                                            answerRatingValue = 0.0f
                                    ),
                                    isMax = false
                            ).also {
                                if (pct > maxPct) {
                                    maxPct = pct
                                    maxItem = it
                                }
                            }
                        }
                ).apply {
                    maxAnswerItem = maxItem
                }.also {
                    maxItem?.isMax = true
                }
            }
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.SURVEY_SEARCH_FILTERS_CACHE_KEY],
               key = "#productNo.toString().concat('-').concat(#surveyMappedCateCd.toString())",
               condition = "#surveyMappedCateCd != null",
               unless = "#result.size() == 0")
    fun getCachedSurveySearchFilter(productNo: BigInteger, surveyMappedCateCd: Long?): List<SurveyTypes.SearchFilterItem> {
        return getSurveySearchFilter(productNo, surveyMappedCateCd)
    }

    fun getSurveySearchFilter(productNo: BigInteger, surveyMappedCateCd: Long?): List<SurveyTypes.SearchFilterItem> {
        return surveyMappedCateCd?.let {
            tbSurveyQuestionRepository.findCustomerQuestionAttributes(
                    productNo, surveyMappedCateCd
            ).filter {
                it.minimumAnswerCount >= surveyConfig.summaryImpressionMinimumAnswer
            }.map { item ->
                item.subjectiveValues.split("/").takeIf { it.size == 3 }.let { ranges ->
                    SurveyTypes.SearchFilterItem(
                            filterId = item.questionSeq,
                            filterType = when (SurveyInputType.from(item.inputTypeCd)) {
                                SurveyInputType.OBJECTIVE  -> SurveyTypes.SearchFilterItem.FilterType.LIST
                                SurveyInputType.SUBJECTIVE -> SurveyTypes.SearchFilterItem.FilterType.RANGE
                                SurveyInputType.RATING     -> throw IllegalArgumentException(SurveyInputType.RATING.toString())
                            },
                            filterText = item.name,
                            rangeStart = ranges?.get(0)?.toInt() ?: 0,
                            rangeEnd = ranges?.get(1)?.toInt() ?: 0,
                            rangeStep = SurveyTypes.SearchFilterItem.RANGE_STEP_DEFAULT.takeIf { ranges != null } ?: 0,
                            rangeUnit = ranges?.get(2) ?: "",
                            values = item.objectiveValues.takeIf {
                                it.isNotEmpty()
                            }?.split("/")?.map { valueItemStr ->
                                valueItemStr.split(":").let {
                                    SurveyTypes.SearchFilterValueItem(
                                            id = it[0].toLong(),
                                            value = it[1]
                                    )
                                }
                            } ?: listOf()
                    )
                }
            }
        } ?: listOf()
    }

    fun getObjectiveSummaryForProductQuestion(productNo: BigInteger,
                                              surveyMappedCateCd: Long?
    ): List<SurveyAnswerObjectiveSummary> {
        return surveyMappedCateCd?.let {
            tbReviewSurveyObjectiveSummaryByProdRepository.findSurveyAnswerSummaryForProductQuestion(
                    productNo, surveyMappedCateCd
            )
        } ?: listOf()
    }

    fun getRatingSummaryForProductQuestion(productNo: BigInteger,
                                           surveyMappedCateCd: Long?
    ): List<SurveyAnswerRatingSummary> {
        return surveyMappedCateCd?.let {
            tbReviewSurveyRatingSummaryByProdRepository.findSurveyAnswerSummaryForProductQuestion(
                    productNo, surveyMappedCateCd
            )
        } ?: listOf()
    }

    @Cacheable(cacheNames = [RedisCacheConfig.SURVEY_SUMMARIES_CACHE_KEY],
               key = "#productNo.toString().concat('-').concat(#surveyMappedCateCd.toString())",
               condition = "#surveyMappedCateCd != null",
               unless = "#result.highLevelSummaries.size() == 0 and #result.lowLevelSummaries.size() == 0")
    fun getCachedSummaryInfoForProductQuestion(productNo: BigInteger,
                                               surveyMappedCateCd: Long?
    ): SurveyTypes.SummaryInfo {
        return getSummaryInfoForProductQuestion(productNo, surveyMappedCateCd)
    }

    fun getSummaryInfoForProductQuestion(productNo: BigInteger, surveyMappedCateCd: Long?): SurveyTypes.SummaryInfo {
        val objectiveSummary = getObjectiveSummaryForProductQuestion(productNo, surveyMappedCateCd)
        val ratingSummary = getRatingSummaryForProductQuestion(productNo, surveyMappedCateCd)

        return getLowLevelObjectiveSummaryForProductQuestion(objectiveSummary).let { lowLevelSurveySummary ->
            SurveyTypes.SummaryInfo(
                    highLevelSummaries = when (true) {
                        lowLevelSurveySummary.isNotEmpty() ->
                            getHighLevelObjectiveSummaryForProductQuestion(lowLevelSurveySummary)
                        ratingSummary.isNotEmpty()         ->
                            getHighLevelRatingSummaryForProductQuestion(ratingSummary)
                        else                               -> listOf()
                    },
                    lowLevelSummaries = when (true) {
                        lowLevelSurveySummary.isNotEmpty() -> lowLevelSurveySummary
                        else                               -> listOf()
                    }
            )
        }
    }

    @Cacheable(cacheNames = [RedisCacheConfig.SURVEY_ANSWERS_CACHE_KEY],
               key = "#reviewSeqs.toString().concat('-').concat(#surveyMappedCateCd.toString())",
               condition = "#reviewSeqs.size() > 0 and #reviewSeqs.size() <= 10 and #surveyMappedCateCd != null",
               unless = "#result.size() == 0")
    fun getCachedSurveyAnswer(reviewSeqs: List<BigInteger>,
                              surveyMappedCateCd: Long?
    ): Map<BigInteger, List<SurveyTypes.AnswerItem>> {
        return getSurveyAnswer(reviewSeqs, surveyMappedCateCd)
    }

    fun getSurveyAnswer(reviewSeqs: List<BigInteger>,
                        surveyMappedCateCd: Long?
    ): Map<BigInteger, List<SurveyTypes.AnswerItem>> {
        return surveyMappedCateCd?.let {
            tbReviewSurveyAnswerRepository.findSurveyAnswer(
                    reviewSeqs, surveyMappedCateCd
            ).groupBy(
                    { it.reviewSeq },
                    { answer ->
                        Pair(
                                answer.typeCd,
                                SurveyTypes.AnswerItem(
                                        questionText = answer.questionText,
                                        answerType = when (SurveyInputType.from(answer.inputTypeCd)) {
                                            SurveyInputType.RATING     -> SurveyTypes.AnswerItem.AnswerType.RATING
                                            SurveyInputType.OBJECTIVE,
                                            SurveyInputType.SUBJECTIVE -> SurveyTypes.AnswerItem.AnswerType.TEXT
                                        },
                                        answerTextValue = answer.answerTextValue,
                                        answerRatingValue = answer.answerRatingValue
                                )
                        )
                    }
            ).mapValues { entry ->
                entry.value.sortedBy { pair ->
                    when (SurveyType.from(pair.first)) {
                        SurveyType.PRODUCT  -> 1
                        SurveyType.CUSTOMER -> 2
                    }
                }.map { pair ->
                    pair.second
                }
            }
        } ?: mapOf()
    }

    fun getSurveyAnswer(reviewSeq: BigInteger, surveyMappedCateCd: Long?): List<SurveyTypes.AnswerItem> {
        return surveyMappedCateCd?.let {
            getSurveyAnswer(listOf(reviewSeq), surveyMappedCateCd)[reviewSeq]
        } ?: listOf()
    }

    @Cacheable(cacheNames = [RedisCacheConfig.SURVEY_MAPPED_CATE_CDS_CACHE_KEY],
               key = "#productNo",
               unless = "#result == null")
    fun getCachedSurveyMappedCateCd(productNo: BigInteger): Long? {
        return getSurveyMappedCateCd(productNo)
    }

    fun getSurveyMappedCateCd(productNo: BigInteger): Long? {
        return tbViewCategoryDivideRepository.findLowestSurveyMappedCateCd(productNo)
    }

}