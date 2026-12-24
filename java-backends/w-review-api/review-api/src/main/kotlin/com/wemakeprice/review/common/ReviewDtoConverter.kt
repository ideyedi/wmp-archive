package com.wemakeprice.review.common

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.api.brandStore.dto.BrandStoreReviewDto
import com.wemakeprice.review.api.catalog.v4.dto.ReviewResponseCatalog
import com.wemakeprice.review.api.review.dto.ReviewModifyReviewSns
import com.wemakeprice.review.api.review.dto.ReviewResponse
import com.wemakeprice.review.api.review.dto.SortedReviewImage
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.api.review.v3.dto.SortedReviewImageSns
import com.wemakeprice.review.api.review.v4.dto.ReviewModifyResponseV4
import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipResponse
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.TopicFeedResponse
import com.wemakeprice.review.api.user.dto.UserReview
import com.wemakeprice.review.api.util.UserAgentUtils
import com.wemakeprice.review.common.constants.EpReviewConst
import com.wemakeprice.review.common.dto.OgTagInfo
import com.wemakeprice.review.common.dto.linkSpec.LinkTypeUrl
import com.wemakeprice.review.common.enums.ApiLinkType
import com.wemakeprice.review.common.enums.LinkType
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewNotFoundProductException
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.entity.custom.ReviewSns
import com.wemakeprice.review.dao.wmp_review.mapper.CategorySlaveMapper
import com.wemakeprice.review.dao.wmp_review.mapper.TopicReviewSlaveMapper
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.UpperYnFlag
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.*
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import java.math.BigInteger
import java.time.LocalDate
import java.time.LocalDateTime
import com.wemakeprice.review.api.brandStore.v3.dto.BrandStoreReviewDto as BrandStoreReviewDtoV3

