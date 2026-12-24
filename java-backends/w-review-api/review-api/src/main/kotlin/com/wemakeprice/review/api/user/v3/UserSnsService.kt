package com.wemakeprice.review.api.user.v3

import com.wemakeprice.review.api.category.v3.CategoryService
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.UserWritableProductList
import com.wemakeprice.review.api.user.v3.dto.*
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.UserDtoConverter
import com.wemakeprice.review.common.constants.EmptyProduct
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.core.exception.v3.*
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.entity.TbUserBan
import com.wemakeprice.review.dao.wmp_review.entity.TbUserReport
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.*
import com.wemakeprice.review.lib.score.user.UserScoreComponent
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class UserSnsService(
        private val applicationContext: ApplicationContext,
        private val userScoreComponent: UserScoreComponent,
        private val categoryService: CategoryService,
        private val tbUserRepository: TbUserRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val tbUserRankingRepository: TbUserRankingRepository,
        private val tbUserBanRepository: TbUserBanRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val tbUserReportRepository: TbUserReportRepository,
        private val userDtoConverter: UserDtoConverter,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil,
        private val imageCdnRouteUtil: ImageCdnRouteUtil,
        private val linkShareUtil: LinkShareUtil
) {
    private val defaultPageCount = 10L
    private val defaultPage = 1L

    private val logger = LoggerFactory.getLogger(UserSnsService::class.java)

    private lateinit var self: UserSnsService

    @PostConstruct
    fun setup() {
        self = applicationContext.getBean(UserSnsService::class.java)
    }

    fun getUserSnsWritableProductListByPage(mId: Long,
                                            startDate: LocalDate?,
                                            endDate: LocalDate?,
                                            page: Long,
                                            limit: Long
    ): UserWritableProductSnsInfo? {
        validatorUtil.validateMIdOrThrowException(mId)
        validatorUtil.validateMaxPeriodOrThrowException(startDate, endDate, 12)
        validatorUtil.validateMinimumDateOrThrowException(startDate, LocalDate.parse(UserConstant.minimumStartDate))

        val now = LocalDate.now()
        val defaultStartDate = now.minusMonths(3).withDayOfMonth(1)

        val startOfStartDate: Date = (startDate ?: defaultStartDate).atStartOfDay().toDate()
        val endOfEndDate: Date = (endDate ?: now).atTime(LocalTime.MAX).toDate()

        return UserWritableProductSnsInfo(
                writableReviews = getWritableProductListByOrderDtAndPage(
                        mId, startOfStartDate, endOfEndDate, page, limit
                ),
                timestamp = LocalDateTime.now().toEpochSecond()
        )
    }

    private fun getWritableProductListByOrderDtAndPage(mId: Long,
                                                       startDate: Date,
                                                       endDate: Date,
                                                       page: Long,
                                                       limit: Long
    ): UserWritableProductList {
        return tbReviewRepository.countWritableReviewByMIdAndOrderDt(mId, startDate, endDate).let { totalCount ->
            UserWritableProductList(
                    writableCount = totalCount,
                    userWritableProducts = tbViewOrderShippingInfoRepository.searchUserWritableProductByOrderDtAndOffset(
                            mId, startDate, endDate, PaginationUtil.getOffsetByPage(page, limit), limit
                    ).let {
                        userDtoConverter.convertProductEntityToDto(it)
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalCount)
            )
        }
    }

    fun getUserSnsWritableProductListByLastOrderOptionNo(mId: Long,
                                                         startDate: LocalDate?,
                                                         endDate: LocalDate?,
                                                         lastOrderOptionNo: Long,
                                                         limit: Long
    ): UserWritableProductSnsInfo {
        validatorUtil.validateMIdOrThrowException(mId)
        validatorUtil.validateMaxPeriodOrThrowException(startDate, endDate, 12)
        validatorUtil.validateMinimumDateOrThrowException(startDate, LocalDate.parse(UserConstant.minimumStartDate))

        val now = LocalDate.now()
        val defaultStartDate = now.minusMonths(3).withDayOfMonth(1)

        val startOfStartDate: Date = (startDate ?: defaultStartDate).atStartOfDay().toDate()
        val endOfEndDate: Date = (endDate ?: now).atTime(LocalTime.MAX).toDate()

        return UserWritableProductSnsInfo(
                writableReviews = getWritableProductListByLastOrderOptionNoAndOrderDt(
                        mId, startOfStartDate, endOfEndDate, lastOrderOptionNo, limit
                ),
                timestamp = LocalDateTime.now().toEpochSecond()
        )
    }

    private fun getWritableProductListByLastOrderOptionNoAndOrderDt(mId: Long,
                                                                    startDate: Date,
                                                                    endDate: Date,
                                                                    lastOrderOptionNo: Long,
                                                                    limit: Long
    ): UserWritableProductList {
        val writableProducts = tbViewOrderShippingInfoRepository.searchUserWritableProductByLastOrderOptNoAndOrderDt(
                mId, lastOrderOptionNo, startDate, endDate, limit
        )

        return UserWritableProductList(
                writableCount = if (limit == 1L && writableProducts.isNotEmpty()) {
                    1
                } else if (writableProducts.isEmpty()) {
                    0
                } else {
                    tbReviewRepository.countWritableReviewByMIdAndOrderDt(mId, startDate, endDate)
                },
                userWritableProducts = writableProducts.let {
                    userDtoConverter.convertProductEntityToDtoWithExposeReview(it)
                }
        )
    }

    fun getUserReviewSnsListByPage(encryptedMId: String, selfMId: Long?, page: Long, limit: Long): UserReviewSnsList =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong().let {
                validatorUtil.validateMIdOrThrowException(it)

                val isMine = (selfMId == it)

                val isProfileAccessibleYn =
                        YnFlag.isY(tbUserRepository.findByMId(it)?.profileAccessibleYn ?: "")

                val isBanned = selfMId != null && 0L < selfMId && !isMine
                               && YnFlag.isY(tbUserBanRepository.findByBannedMIdAndBanMId(it, selfMId)?.useYn ?: "")

                getReviewSnsListByPage(isMine, isProfileAccessibleYn, isBanned, it, selfMId ?: -1, page, limit)
            }

    fun getUserReviewSnsListByPage(mId: Long, page: Long, limit: Long): UserReviewSnsList {
        validatorUtil.validateMIdOrThrowException(mId)

        return getReviewSnsListByPage(true, true, false, mId, mId, page, limit)
    }

    private fun getReviewSnsListByPage(isMine: Boolean,
                                       isProfileAccessibleYn: Boolean,
                                       isBanned: Boolean,
                                       targetMId: Long,
                                       selfMId: Long,
                                       page: Long,
                                       limit: Long
    ): UserReviewSnsList =
            tbReviewRepository.countWrittenReviewSns(targetMId, isMine).let { totalCount ->
                UserReviewSnsList(
                        reviewCount = totalCount,
                        userReviews = if ((isMine || isProfileAccessibleYn) && !isBanned) {
                            tbReviewRepository.searchUserReviewByOffsetForSns(
                                    targetMId, isMine, PaginationUtil.getOffsetByPage(page, limit), limit
                            ).let {
                                reviewDtoConverter.convertEntityToUserReviewSnsDto(false, isMine, selfMId, it)
                            }
                        } else {
                            emptyList()
                        },
                        pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalCount)
                )
            }

    fun getUserReviewSnsListByLastReviewSeq(selfMId: Long?,
                                            encryptedMId: String,
                                            lastReviewSeq: Long,
                                            limit: Long
    ): UserProfileSnsInfo {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        validatorUtil.validateMIdOrThrowException(targetMId)

        val isMine = (targetMId == selfMId)

        return UserProfileSnsInfo(
                isMine = isMine,
                reviews = getReviewSnsListByLastReviewSeq(isMine,
                                                          targetMId,
                                                          selfMId ?: -1,
                                                          lastReviewSeq,
                                                          limit)
        )
    }

    fun getUserReviewSnsListByLastReviewSeq(mId: Long, lastReviewSeq: Long, limit: Long): UserProfileSnsInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileSnsInfo(
                isMine = true,
                reviews = getReviewSnsListByLastReviewSeq(true, mId, mId, lastReviewSeq, limit)
        )
    }

    private fun getReviewSnsListByLastReviewSeq(isMine: Boolean,
                                                targetMId: Long,
                                                selfMId: Long,
                                                lastReviewSeq: Long,
                                                limit: Long
    ): UserReviewSnsList {
        val isHiddenProfile =
                (selfMId != targetMId && YnFlag.isN(tbUserRepository.findByMId(targetMId)?.profileAccessibleYn ?: ""))

        val isBanned = 0L < selfMId && !isMine
                       && YnFlag.isY(tbUserBanRepository.findByBannedMIdAndBanMId(targetMId, selfMId)?.useYn ?: "")

        return UserReviewSnsList(
                reviewCount = tbReviewRepository.countWrittenReviewSns(targetMId, isMine),
                userReviews = if (!isHiddenProfile && !isBanned) {
                    tbReviewRepository.searchUserReviewByLastReviewSeqForSns(
                            targetMId, isMine, lastReviewSeq, limit
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewSnsDto(true, isMine, selfMId, it)
                    }
                } else {
                    emptyList()
                }
        )
    }

    private fun getReviewSnsListByLastReviewSeq(isMine: Boolean,
                                                targetMId: Long,
                                                selfMId: Long,
                                                isProfileAccessibleYn: Boolean,
                                                isBanned: Boolean,
                                                lastReviewSeq: Long,
                                                limit: Long
    ): UserReviewSnsList {
        val isHiddenProfile =
                (selfMId != targetMId && !isProfileAccessibleYn)

        return UserReviewSnsList(
                reviewCount = tbReviewRepository.countWrittenReviewSns(targetMId, isMine),
                userReviews = if (!isHiddenProfile && !isBanned) {
                    tbReviewRepository.searchUserReviewByLastReviewSeqForSns(
                            targetMId, isMine, lastReviewSeq, limit
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewSnsDto(true, isMine, selfMId, it)
                    }
                } else {
                    emptyList()
                }
        )
    }

    fun getUserProfileSnsInfoByPage(isApp: Boolean,
                                    encryptedMId: String,
                                    selfMId: Long?,
                                    reviewPage: Long,
                                    limit: Long?
    ): UserProfileSnsInfo {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        validatorUtil.validateMIdOrThrowException(targetMId)

        return getProfileSnsInfoByPage(isApp, targetMId == selfMId, targetMId, selfMId ?: -1,
                                       reviewPage, -1, -1, limit)
    }


    fun getUserProfileSnsInfoByPage(
            isApp: Boolean,
            mId: Long,
            reviewPage: Long,
            limit: Long?
    ): UserProfileSnsInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return getProfileSnsInfoByPage(isApp, true, mId, mId, reviewPage, -1, -1, limit)
    }


    private fun getProfileSnsInfoByPage(
            isApp: Boolean, isMine: Boolean,
            targetMId: Long, selfMId: Long,
            reviewPage: Long, gCateCode: Long,
            lastReviewSeq: Long, limit: Long?
    ): UserProfileSnsInfo {
        var reviewLimit = UserConstant.defaultWebReviewLimit
        var categoryReviewLimit = UserConstant.defaultWebCategoryReviewLimit

        if (limit != null) {
            reviewLimit = limit
            categoryReviewLimit = limit
        }

        val user = getUserSns(false, isMine, self.getTbUser(targetMId), selfMId)

        return UserProfileSnsInfo(
                isApp = false,
                isMine = isMine,
                user = user,
                reviews = getReviewSnsListByPage(isMine,
                                                 user.isProfileAccessible,
                                                 user.isBanned,
                                                 targetMId,
                                                 selfMId,
                                                 reviewPage,
                                                 reviewLimit),
                categoryReviewInfo = if (isMine) {
                    getUserCategoryReviewList(isApp, selfMId, gCateCode, lastReviewSeq, categoryReviewLimit)
                } else {
                    null
                },
                writableReviewThumbnails = if (isMine) {
                    getUserSnsWritableReviewThumbnailUri(selfMId)
                } else {
                    null
                }
        )
    }

    fun getUserProfileSnsInfoByLastSeq(isApp: Boolean,
                                       encryptedMId: String,
                                       selfMId: Long?,
                                       lastReviewSeq: Long,
                                       limit: Long
    ): UserProfileSnsInfo =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                    .let {
                        validatorUtil.validateMIdOrThrowException(it)

                        getProfileSnsInfoByLastSeq(isApp, it == selfMId, it, selfMId ?: -1,
                                                   lastReviewSeq, -1, -1, limit)
                    }

    fun getUserProfileSnsInfoByLastSeq(isApp: Boolean,
                                       mId: Long,
                                       lastReviewSeq: Long,
                                       limit: Long
    ): UserProfileSnsInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return getProfileSnsInfoByLastSeq(
                isApp, true, mId, mId, lastReviewSeq, -1, -1, limit
        )
    }

    private fun getProfileSnsInfoByLastSeq(isApp: Boolean,
                                           isMine: Boolean,
                                           targetMId: Long,
                                           selfMId: Long,
                                           lastUserReviewSeq: Long,
                                           gCateCode: Long,
                                           LastCategoryReviewSeq: Long,
                                           limit: Long
    ): UserProfileSnsInfo {
        val user = getUserSns(true, isMine, self.getTbUser(targetMId), selfMId)

        return UserProfileSnsInfo(
                isApp = true,
                isMine = isMine,
                user = user,
                reviews = getReviewSnsListByLastReviewSeq(isMine,
                                                          targetMId,
                                                          selfMId,
                                                          user.isProfileAccessible,
                                                          user.isBanned,
                                                          lastUserReviewSeq,
                                                          limit),
                categoryReviewInfo = if (isMine) {
                    getUserCategoryReviewList(isApp, selfMId, gCateCode, LastCategoryReviewSeq, limit)
                } else {
                    null
                },
                writableReviewThumbnails = if (isMine) {
                    getUserSnsWritableReviewThumbnailUri(targetMId)
                } else {
                    null
                }
        )
    }

    @Transactional(propagation = Propagation.NEVER)
    fun putUserProfileSns(isApp: Boolean, mId: Long, userSnsRequest: UserSnsRequest): UserProfileSnsModifyResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUser = self.getTbUser(mId)
        val originTbUser = tbUser.copy()
        var isUpdated = false

        if (null == userSnsRequest.profileImageUri && null == userSnsRequest.nickname) {
            throw ReviewHaveNotRequireParameterException()
        }

        // 프로필 이미지 변경
        userSnsRequest.profileImageUri?.also { profileImageUri ->
            if (tbUser.profileImageUri != profileImageUri) {
                tbUser.profileImageUri = profileImageUri
                isUpdated = true
            }
        }

        // 닉네임 변경
        if (userSnsRequest.nickname != null) {
            validatorUtil.getValidNickname(userSnsRequest.nickname, mId).also { validNickname ->
                // 닉네임 사용. 변경
                if (tbUser.nickname != validNickname) {
                    tbUser.nickname = validNickname
                    isUpdated = true
                    tbUser.useNicknameYn = YnFlag.Const.Y
                }
            }
        }

        if (isUpdated) {
            tbUserRepository.save(tbUser.apply {
                chgDt = LocalDate.now().toDate()
            })
        }

        if (YnFlag.isY(tbUser.useNicknameYn)) {
            try {
                validatorUtil.getValidNickname(tbUser.nickname, mId)
            } catch (e: ReviewExistUserNameException) {
                // 동시에 중복된 닉네임 변경을 요청할 경우 늦은 요청을 롤백
                tbUserRepository.save(originTbUser)
                throw e
            }
        }

        return UserProfileSnsModifyResponse(getUserSns(isApp, true, tbUser, tbUser.mId))
    }

    @Transactional
    fun updateUserProfileAccessibleYn(mId: Long, userProfileAccessRequest: UserProfileAccessRequest): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUser = self.getTbUser(mId)

        // 프로필 공개 여부 변경
        userProfileAccessRequest.isProfileAccessible?.let { isProfileAccessible ->
            YnFlag.byBoolean(isProfileAccessible)
        }?.also { isProfileAccessible ->
            if (tbUser.profileAccessibleYn != isProfileAccessible) {
                tbUserRepository.save(tbUser.apply {
                    profileAccessibleYn = isProfileAccessible
                })
            }
        }

        return DefaultResponse(isSuccess = true)
    }

    fun getTbUser(mId: Long): TbUser {
        var tu = tbUserRepository.findByMId(mId)

        if (null == tu) {
            tu = self.saveTbUser(mId)
        } else {
            val tvbmi = tbViewBasicMemberInfoRepository.findByMId(mId) ?: throw ReviewNotFoundUserException()
            checkAndUpdateCurrentUserID(tu, tvbmi)
        }
        return tu
    }

    private fun checkAndUpdateCurrentUserID(tu: TbUser, tvbmi: TbViewBasicMemberInfo) {
        if (YnFlag.isN(tu.useNicknameYn) && YnFlag.isN(tu.exposeNameYn)) {
            val currentNickname = ReviewCryptoUtil.getMaskingNickname(tvbmi)

            // 유저 ID 가 변경된 경우를 체크하여 Update
            if (tu.nickname != currentNickname) {
                self.updateCurrentUserID(tu, currentNickname)
            }
        }
    }

    @Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
                   propagation = Propagation.REQUIRES_NEW)
    fun saveTbUser(mId: Long): TbUser {
        return userScoreComponent.saveScore(mId)
    }

    @Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
                   propagation = Propagation.REQUIRES_NEW)
    fun updateCurrentUserID(tu: TbUser, currentNickname: String) {
        logger.info("update userId changes. {} to {}", tu.nickname, currentNickname)
        tu.apply {
            nickname = currentNickname
            chgDt = Date()
        }.let {
            tbUserRepository.save(it)
        }
    }

    private fun getUserSns(isApp: Boolean, isMine: Boolean, tbUser: TbUser, mId: Long): UserSns {
        val rankingDate =
                (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())

        val isHiddenProfile = !isMine && YnFlag.isN(tbUser.profileAccessibleYn)

        val isBanned = 0L < mId && !isMine
                       && YnFlag.isY(tbUserBanRepository.findByBannedMIdAndBanMId(tbUser.mId, mId)?.useYn ?: "")

        // 유저 신고 여부
        val isUserReported = (0L < mId && !isMine)
                             && (null != tbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn(tbUser.mId,
                                                                                                      mId,
                                                                                                      YnFlag.Const.N))

        return UserSns(isApp = isApp,
                       isMine = isMine,
                       isBanned = isBanned,
                       tbUser = tbUser,
                       currentRanking = if (!isHiddenProfile) {
                           tbUserRankingDailyRepository.findByMIdAndRankingDate(tbUser.mId, rankingDate)
                       } else {
                           null
                       },
                       linkShareProfile = if (!isHiddenProfile) {
                           linkShareUtil.getLinkShareProfile(ReviewCryptoUtil.encrypt(tbUser.mId))
                       } else {
                           null
                       },
                       isUserReported = isUserReported
        ).apply {
            profileImageUri = imageCdnRouteUtil.getCdnProfileImage(profileImageUri, 0)
            userName = StringUtil.checkOverNickName(userName)
        }
    }

    fun getUserSimpleSns(mId: Long): UserSimpleSns =
            UserSimpleSns(tbUser = self.getTbUser(mId)).apply {
                profileImageUri = imageCdnRouteUtil.getCdnProfileImage(profileImageUri, 0)
                userName = StringUtil.checkOverNickName(userName)
            }

    private fun getUserCategoryReviewList(isApp: Boolean,
                                          mId: Long,
                                          gCateCode: Long,
                                          lastReviewSeq: Long,
                                          limit: Long
    ) =
            UserCategoryReviewList(categories = categoryService.getCategories(),
                                   categoryReviews = categoryService.getCategoryReviewByLastSeq(isApp,
                                                                                                mId,
                                                                                                gCateCode,
                                                                                                lastReviewSeq,
                                                                                                limit)
            )

    fun getUserSnsWritableReviewThumbnailUri(mId: Long): List<String> {
        val limit = UserConstant.defaultWebWritableSnsLimit + 1

        return tbViewOrderShippingInfoRepository.searchUserWritableProductByOffset(
                mId, PaginationUtil.getOffsetByPage(defaultPage, limit), limit
        ).let {
            userDtoConverter.convertProductEntityToThumbnail(it)
        }
    }

    @Transactional
    fun postUserBan(encryptedMId: String, selfMId: Long?) =
            postUserBan(ReviewCryptoUtil.decrypt(encryptedMId).toLong(), selfMId, YnFlag.Const.Y)

    @Transactional
    fun putUserBanCancel(encryptedMId: String,
                         selfMId: Long?,
                         reviewSeq: BigInteger?,
                         isApp: Boolean
    ): ReviewModifyResponse {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        postUserBan(targetMId, selfMId, YnFlag.Const.N)

        return self.getReviewModifyResponse(reviewSeq, selfMId ?: -1, isApp)
    }

    @Transactional
    fun postUserBan(targetMId: Long, selfMId: Long?, banYn: String): DefaultResponse {
        if (selfMId == null) {
            throw ReviewRequireLoginException()
        }

        if (selfMId == targetMId) {
            throw ReviewCanNotBanMyselfException()
        }

        validatorUtil.validateMIdOrThrowException(selfMId)
        validatorUtil.validateMIdOrThrowException(targetMId)

        tbUserBanRepository.findByBannedMIdAndBanMId(targetMId, selfMId)
                ?.let { tbUserBan ->
                    if (banYn == tbUserBan.useYn) {
                        throw ReviewAlreadyProcessedRequestException()
                    }
                    tbUserBanRepository.save(tbUserBan.apply {
                        useYn = banYn
                        modifyDate = Date()
                    })
                } ?: if (YnFlag.isY(banYn)) {
            tbUserBanRepository.save(TbUserBan(banSeq = null,
                                               bannedMId = targetMId,
                                               banMId = selfMId,
                                               useYn = banYn,
                                               regDate = Date(),
                                               modifyDate = Date()
            ))
        } else {
            throw ReviewNotFoundBanException()
        }

        return DefaultResponse(isSuccess = true)
    }

    @Transactional
    fun getReviewModifyResponse(reviewSeq: BigInteger?, mId: Long, isApp: Boolean) = ReviewModifyResponse(
            isSuccess = true,
            review = if (reviewSeq != null) {
                tbReviewRepository.searchByReviewSeqSnsV4(reviewSeq,
                                                          mId,
                                                          false)
                        ?.let { review ->
                            reviewDtoConverter.convertEntityToReviewDtoSns(isApp,
                                                                           mId,
                                                                           listOf(review))[0].apply {
                                if (BigInteger.ZERO.equals(this.productNo)) {
                                    this.productName = EmptyProduct.PRODUCT_NAME
                                    this.optionName = EmptyProduct.OPTION_NAME
                                    this.thumbnailUri = EmptyProduct.THUMBNAIL_URI
                                }
                            }
                        }
            } else {
                null
            }
    )

    @Transactional
    fun putUserReport(mId: Long?, userMId: String, reportRequest: ReportRequest): DefaultResponse {
        if (mId == null) {
            throw ReviewRequireLoginException()
        }

        val targetMId = ReviewCryptoUtil.decrypt(userMId).toLong()

        validatorUtil.validateMIdOrThrowException(mId)

        if (mId == targetMId) throw ReviewUnableReportSelfException()

        // val tbUser: TbUser = tbUserRepository.findByMId(targetMId) ?: throw ReviewNotFoundUserException() // 추후 블라인드 용

        tbViewBasicMemberInfoRepository.findByMIdAndUserStatusNotIn(
                mId, UserStatus.withdrawStatus()
        )?.let { tbViewBasicMemberInfo ->
            val tbUserReport = tbUserReportRepository.findByReportMIdAndReportedMId(mId, targetMId)

            if (tbUserReport == null) {
                TbUserReport(
                        reportSeq = null,
                        reportedMId = targetMId,
                        reportTypeCd = reportRequest.reportType.value,
                        reportContent = validatorUtil.getReplacedEmoticonString(reportRequest.comment),
                        regDt = Date(),
                        chgDt = Date(),
                        reportMId = mId,
                        delYn = YnFlag.Const.N
                )
            } else {
                if (YnFlag.Const.N == tbUserReport.delYn) {
                    throw ReviewAlreadyExistsReportException()
                }
                tbUserReport.apply {
                    reportTypeCd = reportRequest.reportType.value
                    reportContent = validatorUtil.getReplacedEmoticonString(reportRequest.comment)
                    chgDt = Date()
                    delYn = YnFlag.Const.N
                }
            }.let {
                tbUserReportRepository.save(it)
            } // TODO :: 일정치 이상 누적시 블라인드 기능 추가

            return DefaultResponse(true)
        } ?: throw ReviewInActiveUserException()
    }

    @Transactional
    fun putUserReportCancel(mId: Long?,
                            userMId: String,
                            reviewSeq: BigInteger?,
                            isApp: Boolean
    ): ReviewModifyResponse {
        if (mId == null) {
            throw ReviewRequireLoginException()
        }

        val targetMId = ReviewCryptoUtil.decrypt(userMId).toLong()

        validatorUtil.validateMIdOrThrowException(mId)

        if (mId == targetMId) throw ReviewUnableReportSelfException()

        // val tbUser: TbUser = tbUserRepository.findByMId(targetMId) ?: throw ReviewNotFoundUserException() // 추후 블라인드 용

        val tbUserReport =
                tbUserReportRepository.findByReportMIdAndReportedMId(mId, targetMId) ?: throw ReviewNotFoundReport()

        tbUserReport.let {
            if (YnFlag.Const.Y == it.delYn) {
                // 이미 신고 해제한 경우
                throw ReviewAlreadyReportCanceled()
            } else {
                tbUserReport.apply {
                    delYn = YnFlag.Const.Y
                    chgDt = Date()
                }.let { tbReviewReport ->
                    tbUserReportRepository.save(tbReviewReport)
                }
            }
        }

        return self.getReviewModifyResponse(reviewSeq, mId, isApp)
    }
}