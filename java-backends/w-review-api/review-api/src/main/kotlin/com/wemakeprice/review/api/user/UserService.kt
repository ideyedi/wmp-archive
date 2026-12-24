package com.wemakeprice.review.api.user

import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.*
import com.wemakeprice.review.api.user.enums.UserProfileKey
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.UserDtoConverter
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewExistUserNameException
import com.wemakeprice.review.core.exception.ReviewHaveNotRequireParameterException
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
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
import java.net.URLDecoder
import java.time.LocalDate
import java.util.*
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRES_NEW,
               readOnly = true)
@Service
class UserService(
        private val applicationContext: ApplicationContext,
        private val userScoreComponent: UserScoreComponent,
        private val tbUserRepository: TbUserRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val tbUserRankingRepository: TbUserRankingRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val userDtoConverter: UserDtoConverter,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil,
        private val imageCdnRouteUtil: ImageCdnRouteUtil
) {
    private val defaultPageCount = 10L

    private lateinit var self: UserService
    private val logger = LoggerFactory.getLogger(UserService::class.java)

    @PostConstruct
    fun setup() {
        self = applicationContext.getBean(UserService::class.java)
    }

    fun validNickname(mId: Long, nickname: String?) {
        validatorUtil.validateMIdOrThrowException(mId)

        nickname?.also {
            validatorUtil.getValidNickname(URLDecoder.decode(it, "UTF-8"), mId)
        } ?: throw ReviewHaveNotRequireParameterException("닉네임을 입력하세요.")
    }

    fun getUserWritableProductListByPage(mId: Long, page: Long, limit: Long): UserWritableProductList {
        validatorUtil.validateMIdOrThrowException(mId)

        return tbReviewRepository.countWritableReviewByMId(mId).let { totalCount ->
            UserWritableProductList(
                    writableCount = totalCount,
                    userWritableProducts = tbViewOrderShippingInfoRepository.searchUserWritableProductByOffset(
                            mId, PaginationUtil.getOffsetByPage(page, limit), limit
                    ).let {
                        userDtoConverter.convertProductEntityToDto(it)
                    },
                    pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalCount)
            )
        }
    }

    fun getUserWritableProductListByLastOrderOptionNo(mId: Long,
                                                      lastOrderOptionNo: Long,
                                                      limit: Long
    ): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileInfo(
                isMine = true,
                writableReviews = getWritableProductListByLastOrderOptionNo(mId, lastOrderOptionNo, limit)
        )
    }

    private fun getWritableProductListByLastOrderOptionNo(mId: Long, lastOrderOptionNo: Long, limit: Long) =
            UserWritableProductList(
                    writableCount = tbReviewRepository.countWritableReviewByMId(mId),
                    userWritableProducts = tbViewOrderShippingInfoRepository.searchUserWritableProductByLastOrderOptNo(
                            mId, lastOrderOptionNo, limit
                    ).let {
                        userDtoConverter.convertProductEntityToDto(it)
                    }
            )

    fun getUserReviewListByPage(encryptedMId: String, page: Long, limit: Long): UserReviewList =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong().let {
                validatorUtil.validateMIdOrThrowException(it)

                getReviewListByPage(false, it, page, limit)
            }

    fun getUserReviewListByPage(mId: Long, page: Long, limit: Long): UserReviewList {
        validatorUtil.validateMIdOrThrowException(mId)

        return getReviewListByPage(true, mId, page, limit)
    }

    private fun getReviewListByPage(isMine: Boolean, mId: Long, page: Long, limit: Long): UserReviewList =
            tbReviewRepository.countWrittenReview(mId, isMine).let { totalCount ->
                UserReviewList(
                        reviewCount = totalCount,
                        userReviews = tbReviewRepository.searchUserReviewByOffset(
                                mId, isMine, PaginationUtil.getOffsetByPage(page, limit), limit
                        ).let {
                            reviewDtoConverter.convertEntityToUserReviewDto(isMine, it)
                        },
                        pagination = PaginationUtil.createPagination(page, limit, defaultPageCount, totalCount)
                )
            }

    fun getUserReviewListByLastReviewSeq(selfMId: Long?,
                                         encryptedMId: String,
                                         lastReviewSeq: Long,
                                         limit: Long
    ): UserProfileInfo {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        validatorUtil.validateMIdOrThrowException(targetMId)

        return UserProfileInfo(
                isMine = targetMId == selfMId,
                reviews = getReviewListByLastReviewSeq(false, targetMId, lastReviewSeq, limit)
        )
    }

    fun getUserReviewListByLastReviewSeq(mId: Long, lastReviewSeq: Long, limit: Long): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileInfo(
                isMine = true,
                reviews = getReviewListByLastReviewSeq(true, mId, lastReviewSeq, limit)
        )
    }

    private fun getReviewListByLastReviewSeq(isMine: Boolean,
                                             mId: Long,
                                             lastReviewSeq: Long,
                                             limit: Long
    ): UserReviewList =
            UserReviewList(
                    reviewCount = tbReviewRepository.countWrittenReview(mId, isMine),
                    userReviews = tbReviewRepository.searchUserReviewByLastReviewSeq(
                            mId, isMine, lastReviewSeq, limit
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewDto(isMine, it)
                    }
            )

    fun getUserProfileInfoByPage(encryptedMId: String,
                                 selfMId: Long?,
                                 reviewPage: Long,
                                 writableProductPage: Long,
                                 limit: Long?
    ): UserProfileInfo {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        validatorUtil.validateMIdOrThrowException(targetMId)

        return getProfileInfoByPage(targetMId == selfMId, targetMId, reviewPage, writableProductPage, limit)
    }

    fun getUserProfileInfoByKey(mId: Long, userProfileKey: UserProfileKey): Any {
        validatorUtil.validateMIdOrThrowException(mId)

        return when (userProfileKey) {
            UserProfileKey.PROFILE_IMAGE -> {
                self.getTbUser(mId).profileImageUri
            }
        }
    }

    fun getUserProfileInfoByPage(
            mId: Long,
            reviewPage: Long,
            writableProductPage: Long,
            limit: Long?
    ): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return getProfileInfoByPage(true, mId, reviewPage, writableProductPage, limit)
    }

    private fun getProfileInfoByPage(
            isMine: Boolean, mId: Long,
            reviewPage: Long, writableProductPage: Long, limit: Long?
    ): UserProfileInfo {
        var reviewLimit = UserConstant.defaultWebReviewLimit
        var writableLimit = UserConstant.defaultWebWritableLimit

        if (limit != null) {
            reviewLimit = limit
            writableLimit = limit
        }

        return UserProfileInfo(
                isApp = false,
                isMine = isMine,
                realName = tbViewBasicMemberInfoRepository.findByMId(mId)?.userName
                           ?: throw ReviewNotFoundUserException(),
                user = getUser(false, isMine, self.getTbUser(mId)),
                reviews = getReviewListByPage(isMine, mId, reviewPage, reviewLimit),
                writableReviews = if (isMine) {
                    getUserWritableProductListByPage(mId, writableProductPage, writableLimit)
                } else {
                    null
                }
        )
    }

    fun getUserProfileInfoByLastSeq(encryptedMId: String,
                                    lastReviewSeq: Long,
                                    lastOrderOptionNo: Long,
                                    limit: Long
    ): UserProfileInfo =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                    .let {
                        validatorUtil.validateMIdOrThrowException(it)

                        getProfileInfoByLastSeq(false, it, lastReviewSeq, lastOrderOptionNo, limit)
                    }

    fun getUserProfileInfoByLastSeq(mId: Long,
                                    lastReviewSeq: Long,
                                    lastOrderOptionNo: Long,
                                    limit: Long
    ): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return getProfileInfoByLastSeq(true, mId, lastReviewSeq, lastOrderOptionNo, limit)
    }

    private fun getProfileInfoByLastSeq(isMine: Boolean, mId: Long,
                                        lastReviewSeq: Long, lastOrderOptionNo: Long, limit: Long
    ): UserProfileInfo =
            UserProfileInfo(
                    isApp = true,
                    isMine = isMine,
                    realName = tbViewBasicMemberInfoRepository.findByMId(mId)?.userName
                               ?: throw ReviewNotFoundUserException(),
                    user = getUser(true, isMine, self.getTbUser(mId)),
                    reviews = getReviewListByLastReviewSeq(isMine, mId, lastReviewSeq, limit),
                    writableReviews = if (isMine) {
                        getWritableProductListByLastOrderOptionNo(mId, lastOrderOptionNo, limit)
                    } else {
                        null
                    }
            )

    fun getUserWritableProductCount(mId: Long): Long =
            try {
                validatorUtil.validateMIdOrThrowException(mId)
                tbReviewRepository.countWritableReviewByMId(mId)
            } catch (e: ReviewInActiveUserException) {
                0
            }

    fun getUserReviewCount(mId: Long): Long =
            try {
                validatorUtil.validateMIdOrThrowException(mId)
                tbReviewRepository.countWrittenReview(mId, true)
            } catch (e: ReviewInActiveUserException) {
                0
            }

    @Transactional(propagation = Propagation.NEVER)
    fun putUserProfile(isApp: Boolean, mId: Long, userRequest: UserRequest): UserProfileModifyResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUser = self.getTbUser(mId)
        val originTbUser = tbUser.copy()
        var isUpdated = false

        userRequest.isExposeName?.also { isExposeName ->
            // 실명 사용 여부
            if (isExposeName) {
                YnFlag.Const.Y
            } else {
                // 닉네임 유효성 체크
                validatorUtil.getValidNickname(userRequest.nickname, mId).also { validNickname ->
                    // 닉네임 사용. 변경
                    if (tbUser.nickname != validNickname) {
                        tbUser.nickname = validNickname
                        isUpdated = true
                    }
                }

                YnFlag.Const.N
            }.also { exposeNameYn ->
                if (tbUser.exposeNameYn != exposeNameYn) {
                    tbUser.exposeNameYn = exposeNameYn
                    isUpdated = true
                }
            }

            if (YnFlag.isN(tbUser.useNicknameYn) && !isExposeName) {
                tbUser.useNicknameYn = YnFlag.Const.Y
            }
        }

        // 유저 프로필 변경
        userRequest.profileImageUri?.also { profileImageUri ->
            if (tbUser.profileImageUri != profileImageUri) {
                tbUser.profileImageUri = profileImageUri
                isUpdated = true
            }
        }

        if (isUpdated) {
            tbUserRepository.save(tbUser)
            userScoreComponent.saveScore(mId)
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

        return UserProfileModifyResponse(getUser(isApp, true, tbUser))
    }

    /**
     * 프로필에 진입하는 시점에 TbUser 테이블에 정보가 없으면 새로 데이터를 생성.
     * 유저 점수 계산 후, TbViewBasicMemberInfo 테이블에서 유저 아이디 마스킹해서 넣어줌
     * 유저 ID 가 바뀐 상황 체크하여 Update, 2022/02/08
     */
    @Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
                   propagation = Propagation.REQUIRES_NEW)
    fun getTbUser(mId: Long): TbUser {
        var tu = tbUserRepository.findByMId(mId)

        if (null == tu) {
            tu = userScoreComponent.saveScore(mId)
        } else {
            val tvbmi = tbViewBasicMemberInfoRepository.findByMId(mId) ?: throw ReviewNotFoundUserException()
            updateCurrentUserID(tu, tvbmi)
        }
        return tu
    }

    private fun updateCurrentUserID(tu: TbUser, tvbmi: TbViewBasicMemberInfo) {
        if (YnFlag.isN(tu.useNicknameYn) && YnFlag.isN(tu.exposeNameYn)) {
            val currentNickname = ReviewCryptoUtil.getMaskingNickname(tvbmi)

            // 유저 ID 가 변경된 경우를 체크하여 Update
            if (tu.nickname != currentNickname) {
                logger.info("update userId changes. {} to {}", tu.nickname, currentNickname)
                tu.apply {
                    nickname = currentNickname
                    chgDt = Date()
                }.let {
                    tbUserRepository.save(it)
                }
            }
        }
    }

    private fun getUser(isApp: Boolean, isMine: Boolean, tbUser: TbUser): User =
            (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())
                    .let { rankingDate ->
                        User(isApp = isApp,
                             isMine = isMine,
                             tbUser = tbUser.apply {
                                 this.nickname = StringUtil.checkOverNickName(this.nickname)
                             },
                             tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.findByMId(tbUser.mId)
                                                     ?: throw ReviewNotFoundUserException(),
                             currentRanking = tbUserRankingDailyRepository.findByMIdAndRankingDate(tbUser.mId,
                                                                                                   rankingDate),
                             prevRanking = tbUserRankingDailyRepository.findByMIdAndRankingDate(tbUser.mId,
                                                                                                rankingDate.plusDays(-1))
                        )
                    }.apply {
                        profileImageUri = imageCdnRouteUtil.getCdnProfileImage(profileImageUri, 0)
                    }

    fun getWritableCountAndProfileImg(mId: Long): UserWStyle {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserWStyle(
                writableCount = tbReviewRepository.countWritableReviewByMId(mId),
                profileImage = tbUserRepository.findByMId(mId)?.profileImageUri?.let {
                    imageCdnRouteUtil.getCdnProfileImage(it, 0)
                }
        )
    }
}
