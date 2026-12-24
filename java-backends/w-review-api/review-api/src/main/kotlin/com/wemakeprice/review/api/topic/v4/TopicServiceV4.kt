package com.wemakeprice.review.api.topic.v4

import com.wemakeprice.review.api.category.v3.CategoryService
import com.wemakeprice.review.api.review.v4.dto.CategoryReviewParam
import com.wemakeprice.review.api.review.v4.dto.ChannelReviewParam
import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.review.v4.dto.TopicReviewParam
import com.wemakeprice.review.api.topic.v4.dto.*
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.v4.TopicNotValidException
import com.wemakeprice.review.dao.wmp_review.entity.TbTopicReview
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveMapperKt
import com.wemakeprice.review.dao.wmp_review.repository.TbCategoryRecommendReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbTopicRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbTopicReviewRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDateTime
import java.util.*

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRED,
        readOnly = true
)
@Service
class TopicServiceV4(
        private val tbTopicRepository: TbTopicRepository,
        private val tbTopicReviewRepository: TbTopicReviewRepository,
        private val tbCategoryRecommendReviewRepository: TbCategoryRecommendReviewRepository,
        private val categoryService: CategoryService,
        private val reviewSlaveMapperKt: ReviewSlaveMapperKt,
        private val reviewDtoConverter: ReviewDtoConverter
) {
    private val recommendTopicFeedListLimit = 40L
    private val recommendCategoryFeedListLimit = 20L
    fun getTopicsWithCategory(mId: Long): List<FilterChipResponse> =
            getTopics(mId).plus(
                    categoryService.getCategories().map {
                        FilterChipResponse.fromCategory(it)
                    })

    fun getTopicsForChannel(mId: Long): List<FilterChipResponse> =
            listOf(FilterChipResponse.getAllFilterChip()).plus(getTopicsWithCategory(mId))

    fun getTopics(): List<FilterChipResponse> {
        val now = LocalDateTime.now().toDate()

        return tbTopicRepository.findByUseYnAndDispStartDtLessThanEqualAndDispEndDtGreaterThanEqualOrderByPriorityAsc(
                YnFlag.Const.Y,
                now,
                now
        ).map {
            FilterChipResponse.fromEntity(it)
        }.plus(FilterChipResponse.getWmpReviewFilterChip())
    }

    private fun getTopics(mId: Long): List<FilterChipResponse> {
        return reviewSlaveMapperKt.selectTopicsByChannelReviews(mId).map {
            FilterChipResponse(
                    chipType = it.type,
                    chipCd = it.cd,
                    chipNm = it.nm
            )
        }.plus(FilterChipResponse.getWmpReviewFilterChip())
    }

    fun getTopicFeedListByLastSeq(mId: Long, topicCd: Long, lastReviewSeq: Long, limit: Long,
                                  filterChipType: FilterChipType, photoReviewOnly: Boolean, isApp: Boolean? = true
    ): TopicFeedList {
        val maxGenerationNo = tbCategoryRecommendReviewRepository.findByMaxGenerationNo() ?: -1L

        return when (filterChipType) {
            FilterChipType.TOPIC    -> reviewSlaveMapperKt.selectChannelTopicReviewList(
                    TopicReviewParam(topicCd,
                                     lastReviewSeq,
                                     mId,
                                     limit,
                                     photoReviewOnly))
            FilterChipType.CATEGORY -> reviewSlaveMapperKt.selectChannelCategoryReviewList(
                    CategoryReviewParam(lastReviewSeq,
                                        topicCd,
                                        mId,
                                        limit,
                                        photoReviewOnly,
                                        maxGenerationNo))
            else                    -> reviewSlaveMapperKt.selectChannelReviewList(
                    ChannelReviewParam(lastReviewSeq,
                                       mId,
                                       limit,
                                       filterChipType.toString(),
                                       photoReviewOnly,
                                       maxGenerationNo))
        }.let {
            TopicFeedList(isApp ?: true,
                          photoReviewOnly,
                          reviewDtoConverter.convertEntityToDtoV4(isApp = isApp!!,
                                                                  isMine = false,
                                                                  isChannelMain = true,
                                                                  mId = mId,
                                                                  reviews = if (lastReviewSeq <= 0L) {
                                                                      getRecommendTopicFeedList(
                                                                              filterChipType,
                                                                              topicCd,
                                                                              mId,
                                                                              photoReviewOnly,
                                                                              maxGenerationNo) + it
                                                                  } else {
                                                                      it
                                                                  },
                                                                  isIncludeOgTagInfo = true)
            )
        }
    }

    fun getRecommendTopicFeedList(filterChipType: FilterChipType,
                                  gcateCd: Long,
                                  mId: Long,
                                  photoReviewOnly: Boolean,
                                  maxGenerationNo: Long
    ): List<ReviewV4> =
            when (filterChipType) {
                FilterChipType.CATEGORY                       ->
                    reviewSlaveMapperKt.selectRecommendCategoryReviewList(
                            CategoryReviewParam(0,
                                                gcateCd,
                                                mId,
                                                recommendCategoryFeedListLimit,
                                                photoReviewOnly,
                                                maxGenerationNo)
                    )
                FilterChipType.WMP_REVIEW, FilterChipType.ALL ->
                    reviewSlaveMapperKt.selectRecommendReviewList(
                            ChannelReviewParam(0,
                                               mId,
                                               recommendTopicFeedListLimit,
                                               filterChipType.toString(),
                                               photoReviewOnly,
                                               maxGenerationNo))
                else                                          -> listOf()
            }


    @Transactional
    fun saveTopicList(topicList: List<TopicRequest>, reviewSeq: BigInteger): List<TbTopicReview> {

        val topicInRequest = topicList.filter { it.chipType == FilterChipType.TOPIC }.map { it.chipCd }

        return tbTopicRepository.findByTopicSeqIn(topicInRequest).let {
            if (topicInRequest.size != it.size) throw TopicNotValidException()

            it.map { topic ->
                TbTopicReview(
                        topicSeq = topic.topicSeq!!,
                        reviewSeq = reviewSeq,
                        delYn = YnFlag.Const.N,
                        regDt = Date(),
                        chgDt = Date()
                )
            }.let { topicList ->
                tbTopicReviewRepository.saveAll(topicList)
            }
        }
    }

    @Transactional
    fun modifyTopicList(topicList: List<TopicRequest>, reviewSeq: BigInteger): List<TbTopicReview> {
        val topicInRequest = topicList.filter { it.chipType == FilterChipType.TOPIC }.map { it.chipCd }

        return tbTopicReviewRepository.findByReviewSeq(reviewSeq).let { tbTopicUsedInReview ->
            val topicInDb = tbTopicRepository.findByTopicSeqIn(topicInRequest)

            if (topicInDb.size != topicInRequest.size) throw TopicNotValidException()

            val topicSeqUsedInReview = tbTopicUsedInReview.map { it.topicSeq }

            val saveTopicList = topicInRequest.subtract(topicSeqUsedInReview.toSet())
            val deleteTopicList = topicSeqUsedInReview.subtract(topicInRequest.toSet())

            saveTopicList.map { topicSeq ->
                TbTopicReview(
                        topicSeq = topicSeq,
                        reviewSeq = reviewSeq,
                        delYn = YnFlag.Const.N,
                        regDt = Date(),
                        chgDt = Date()
                )
            }.let { topicReview ->
                tbTopicReviewRepository.saveAll(topicReview)
            }

            tbTopicUsedInReview.filter { deleteTopicList.contains(it.topicSeq) }.onEach { deleteTopic ->
                deleteTopic.delYn = YnFlag.Const.Y
                deleteTopic.chgDt = Date()
            }.let { topicReview ->
                tbTopicReviewRepository.saveAll(topicReview)
            }
        }
    }

    fun getFilterChipsByUserReviews(mId: Long, isMine: Boolean): List<FilterChipResponse> {
        val param = UserFilterChipParam(
                mId = mId,
                isMine = isMine
        )
        return listOf(FilterChipResponse.getAllFilterChip()
        ).plus(reviewSlaveMapperKt.selectTopicsByUserReviews(param).map {
            FilterChipResponse(
                    chipType = it.type,
                    chipCd = it.cd,
                    chipNm = it.nm)
        })
    }
}