@Component
class ReviewDtoConverter(
        private val env: Environment,
        private val imageCdnRouteUtil: ImageCdnRouteUtil,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val tbReviewReportRepository: TbReviewReportRepository,
        private val tbReviewHelpfulRepository: TbReviewHelpfulRepository,
        private val tbUserRankingRepository: TbUserRankingRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository,
        private val tbOgTagMetaRepository: TbOgTagMetaRepository,
        private val wishlistRepository: WishlistRepository,
        private val tbUserBanRepository: TbUserBanRepository,
        private val tbUserReportRepository: TbUserReportRepository,
        private val topicReviewSlaveMapper: TopicReviewSlaveMapper,
        private val categorySlaveMapper: CategorySlaveMapper,
        private val linkShareUtil: LinkShareUtil,
        private val dateUtil: DateUtil
) {

    fun convertEntityToMustExposeReviewDto(isApp: Boolean,
                                           mId: Long,
                                           review: Review20,
                                           userAgentCd: Int
    ): ReviewResponse =
            convertEntityToDto(isApp, mId, listOf(review), userAgentCd) { true }[0]

    fun convertEntityToReviewModifyDtoSns(isApp: Boolean,
                                          mId: Long,
                                          review: ReviewSns,
                                          userAgentCd: Int
    ): ReviewModifyReviewSns =
            convertEntityToModifyDtoSns(listOf(review)) { it.isExposeReview }[0]

    fun convertEntityToReviewModifyDtoV4(isApp: Boolean,
                                         mId: Long,
                                         review: ReviewV4
    ): ReviewModifyResponseV4 =
            convertEntityToModifyDtoV4(listOf(review)) { it.isExposeReview }[0]

    fun convertEntityToReviewDto(mId: Long, reviews: List<Review20>, userAgentCd: Int): List<ReviewResponse> =
            convertEntityToDto(false, mId, reviews, userAgentCd) {
                it.isExposeReview
            }

    fun convertEntityToReviewDtoSns(mId: Long, reviews: List<ReviewSns>, userAgentCd: Int): List<ReviewResponseSns> =
            convertEntityToDtoSns(false, mId, reviews) {
                it.isExposeReview
            }

    fun convertEntityToReviewDtoSns(isApp: Boolean, mId: Long, reviews: List<ReviewSns>): List<ReviewResponseSns> =
            convertEntityToDtoSns(isApp, mId, reviews) {
                it.isExposeReview
            }

    fun convertEntityToReviewDtoCatalog(mId: Long, reviews: List<ReviewSns>): List<ReviewResponseCatalog> =
            convertEntityToDtoCatalog(false, mId, reviews) {
                it.isExposeReview
            }

    private fun convertEntityToDto(isApp: Boolean,
                                   mId: Long,
                                   reviews: List<Review20>,
                                   userAgentCd: Int,
                                   funIsExposeReview: (Review20) -> Boolean
    ): List<ReviewResponse> {
        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null

        val isLogin = (mId > 0L)
        val reviewImageMap = getReviewImageMap(reviewSeqs)
        val userRankingDailyMap = getUserRankingDailyMap(reviewMIds)

        if (isLogin) {
            reviewReportMap = getReviewReportMap(reviewSeqs, mId)
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
        }
        return reviews.mapIndexed { index, review ->
            // 신고
            val isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false
            val isUnhelpful = helpfulYn?.let { yn -> YnFlag.isN(yn) } ?: false

            // 탈퇴 및 탈퇴 여부에 따른 유저명/프로필 이미지 숨김 처리
            val isWithdraw = UserStatus.isInActive(review.userStatus)
            val userName = when {
                isWithdraw -> "*****"
                else       -> StringUtil.checkOverNickName(review.nickname)
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> review.profileImageUri ?: ""
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }

            var reviewImages: List<SortedReviewImage> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (funIsExposeReview(review)) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            ReviewResponse(
                    reviewSeq = review.reviewSeq,
                    productName = review.productName.trim(),
                    optionName = StringUtil.replaceOptTitle(review.optionName).trim(),
                    mId = review.mId,
                    userName = userName,
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBlind = YnFlag.isY(review.blindYn),
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isUnhelpful = isUnhelpful,
                    isWithdraw = isWithdraw,
                    profileImageUri = profileImageUri,
                    satisfaction = review.satisfaction,
                    reviewDate = review.reviewDate,
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    reviewImages = reviewImages
            ).apply {
                userRankingDailyMap[review.mId]?.also { list ->
                    if (list.isNotEmpty()) {
                        badge.userRanking = if (isApp) {
                            BadgeUtil.getUserRankingBadgeType2(list[0].ranking)
                        } else {
                            BadgeUtil.getUserRankingForWeb(list[0].ranking)
                        }
                    }
                }

                if (isApp) {
                    badge.sortedBadge = ArrayList()
                } else {
                    badge.hasRealName = false
                }
            }
        }
    }

    private fun convertEntityToDtoSns(isApp: Boolean,
                                      mId: Long,
                                      reviews: List<ReviewSns>,
                                      funIsExposeReview: (ReviewSns) -> Boolean
    ): List<ReviewResponseSns> {
        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()
        val productNos = reviews.map { it.productNo }.distinct()

        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        val userRankingDailyMap = getUserRankingDailyMap(reviewMIds)
        val isLogin = (mId > 0L)

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null
        var productWishedMap: Map<BigInteger, List<Wishlist>>? = null
        var userBanMap: Map<Long, List<TbUserBan>>? = null
        var userReportMap: Map<Long, List<TbUserReport>>? = null

        if (isLogin) {
            reviewReportMap = getReviewReportMap(reviewSeqs, mId)
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
            productWishedMap = getProductWishedMap(mId, LinkType.Const.PROD, productNos, UpperYnFlag.Const.Y)
            userBanMap = getUserBanMap(reviewMIds, mId)
            userReportMap = getUserReportMap(reviewMIds, mId)
        }
        return reviews.mapIndexed { index, review ->
            // 신고
            val isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()

            // 유저 신고
            val isUserReported = null != userReportMap && !userReportMap[review.mId].isNullOrEmpty()

            // 차단
            val isBanned = null != userBanMap && !userBanMap[review.mId].isNullOrEmpty()

            // 위시 상품 여부
            val isWishlist = null != productWishedMap && !productWishedMap[review.productNo].isNullOrEmpty()

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false

            // 탈퇴 및 탈퇴 여부에 따른 유저명/프로필 이미지 숨김 처리
            val isWithdraw = UserStatus.isInActive(review.userStatus)
            val userName = when {
                isWithdraw -> "*****"
                else       -> StringUtil.checkOverNickName(review.nickname)
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> review.profileImageUri ?: ""
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }

            var reviewImages: List<SortedReviewImageSns> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (isBanned) {
                review.review10Content = "내가 차단한 유저입니다."
                review.review20Content = "내가 차단한 유저입니다."
            } else if (isReported) {
                review.review10Content = "내가 신고한 리뷰입니다."
                review.review20Content = "내가 신고한 리뷰입니다."
            } else if (funIsExposeReview(review)) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            ReviewResponseSns(
                    reviewSeq = review.reviewSeq,
                    productNo = review.productNo,
                    productName = review.productName.trim(),
                    optionName = StringUtil.replaceOptTitle(review.optionName).trim(),
                    mId = review.mId,
                    userName = userName,
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBlind = YnFlag.isY(review.blindYn),
                    isBanned = isBanned,
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isWithdraw = isWithdraw,
                    profileImageUri = profileImageUri,
                    satisfaction = review.satisfaction,
                    reviewDate = review.reviewDate,
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    reviewImages = reviewImages,
                    isWishlist = isWishlist,
                    isBest = review.isBest,
                    thumbnailUri = WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                                  env.activeProfiles[0],
                                                                  ImageType.PRODUCT_MAIN_SMALL),
                    linkShareReview = linkShareUtil.getLinkShareReview(ReviewCryptoUtil.encrypt(review.mId),
                                                                       review.reviewSeq),
                    isUserReported = isUserReported
            ).apply {
                userRankingDailyMap[review.mId]?.also { list ->
                    if (list.isNotEmpty()) {
                        badge.userRanking = if (isApp) {
                            BadgeUtil.getUserSnsRankingBadge(list[0].ranking)
                        } else {
                            BadgeUtil.getUserRankingForWeb(list[0].ranking)
                        }
                    }
                }
            }
        }
    }

    private fun convertEntityToDtoCatalog(isApp: Boolean,
                                          mId: Long,
                                          reviews: List<ReviewSns>,
                                          funIsExposeReview: (ReviewSns) -> Boolean
    ): List<ReviewResponseCatalog> {
        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()
        val productNos = reviews.map { it.productNo }.distinct()

        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        val userRankingDailyMap = getUserRankingDailyMap(reviewMIds)
        val isLogin = (mId > 0L)

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null
        var productWishedMap: Map<BigInteger, List<Wishlist>>? = null
        var userBanMap: Map<Long, List<TbUserBan>>? = null
        var userReportMap: Map<Long, List<TbUserReport>>? = null

        if (isLogin) {
            reviewReportMap = getReviewReportMap(reviewSeqs, mId)
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
            productWishedMap = getProductWishedMap(mId, LinkType.Const.PROD, productNos, UpperYnFlag.Const.Y)
            userBanMap = getUserBanMap(reviewMIds, mId)
            userReportMap = getUserReportMap(reviewMIds, mId)
        }
        return reviews.mapIndexed { index, review ->
            // 신고
            val isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()

            // 유저 신고
            val isUserReported = null != userReportMap && !userReportMap[review.mId].isNullOrEmpty()

            // 차단
            val isBanned = null != userBanMap && !userBanMap[review.mId].isNullOrEmpty()

            // 위시 상품 여부
            val isWishlist = null != productWishedMap && !productWishedMap[review.productNo].isNullOrEmpty()

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false

            // 탈퇴 및 탈퇴 여부에 따른 유저명/프로필 이미지 숨김 처리
            val isWithdraw = UserStatus.isInActive(review.userStatus)
            val userName = when {
                isWithdraw -> "*****"
                else       -> StringUtil.checkOverNickName(review.nickname)
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> review.profileImageUri ?: ""
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }

            var reviewImages: List<SortedReviewImageSns> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (isBanned) {
                review.review10Content = "내가 차단한 유저입니다."
                review.review20Content = "내가 차단한 유저입니다."
            } else if (isReported) {
                review.review10Content = "내가 신고한 리뷰입니다."
                review.review20Content = "내가 신고한 리뷰입니다."
            } else if (funIsExposeReview(review)) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            ReviewResponseCatalog(
                    mallId = EpReviewConst.WMP_REVIEW,
                    mallName = EpReviewConst.WMP_MALL_NAME,
                    reviewSeq = review.reviewSeq,
                    productNo = review.productNo,
                    productName = review.productName.trim(),
                    optionName = StringUtil.replaceOptTitle(review.optionName).trim(),
                    mId = review.mId,
                    userName = userName,
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBlind = YnFlag.isY(review.blindYn),
                    isBanned = isBanned,
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isWithdraw = isWithdraw,
                    profileImageUri = profileImageUri,
                    satisfaction = review.satisfaction,
                    reviewDate = review.reviewDate,
                    reviewDateOri = review.reviewDate.time,
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    reviewImages = reviewImages,
                    isWishlist = isWishlist,
                    isBest = review.isBest,
                    thumbnailUri = WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                                  env.activeProfiles[0],
                                                                  ImageType.PRODUCT_MAIN_SMALL),
                    linkShareReview = linkShareUtil.getLinkShareReview(ReviewCryptoUtil.encrypt(review.mId),
                                                                       review.reviewSeq),
                    link = LinkTypeUrl(value = review.productNo.toString(), type = ApiLinkType.PROD),
                    isUserReported = isUserReported
            ).apply {
                userRankingDailyMap[review.mId]?.also { list ->
                    if (list.isNotEmpty()) {
                        badge.userRanking = if (isApp) {
                            BadgeUtil.getUserSnsRankingBadge(list[0].ranking)
                        } else {
                            BadgeUtil.getUserRankingForWeb(list[0].ranking)
                        }
                    }
                }
            }
        }
    }

    fun convertEntityToDtoV4(isApp: Boolean,
                             isMine: Boolean,
                             isChannelMain: Boolean,
                             mId: Long,
                             reviews: List<ReviewV4>,
                             isIncludeOgTagInfo: Boolean? = false
    ): List<TopicFeedResponse> {
        val now = LocalDateTime.now().toDate()
        val isWmpReviewFunc = { productNo: BigInteger -> !BigInteger.ZERO.equals(productNo) }

        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()
        val productNos = reviews.map { it.productNo }.filter(isWmpReviewFunc).distinct()
        val dcateCds = reviews.map { it.dcateCd }.filterNot { it == 0L }.distinct()

        val reviewTopicMap = if (reviewSeqs.isNotEmpty()) getReviewTopicMap(reviewSeqs) else mapOf()
        val categoryTopicMap = if (dcateCds.isNotEmpty()) getCategoryTopicMap(dcateCds) else mapOf()
        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        val userRankingDailyMap = getUserRankingDailyMap(reviewMIds)
        val isLogin = (mId > 0L)

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null
        var productWishedMap: Map<BigInteger, List<Wishlist>>? = null
        var userBanMap: Map<Long, List<TbUserBan>>? = null
        var ogTagMetaMap: Map<BigInteger, OgTagInfo>? = null
        var userReportMap: Map<Long, List<TbUserReport>>? = null

        if (isLogin) {
            if (!isChannelMain && !isMine) {
                reviewReportMap = getReviewReportMap(reviewSeqs, mId)
                userBanMap = getUserBanMap(reviewMIds, mId)
                userReportMap = getUserReportMap(reviewMIds, mId)
            }
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
            productWishedMap = getProductWishedMap(mId, LinkType.Const.PROD, productNos, UpperYnFlag.Const.Y)
        }

        if (true == isIncludeOgTagInfo) {
            ogTagMetaMap = getOgTagMetaMap(reviewSeqs)
        }

        return reviews.mapIndexed { index, review ->
            var isReported = false
            var isBanned = false
            var isUserReported = false

            if (!isChannelMain && !isMine) {
                //신고
                isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()
                //차단
                isBanned = null != userBanMap && !userBanMap[review.mId].isNullOrEmpty()
                // 유저 신고
                isUserReported = null != userReportMap && !userReportMap[review.mId].isNullOrEmpty()
            }

            // 위메프 리뷰
            val isWmpReview = isWmpReviewFunc(review.productNo)

            // 상품명, 옵션명, 상품평, 위시 상품 여부, 상품 썸네일 Uri, 토픽 리스트
            var productName: String? = null
            var optionName: String? = null
            var satisfaction: Int? = null
            var isWishlist: Boolean? = null
            var thumbnailUri: String? = null
            var reviewTopics = reviewTopicMap[review.reviewSeq] ?: listOf()

            if (isWmpReview) {
                productName = review.productName.trim()
                optionName = StringUtil.replaceOptTitle(review.optionName).trim()
                satisfaction = review.satisfaction
                isWishlist = null != productWishedMap && !productWishedMap[review.productNo].isNullOrEmpty()
                thumbnailUri = WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL)
                reviewTopics = reviewTopics.plus(listOf(FilterChipResponse.getWmpReviewFilterChip()))
                        .plus(categoryTopicMap[review.dcateCd] ?: listOf())
            }

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false

            // 탈퇴 및 탈퇴 여부에 따른 유저명/프로필 이미지 숨김 처리
            val isWithdraw = UserStatus.isInActive(review.userStatus)
            val userName = when {
                isWithdraw -> "*****"
                else       -> review.nickname
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> review.profileImageUri ?: ""
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }

            var reviewImages: List<SortedReviewImageSns> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (isBanned) {
                review.review20Content = "내가 차단한 유저입니다."
            } else if (isReported) {
                review.review20Content = "내가 신고한 리뷰입니다."
            } else if (review.isExposeReview) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            TopicFeedResponse(
                    reviewSeq = review.reviewSeq,
                    isWmpReview = isWmpReview,
                    productNo = review.productNo,
                    productName = productName,
                    optionName = optionName,
                    mId = review.mId,
                    userName = userName,
                    isBlind = YnFlag.isY(review.blindYn),
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBanned = isBanned,
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isWithdraw = isWithdraw,
                    profileImageUri = profileImageUri,
                    satisfaction = satisfaction,
                    reviewDate = review.reviewDate,
                    reviewDateMod = dateUtil.convertRegDt(review.reviewDate, now),
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    replyCount = review.replyCount,
                    reviewImages = reviewImages,
                    reviewTopics = reviewTopics,
                    isWishlist = isWishlist,
                    thumbnailUri = thumbnailUri,
                    linkShareReview = linkShareUtil.getLinkShareReview(ReviewCryptoUtil.encrypt(review.mId),
                                                                       review.reviewSeq),
                    ogTagMetaInfo = ogTagMetaMap?.get(review.reviewSeq),
                    isUserReported = isUserReported
            ).apply {
                userRankingDailyMap[review.mId]?.also { list ->
                    if (list.isNotEmpty()) {
                        badge.userRanking = if (isApp) {
                            BadgeUtil.getUserSnsRankingBadge(list[0].ranking)
                        } else {
                            BadgeUtil.getUserRankingForWeb(list[0].ranking)
                        }
                    }
                }
            }
        }
    }

    private fun convertEntityToModifyDtoSns(reviews: List<ReviewSns>,
                                            funIsExposeReview: (ReviewSns) -> Boolean
    ): List<ReviewModifyReviewSns> {
        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        return reviews.mapIndexed { index, review ->
            var reviewImages: List<SortedReviewImageSns> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (funIsExposeReview(review)) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            ReviewModifyReviewSns(
                    reviewSeq = review.reviewSeq,
                    satisfaction = review.satisfaction,
                    reviewContent = review.getContent(),
                    reviewImages = reviewImages
            )
        }
    }


    private fun convertEntityToModifyDtoV4(reviews: List<ReviewV4>,
                                           funIsExposeReview: (ReviewV4) -> Boolean
    ): List<ReviewModifyResponseV4> {
        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        return reviews.mapIndexed { index, review ->
            var reviewImages: List<SortedReviewImageSns> = listOf()
            var ogTagMetaInfo: OgTagInfo? = null

            // 리뷰 노출 여부에 따른 분기
            if (funIsExposeReview(review)) {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()

                ogTagMetaInfo = OgTagInfo.fromTbOgTagMeta(tbOgTagMetaRepository.findByReviewSeq(review.reviewSeq))
            } else {
                review.review10Content = ""
                review.review20Content = ""
            }

            ReviewModifyResponseV4(
                    reviewSeq = review.reviewSeq,
                    satisfaction = review.satisfaction,
                    reviewContent = review.getContent(),
                    reviewImages = reviewImages,
                    ogTagMetaInfo = ogTagMetaInfo
            )
        }
    }

    /**
     * 현재 조회하는 페이지에서 본인이 신고한 리뷰 목록
     * reviewSeq -> List<TbReviewReport>
     */
    private fun getReviewReportMap(reviewSeqs: List<BigInteger>, mId: Long): Map<BigInteger, List<TbReviewReport>> =
            tbReviewReportRepository.findByReviewSeqInAndReportMIdAndDelYn(reviewSeqs, mId, YnFlag.Const.N)
                    .groupBy { it.reviewSeq }

    /**
     * 현재 조회하는 페이지에서 본인이 신고한 리뷰 목록
     * reviewSeq -> List<TbReviewReport>
     */
    private fun getUserBanMap(reviewMIds: List<Long>, mId: Long): Map<Long, List<TbUserBan>> =
            tbUserBanRepository.findByBannedMIdInAndBanMIdAndUseYn(reviewMIds, mId, YnFlag.Const.Y)
                    .groupBy { it.bannedMId }

    /**
     * 현재 조회하는 페이지에서 본인이 신고한 유저의 목록
     * reviewSeq -> List<TbReviewReport>
     */
    private fun getUserReportMap(reviewMIds: List<Long>, mId: Long): Map<Long, List<TbUserReport>> =
            tbUserReportRepository.findByReportedMIdInAndReportMIdAndDelYn(reviewMIds, mId, YnFlag.Const.N)
                    .groupBy { it.reportedMId }

    private fun getProductWishedMap(mId: Long,
                                    linkType: String,
                                    productNos: List<BigInteger>,
                                    useYn: String
    ): Map<BigInteger, List<Wishlist>> =
            wishlistRepository.findByMIdAndLinkTypeAndLinkInfoInAndUseYn(mId, linkType, productNos, useYn)
                    .groupBy { it.linkInfo }

    /**
     * 현재 조회하는 페이지에서 본인이 도움 됨/안됨 누른 목록
     * reviewSeq -> TbReviewHelpful
     */
    private fun getHelpfulYnMap(reviewSeqs: List<BigInteger>, mId: Long): Map<BigInteger, TbReviewHelpful> =
            tbReviewHelpfulRepository.findByMIdAndReviewSeqIn(mId, reviewSeqs)
                    .associateBy { it.reviewSeq }

    /**
     * 현재 조회하는 리뷰들의 유저 랭킹
     * mId -> List<TbUserRankingDaily>
     */
    private fun getUserRankingDailyMap(mIds: List<Long>): Map<Long, List<TbUserRankingDaily>> =
            (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())
                    .let { rankingDate ->
                        tbUserRankingDailyRepository.findByMIdInAndRankingDate(mIds, rankingDate)
                    }.groupBy {
                        it.mId
                    }

    private fun getReviewImageMap(reviewSeqs: List<BigInteger>): Map<BigInteger, List<SortedReviewImage>> =
            tbReviewAttachFileRepository.findByReviewSeqInAndDelYnOrderBySortNo(reviewSeqs, YnFlag.Const.N)
                    .filter { it.attachType == AttachType.IMG.name }
                    .groupBy(
                            { it.reviewSeq },
                            { SortedReviewImage.makeFromTbReviewAttachFile(it) }
                    )


    private fun getReviewImageMapSns(reviewSeqs: List<BigInteger>): Map<BigInteger, List<SortedReviewImageSns>> =
            tbReviewAttachFileRepository.findByReviewSeqInAndDelYnOrderBySortNo(reviewSeqs, YnFlag.Const.N)
                    .groupBy(
                            { it.reviewSeq },
                            { SortedReviewImageSns.makeFromTbReviewAttachFile(it) }
                    )

    fun convertEntityToUserReviewDto(isMine: Boolean, reviews: List<Review20>): List<UserReview> =
            reviews.let {
                val reviewImages = it.map { review ->
                    review.reviewSeq
                }.let { reviewSeqs ->
                    tbReviewAttachFileRepository.findByReviewSeqInAndDelYnOrderBySortNo(reviewSeqs, YnFlag.Const.N)
                }.filter {
                    it.attachType == AttachType.IMG.name
                }.let { tbReviewAttachFiles ->
                    tbReviewAttachFiles.associate { key ->
                        val value = tbReviewAttachFiles.filter { tbReviewAttachFile ->
                            tbReviewAttachFile.reviewSeq == key.reviewSeq
                        }.mapIndexed { index, tbReviewAttachFile ->
                            SortedReviewImage.makeFromTbReviewAttachFile(tbReviewAttachFile).apply {
                                uri = imageCdnRouteUtil.getCdnReviewImage(uri, index)
                            }
                        }

                        key.reviewSeq to value
                    }
                }

                val tbViewBasicProdInfoMap = it.map { userReview ->
                    userReview.productNo
                }.let { productNos ->
                    getTbViewBasicProdInfoMap(productNos)
                }

                it.map { review ->
                    UserReview(review,
                               WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL),
                               reviewImages[review.reviewSeq] ?: listOf()).apply {
                        tbViewBasicProdInfoMap[review.productNo]?.also { tbViewBasicProdInfo ->
                            // 본인 작성 리뷰가 아니고, 후기 미노출 리뷰이면 내용을 노출하지 않음
                            if (!isMine && !tbViewBasicProdInfo.isExposeReview) {
                                content = ""
                                this.reviewImages = listOf()
                            }
                        } ?: throw ReviewNotFoundProductException()
                    }
                }
            }

    fun convertEntityToUserReviewSnsDto(isApp: Boolean,
                                        isMine: Boolean,
                                        mId: Long,
                                        reviews: List<ReviewSns>
    ): List<ReviewResponseSns> {

        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()
        val productNos = reviews.map { it.productNo }.distinct()

        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        val isLogin = (mId > 0L)

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null
        var productWishedMap: Map<BigInteger, List<Wishlist>>? = null
        var userBanMap: Map<Long, List<TbUserBan>>? = null
        var userReportMap: Map<Long, List<TbUserReport>>? = null

        if (isLogin) {
            if (!isMine) {
                reviewReportMap = getReviewReportMap(reviewSeqs, mId)
                userBanMap = getUserBanMap(reviewMIds, mId)
                userReportMap = getUserReportMap(reviewMIds, mId)
            }
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
            productWishedMap = getProductWishedMap(mId, LinkType.Const.PROD, productNos, UpperYnFlag.Const.Y)
        }
        return reviews.mapIndexed { index, review ->
            // 신고
            val isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()

            // 유저 신고
            val isUserReported = null != userReportMap && !userReportMap[review.mId].isNullOrEmpty()

            // 차단
            val isBanned = null != userBanMap && !userBanMap[review.mId].isNullOrEmpty()

            // 위시 상품 여부
            val isWishlist = null != productWishedMap && !productWishedMap[review.productNo].isNullOrEmpty()

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false

            val profileImageUri = review.profileImageUri ?: "".let { imageCdnRouteUtil.getCdnProfileImage(it, index) }
            var reviewImages: List<SortedReviewImageSns> = listOf()

            if (isBanned) {
                review.review10Content = "내가 차단한 유저입니다."
                review.review20Content = "내가 차단한 유저입니다."
            } else if (isReported) {
                review.review10Content = "내가 신고한 리뷰입니다."
                review.review20Content = "내가 신고한 리뷰입니다."
            } else if (!review.isExposeReview) {
                review.review10Content = ""
                review.review20Content = ""
            } else {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            }

            ReviewResponseSns(
                    reviewSeq = review.reviewSeq,
                    productNo = review.productNo,
                    productName = review.productName.trim(),
                    optionName = StringUtil.replaceOptTitle(review.optionName).trim(),
                    mId = review.mId,
                    userName = StringUtil.checkOverNickName(review.nickname),
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBanned = isBanned,
                    isBlind = YnFlag.isY(review.blindYn),
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isWithdraw = UserStatus.isInActive(review.userStatus),
                    profileImageUri = profileImageUri,
                    satisfaction = review.satisfaction,
                    reviewDate = review.reviewDate,
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    reviewImages = reviewImages,
                    isWishlist = isWishlist,
                    isBest = review.isBest,
                    thumbnailUri = WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                                  env.activeProfiles[0],
                                                                  ImageType.PRODUCT_MAIN_SMALL),
                    linkShareReview = linkShareUtil.getLinkShareReview(ReviewCryptoUtil.encrypt(review.mId),
                                                                       review.reviewSeq),
                    isUserReported = isUserReported
            )
        }
    }

    fun convertEntityToUserReviewDtoV4(isApp: Boolean,
                                       isMine: Boolean,
                                       mId: Long,
                                       reviews: List<ReviewV4>
    ): List<TopicFeedResponse> {
        val now = LocalDateTime.now().toDate()
        val isWmpReviewFunc = { productNo: BigInteger -> !BigInteger.ZERO.equals(productNo) }

        val reviewSeqs = reviews.map { it.reviewSeq }
        val reviewMIds = reviews.map { it.mId }.distinct()
        val productNos = reviews.map { it.productNo }.filter(isWmpReviewFunc).distinct()
        val dcateCds = reviews.map { it.dcateCd }.filterNot { it == 0L }.distinct()

        val reviewTopicMap = if (reviewSeqs.isNotEmpty()) getReviewTopicMap(reviewSeqs) else mapOf()
        val categoryTopicMap = if (dcateCds.isNotEmpty()) getCategoryTopicMap(dcateCds) else mapOf()
        val reviewImageMap = getReviewImageMapSns(reviewSeqs)
        val ogTagMetaMap = getOgTagMetaMap(reviewSeqs)
        val isLogin = (mId > 0L)

        var reviewReportMap: Map<BigInteger, List<TbReviewReport>>? = null
        var helpfulYnMap: Map<BigInteger, TbReviewHelpful>? = null
        var productWishedMap: Map<BigInteger, List<Wishlist>>? = null
        var userBanMap: Map<Long, List<TbUserBan>>? = null
        var userReportMap: Map<Long, List<TbUserReport>>? = null

        if (isLogin) {
            if (!isMine) {
                reviewReportMap = getReviewReportMap(reviewSeqs, mId)
                userBanMap = getUserBanMap(reviewMIds, mId)
                userReportMap = getUserReportMap(reviewMIds, mId)
            }
            helpfulYnMap = getHelpfulYnMap(reviewSeqs, mId)
            productWishedMap = getProductWishedMap(mId, LinkType.Const.PROD, productNos, UpperYnFlag.Const.Y)
        }
        return reviews.mapIndexed { index, review ->
            // 신고
            val isReported = null != reviewReportMap && !reviewReportMap[review.reviewSeq].isNullOrEmpty()

            // 유저 신고
            val isUserReported = null != userReportMap && !userReportMap[review.mId].isNullOrEmpty()

            // 차단
            val isBanned = null != userBanMap && !userBanMap[review.mId].isNullOrEmpty()

            // 위메프 리뷰
            val isWmpReview = isWmpReviewFunc(review.productNo)

            // 상품명, 옵션명, 상품평, 위시 상품 여부, 상품 썸네일 Uri, 토픽 리스트
            var productName: String? = null
            var optionName: String? = null
            var satisfaction: Int? = null
            var isWishlist: Boolean? = null
            var thumbnailUri: String? = null
            var reviewTopics = reviewTopicMap[review.reviewSeq] ?: listOf()

            if (isWmpReview) {
                productName = review.productName.trim()
                optionName = StringUtil.replaceOptTitle(review.optionName).trim()
                satisfaction = review.satisfaction
                isWishlist = null != productWishedMap && !productWishedMap[review.productNo].isNullOrEmpty()
                thumbnailUri = WmpImagePathUtils.getImagePath(review.productNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL)
                reviewTopics = reviewTopics.plus(listOf(FilterChipResponse.getWmpReviewFilterChip()))
                        .plus(categoryTopicMap[review.dcateCd] ?: listOf())
            }

            // 도움 됨 여부
            val helpfulYn = helpfulYnMap?.get(review.reviewSeq)?.helpfulYn
            val isHelpful = helpfulYn?.let { yn -> YnFlag.isY(yn) } ?: false

            // 탈퇴 및 탈퇴 여부에 따른 유저명/프로필 이미지 숨김 처리
            val isWithdraw = UserStatus.isInActive(review.userStatus)
            val userName = when {
                isWithdraw -> "*****"
                else       -> review.nickname
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> review.profileImageUri ?: ""
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }
            var reviewImages: List<SortedReviewImageSns> = listOf()

            // 리뷰 노출 여부에 따른 분기
            if (isBanned) {
                review.review10Content = "내가 차단한 유저입니다."
                review.review20Content = "내가 차단한 유저입니다."
            } else if (isReported) {
                review.review10Content = "내가 신고한 리뷰입니다."
                review.review20Content = "내가 신고한 리뷰입니다."
            } else if (!review.isExposeReview) {
                review.review10Content = ""
                review.review20Content = ""
            } else {
                reviewImages = reviewImageMap[review.reviewSeq]?.apply {
                    forEachIndexed { imageIndex, reviewImage ->
                        reviewImage.uri = imageCdnRouteUtil.getCdnReviewImage(reviewImage.uri, imageIndex)
                    }
                } ?: listOf()
            }

            TopicFeedResponse(
                    reviewSeq = review.reviewSeq,
                    isWmpReview = isWmpReview,
                    productNo = review.productNo,
                    productName = productName,
                    optionName = optionName,
                    mId = review.mId,
                    userName = userName,
                    isAdult = review.isAdult,
                    isReported = isReported,
                    isBanned = isBanned,
                    isBlind = YnFlag.isY(review.blindYn),
                    isMine = review.mId == mId,
                    isHelpful = isHelpful,
                    isWithdraw = isWithdraw,
                    profileImageUri = profileImageUri,
                    satisfaction = satisfaction,
                    reviewDate = review.reviewDate,
                    reviewDateMod = dateUtil.convertRegDt(review.reviewDate, now),
                    reviewContent = review.getContent(),
                    helpfulCount = review.helpfulCount,
                    replyCount = review.replyCount,
                    reviewImages = reviewImages,
                    reviewTopics = reviewTopics,
                    isWishlist = isWishlist,
                    thumbnailUri = thumbnailUri,
                    linkShareReview = linkShareUtil.getLinkShareReview(ReviewCryptoUtil.encrypt(review.mId),
                                                                       review.reviewSeq),
                    ogTagMetaInfo = ogTagMetaMap[review.reviewSeq],
                    isUserReported = isUserReported
            )
        }
    }

    private fun getTbViewBasicProdInfoMap(productNos: List<BigInteger>) =
            tbViewBasicProdInfoRepository.searchProdNoIn(productNos)
                    .associateBy { tbViewBasicProdInfo ->
                        tbViewBasicProdInfo.prodNo
                    }

    fun convertEntityToBrandStoreReviewDto(mId: Long,
                                           reviews: List<Review20>,
                                           userAgentType: String
    ): List<BrandStoreReviewDto> {
        val imageType = if (PC == userAgentType) {
            ImageType.PRODUCT_MAIN_LARGE
        } else {
            ImageType.PRODUCT_MAIN_SMALL
        }

        return convertEntityToDto(false, mId, reviews, UserAgentUtils.getUserAgentCd(
                userAgentType)) {
            it.isExposeReview
        }.mapIndexed { i, review ->
            BrandStoreReviewDto(reviewResponse = review,
                                productNo = reviews[i].productNo,
                                thumbnailUri = WmpImagePathUtils.getImagePath(reviews[i].productNo.toLong(),
                                                                              env.activeProfiles[0],
                                                                              imageType))
        }
    }

    fun convertEntityToBrandStoreReviewDtoSns(mId: Long,
                                              reviews: List<ReviewSns>,
                                              userAgentType: String
    ): List<BrandStoreReviewDtoV3> {
        val imageType = if (PC == userAgentType) {
            ImageType.PRODUCT_MAIN_LARGE
        } else {
            ImageType.PRODUCT_MAIN_SMALL
        }

        return convertEntityToDtoSns(false, mId, reviews) {
            it.isExposeReview
        }.mapIndexed { i, review ->
            BrandStoreReviewDtoV3(reviewResponse = review,
                                  productNo = reviews[i].productNo,
                                  thumbnailUri = WmpImagePathUtils.getImagePath(reviews[i].productNo.toLong(),
                                                                                env.activeProfiles[0],
                                                                                imageType))
        }
    }

    private fun getReviewTopicMap(reviewSeqs: List<BigInteger>): Map<BigInteger, List<FilterChipResponse>> =
            topicReviewSlaveMapper.selectReviewTopicList(reviewSeqs).groupBy { reviewFilterChip ->
                reviewFilterChip.reviewSeq
            }.mapValues { entry ->
                entry.value.map {
                    FilterChipResponse(
                            chipType = it.chipType,
                            chipCd = it.chipCd,
                            chipNm = it.chipNm
                    )
                }
            }

    private fun getCategoryTopicMap(dcateCds: List<Long>): Map<Long, List<FilterChipResponse>> =
            categorySlaveMapper.selectDetailCategoryList(dcateCds).groupBy {
                it.dcateCd
            }.mapValues { entry ->
                entry.value.map {
                    FilterChipResponse(
                            chipType = FilterChipType.CATEGORY,
                            chipCd = it.gcateCd,
                            chipNm = it.dispGcateNm
                    )
                }
            }

    private fun getOgTagMetaMap(reviewSeqs: List<BigInteger>): Map<BigInteger, OgTagInfo> =
            tbOgTagMetaRepository.findByReviewSeqIn(reviewSeqs).associateBy {
                it.reviewSeq
            }.mapValues { entry ->
                entry.value.let {
                    OgTagInfo.fromTbOgTagMeta(it)
                }
            }
}