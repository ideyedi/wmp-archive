package com.wemakeprice.review.config

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.*
import com.wemakeprice.review.api.survey.dto.SurveyTypes
import org.springframework.context.annotation.Configuration

@Configuration
class RedisCacheConfig {
    companion object {
        const val PREFIX_SERVICE = "wmp-review-"
        const val DEFAULT_TTL_SEC = 5L

        const val COMMON_FIRST_REVIEW_SEQ_CACHE_KEY = "common:firstReviewSeq"
        const val COMMON_FIRST_REVIEW_SEQ_TTL_DAY = 1L

        const val BRANDSTORE_BEST_REVIEWS_CACHE_KEY = "brandstore:bestReviews"
        const val BRANDSTORE_BEST_REVIEWS_TTL_SEC = 30L

        const val CATALOG_BEST_REVIEWS_SNS_CACHE_KEY = "catalog:bestReviewsSns"
        const val CATALOG_REVIEWS_CACHE_KEY = "catalog:reviews"
        const val CATALOG_REVIEWS_SNS_CACHE_KEY = "catalog:reviewsSns"
        const val CATALOG_SATISFACTIONS_CACHE_KEY = "catalog:satisfactions"
        const val CATALOG_SATISFACTION_RATES_CACHE_KEY = "catalog:satisfactionRates"
        const val CATALOG_REVIEW_COUNTS_CACHE_KEY = "catalog:reviewCounts"
        const val CATALOG_ORIGIN_REVIEW_COUNTS_CACHE_KEY = "catalog:originReviewCounts"
        const val CATALOG_PHOTO_REVIEW_COUNTS_CACHE_KEY = "catalog:photoReviewCounts"
        const val CATALOG_IS_EXPOSE_REVIEWS_CACHE_KEY = "catalog:isExposeReviews"

        const val CATEGORY_REVIEWS_CACHE_KEY = "category:reviews"

        const val DEAL_BEST_REVIEWS_CACHE_KEY = "deal:bestReviews"
        const val DEAL_BEST_REVIEWS_SNS_CACHE_KEY = "deal:bestReviewsSns"
        const val DEAL_REVIEWS_CACHE_KEY = "deal:reviews"
        const val DEAL_REVIEWS_SNS_CACHE_KEY = "deal:reviewsSns"
        const val DEAL_SATISFACTIONS_CACHE_KEY = "deal:satisfactions"
        const val DEAL_SATISFACTION_RATES_CACHE_KEY = "deal:satisfactionRates"
        const val DEAL_REVIEW_COUNTS_CACHE_KEY = "deal:reviewCounts"
        const val DEAL_ORIGIN_REVIEW_COUNTS_CACHE_KEY = "deal:originReviewCounts"
        const val DEAL_PHOTO_REVIEW_COUNTS_CACHE_KEY = "deal:photoReviewCounts"
        const val DEAL_PROD_SUMMARY_INFOS_CACHE_KEY = "deal:prodSummaryInfos"

        const val PRODUCT_BEST_REVIEWS_CACHE_KEY = "product:bestReviews"
        const val PRODUCT_BEST_REVIEWS_SNS_CACHE_KEY = "product:bestReviewsSns"
        const val PRODUCT_REVIEWS_CACHE_KEY = "product:reviews"
        const val PRODUCT_REVIEWS_SNS_CACHE_KEY = "product:reviewsSns"
        const val PRODUCT_BASIC_PROD_INFOS_CACHE_KEY = "product:basicProdInfos"
        const val PRODUCT_BASIC_PROD_INFOS_SNS_CACHE_KEY = "product:basicProdInfosSns"
        const val PRODUCT_SATISFACTIONS_CACHE_KEY = "product:satisfactions"
        const val PRODUCT_SATISFACTION_RATES_CACHE_KEY = "product:satisfactionRates"
        const val PRODUCT_REVIEW_COUNTS_CACHE_KEY = "product:reviewCounts"
        const val PRODUCT_ORIGIN_REVIEW_COUNTS_CACHE_KEY = "product:originReviewCounts"
        const val PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY = "product:photoReviewCounts"
        const val PRODUCT_CATALOG_IDS_CACHE_KEY = "product:catalogIds"

        const val SURVEY_SEARCH_FILTERS_CACHE_KEY = "survey:searchFilters"
        const val SURVEY_SUMMARIES_CACHE_KEY = "survey:summaries"
        const val SURVEY_ANSWERS_CACHE_KEY = "survey:answers"
        const val SURVEY_MAPPED_CATE_CDS_CACHE_KEY = "product:surveyMappedCateCds"

        const val MESSAGE_FOLLOW_KEY = "message:follows"
        const val MESSAGE_NEW_FEED_KEY = "message:newFeeds"
        const val MESSAGE_REPLY_KEY = "message:replies"
        const val MESSAGE_REVIEW_LIKE_KEY = "message:reviewLikes"
        const val MESSAGE_REPLY_LIKE_KEY = "message:replyLikes"
        const val MESSAGE_TTL_HOURS = 4L

        const val CHANNEL_HASNEW_CACHE_KEY = "channel:hasnew"
        const val CHANNEL_HASNEW_TTL_HOURS = 24L

        const val USER_FILTERCHIPS_CACHE_KEY = "user:filterchips"
    }

    interface DefaultTypeTarget {
    }

    class DefaultTypeResolver : ObjectMapper.DefaultTypeResolverBuilder(ObjectMapper.DefaultTyping.NON_FINAL) {
        override fun useForType(t: JavaType?): Boolean {
            return (t?.isTypeOrSubTypeOf(DefaultTypeTarget::class.java) == true
                    || t?.isTypeOrSubTypeOf(Number::class.java) == true
                    || super.useForType(t))
        }
    }

    class DefaultTypingKeySerializer : JsonSerializer<Any>() {
        override fun serialize(value: Any?, gen: JsonGenerator?, serializers: SerializerProvider?) {
            if (value != null)
                gen?.writeFieldName(value::class.java.name + ":" + value)
        }
    }

    class DefaultTypingKeyDeserializer : KeyDeserializer() {
        override fun deserializeKey(key: String?, ctxt: DeserializationContext?): Any? {
            val index = key?.indexOf(':') ?: return key

            return ctxt?.findClass(key?.substring(0, index))
                    ?.getDeclaredConstructor(String::class.java)
                    ?.newInstance(key?.substring(index + 1))
        }
    }

    class AnswerSummaryItemWithMaxMarkDeserializer : JsonDeserializer<SurveyTypes.AnswerSummaryItemWithMaxMark>() {
        override fun deserialize(
                p: JsonParser?,
                ctxt: DeserializationContext?
        ): SurveyTypes.AnswerSummaryItemWithMaxMark? {
            val node: JsonNode = p?.codec?.readTree(p) ?: return null

            return SurveyTypes.AnswerSummaryItemWithMaxMark(
                    answerItem = SurveyTypes.AnswerSummaryItem(
                            answerType = SurveyTypes.AnswerSummaryItem.AnswerType.valueOf(node.get("answerType")
                                                                                                  ?.asText()
                                                                                          ?: ""),
                            answerTextValue = node.get("answerTextValue")?.asText() ?: "",
                            answerTextPct = node.get("answerTextPct")?.asText() ?: "",
                            answerRatingValue = node.get("answerRatingValue")?.floatValue() ?: 0F
                    ),
                    isMax = node.get("isMax")?.asBoolean() ?: false
            )
        }
    }

    class HighLevelSummaryItemDeserializer : JsonDeserializer<SurveyTypes.HighLevelSummaryItem>() {
        override fun deserialize(
                p: JsonParser?,
                ctxt: DeserializationContext?
        ): SurveyTypes.HighLevelSummaryItem? {
            val node: JsonNode = p?.codec?.readTree(p) ?: return null

            return SurveyTypes.HighLevelSummaryItem(
                    answerItem = SurveyTypes.AnswerSummaryItem(
                            answerType = SurveyTypes.AnswerSummaryItem.AnswerType.valueOf(node.get("answerType")
                                                                                                  ?.asText()
                                                                                          ?: ""),
                            answerTextValue = node.get("answerTextValue")?.asText() ?: "",
                            answerTextPct = node.get("answerTextPct")?.asText() ?: "",
                            answerRatingValue = node.get("answerRatingValue")?.floatValue() ?: 0F
                    ),
                    questionText = node.get("questionText")?.asText() ?: ""
            )
        }
    }
}