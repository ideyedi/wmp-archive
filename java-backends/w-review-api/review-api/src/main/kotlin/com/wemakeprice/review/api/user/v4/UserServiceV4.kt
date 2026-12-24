package com.wemakeprice.review.api.user.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.web.client.model.ResponseObject
import com.wemakeprice.review.api.config.constants.Constants.FOLLOWER_LIMIT
import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.api.mypage.MypageService
import com.wemakeprice.review.api.mypage.dto.ReviewStatusOrdersInfo
import com.wemakeprice.review.api.review.v4.dto.ReviewSaveResponse
import com.wemakeprice.review.api.review.v4.dto.ReviewV4
import com.wemakeprice.review.api.topic.v4.TopicServiceV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipResponse
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.user.v4.dto.*
import com.wemakeprice.review.common.ApiCallService
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.constants.UserFollowLatestReadFlag
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.dto.badge.SortedBadge
import com.wemakeprice.review.common.dto.badge.UserRankingBadgeSns
import com.wemakeprice.review.common.dto.messageEvent.FollowEvent
import com.wemakeprice.review.config.CryptoUtils
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewExistUserNameException
import com.wemakeprice.review.core.exception.ReviewHaveNotRequireParameterException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.core.exception.v4.*
import com.wemakeprice.review.dao.wmp_review.entity.*
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveMapperKt
import com.wemakeprice.review.dao.wmp_review.mapper.UserSlaveMapper
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.*
import com.wemakeprice.review.lib.score.user.UserScoreComponent
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.CacheConfig
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationEventPublisher
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import java.math.BigInteger
import java.net.URLDecoder
import java.time.LocalDate
import java.util.*
import javax.annotation.PostConstruct

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
@CacheConfig(cacheManager = "redisCacheManager")
class UserServiceV4(
        private val applicationContext: ApplicationContext,
        private val userScoreComponent: UserScoreComponent,
        private val userSnsService: UserSnsService,
        private val mypageService: MypageService,
        private val tbUserRepository: TbUserRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbUserRankingDailyRepository: TbUserRankingDailyRepository,
        private val tbUserRankingRepository: TbUserRankingRepository,
        private val tbUserBanRepository: TbUserBanRepository,
        private val tbUserMarketingChannelRepository: TbUserMarketingChannelRepository,
        private val tbUserRecommendStoreRepository: TbUserRecommendStoreRepository,
        private val tbUserFollowRepository: TbUserFollowRepository,
        private val tbUserReportRepository: TbUserReportRepository,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil,
        private val imageCdnRouteUtil: ImageCdnRouteUtil,
        private val linkShareUtil: LinkShareUtil,
        private val apiCallService: ApiCallService,
        private val topicServiceV4: TopicServiceV4,
        private val cryptoUtils: CryptoUtils,
        private val userSlaveMapper: UserSlaveMapper,
        private val applicationEventPublisher: ApplicationEventPublisher,
        private val reviewSlaveMapperKt: ReviewSlaveMapperKt
) {
    companion object {
        const val photoReviewOnlyDefault: Boolean = false
    }

    private val logger = LoggerFactory.getLogger(UserServiceV4::class.java)

    private lateinit var self: UserServiceV4

    private val userMarketingChannelLimitCount = 5L
    private val userRecommendStoreLimitCount = 10L
    private val userFollowingLimitCount = 20L

    @PostConstruct
    fun setup() {
        self = applicationContext.getBean(UserServiceV4::class.java)
    }

    fun getUserReviewListByLastReviewSeq(selfMId: Long?, encryptedMId: String, lastReviewSeq: Long, limit: Long,
                                         searchType: FilterChipType, searchValue: String, photoReviewOnly: Boolean
    ): UserProfileInfoV4 {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        validatorUtil.validateMIdOrThrowException(targetMId)

        val isMine = (targetMId == selfMId)

        return UserProfileInfoV4(
                isMine = isMine,
                reviews = getReviewListByLastReviewSeq(isMine,
                                                       targetMId,
                                                       selfMId ?: -1,
                                                       lastReviewSeq,
                                                       limit,
                                                       searchType, searchValue, photoReviewOnly)
        )
    }

    fun getUserReviewListByLastReviewSeq(mId: Long,
                                         lastReviewSeq: Long,
                                         limit: Long,
                                         searchType: FilterChipType,
                                         searchValue: String,
                                         photoReviewOnly: Boolean
    ): UserProfileInfoV4 {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileInfoV4(
                isMine = true,
                reviews = getReviewListByLastReviewSeq(true,
                                                       mId,
                                                       mId,
                                                       lastReviewSeq,
                                                       limit,
                                                       searchType,
                                                       searchValue,
                                                       photoReviewOnly)
        )
    }

    private fun getReviewListByLastReviewSeq(isMine: Boolean,
                                             targetMId: Long,
                                             selfMId: Long,
                                             lastReviewSeq: Long,
                                             limit: Long,
                                             searchType: FilterChipType,
                                             searchValue: String,
                                             photoReviewOnly: Boolean
    ): UserReviewListV4 {
        val isHiddenProfile =
                (selfMId != targetMId && YnFlag.isN(tbUserRepository.findByMId(targetMId)?.profileAccessibleYn ?: ""))

        val isBanned = 0L < selfMId && !isMine
                       && YnFlag.isY(tbUserBanRepository.findByBannedMIdAndBanMId(targetMId, selfMId)?.useYn ?: "")

        return UserReviewListV4(
                reviewCount = countWrittenReview(targetMId, isMine, searchType, searchValue, photoReviewOnly),
                userReviews = if (!isHiddenProfile && !isBanned) {
                    searchUserReviewByLastReviewSeq(
                            targetMId, isMine, lastReviewSeq, limit, searchType, searchValue, photoReviewOnly
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewDtoV4(true, isMine, selfMId, it)
                    }
                } else {
                    emptyList()
                }
        )
    }

    private fun getReviewListByLastReviewSeq(isMine: Boolean,
                                             targetMId: Long,
                                             selfMId: Long,
                                             isProfileAccessibleYn: Boolean,
                                             isBanned: Boolean,
                                             lastReviewSeq: Long,
                                             limit: Long,
                                             searchType: FilterChipType,
                                             searchValue: String,
                                             photoReviewOnly: Boolean
    ): UserReviewListV4 {
        val isHiddenProfile =
                (selfMId != targetMId && !isProfileAccessibleYn)

        return UserReviewListV4(
                reviewCount = countWrittenReview(targetMId, isMine, searchType, searchValue, photoReviewOnly),
                userReviews = if (!isHiddenProfile && !isBanned) {
                    searchUserReviewByLastReviewSeq(
                            targetMId, isMine, lastReviewSeq, limit, searchType, searchValue, photoReviewOnly
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewDtoV4(true, isMine, selfMId, it)
                    }
                } else {
                    emptyList()
                }
        )
    }

    private fun searchUserReviewByLastReviewSeq(mId: Long,
                                                isMine: Boolean,
                                                lastReviewSeq: Long,
                                                limit: Long,
                                                searchType: FilterChipType,
                                                searchValue: String,
                                                photoReviewOnly: Boolean
    ): List<ReviewV4> {
        val param = UserReviewParam(
                mId = mId,
                isMine = isMine,
                searchValue = searchValue,
                lastReviewSeq = lastReviewSeq,
                limit = limit,
                photoReviewOnly = photoReviewOnly
        )
        return when (searchType) {
            FilterChipType.ALL        -> {
                userSlaveMapper.searchUserReviewByLastReviewSeqForAll(param)
            }
            FilterChipType.WMP_REVIEW -> {
                userSlaveMapper.searchUserReviewByLastReviewSeqForWmpReview(param)
            }
            FilterChipType.CATEGORY   -> {
                userSlaveMapper.searchUserReviewByLastReviewSeqForCategory(param)
            }
            FilterChipType.TOPIC      -> {
                userSlaveMapper.searchUserReviewByLastReviewSeqForTopic(param)
            }
        }
    }

    private fun countWrittenReview(mId: Long,
                                   isMine: Boolean,
                                   searchType: FilterChipType,
                                   searchValue: String,
                                   photoReviewOnly: Boolean
    ): Long {
        val param = UserReviewParam(
                mId = mId,
                isMine = isMine,
                searchValue = searchValue,
                photoReviewOnly = photoReviewOnly
        )
        return when (searchType) {
            FilterChipType.ALL        -> {
                userSlaveMapper.countUserReviewForAll(param)
            }
            FilterChipType.WMP_REVIEW -> {
                userSlaveMapper.countUserReviewForWmpReview(param)
            }
            FilterChipType.CATEGORY   -> {
                userSlaveMapper.countUserReviewForCategory(param)
            }
            FilterChipType.TOPIC      -> {
                userSlaveMapper.countUserReviewForTopic(param)
            }
        }
    }

    fun getUserFollowInfo(mId: Long): UserFollowInfo {
        return tbUserFollowRepository.findFollowInfoByMId(mId)
    }

    fun getUserMarketingChannelListPure(mId: Long): List<TbUserMarketingChannel> {
        return tbUserMarketingChannelRepository.findByMIdOrderByPriority(mId)
    }

    fun getStoreInfoListByAPI(userRecommendStoreList: List<TbUserRecommendStore>): StoreInfoList? {
        return try {
            if (userRecommendStoreList.isEmpty()) {
                return null
            }

            var params = mutableListOf<StoreInfoParam>().apply {
                userRecommendStoreList.forEach {
                    var storeType: StoreType = StoreType.BRAND
                    var key = ""

                    if (null == it.brandStoreSeq && null == it.partnerId) {
                        return@forEach
                    } else if (null != it.brandStoreSeq) {
                        storeType = StoreType.BRAND
                        key = it.brandStoreSeq!!.toString()
                    } else if (null != it.partnerId) {
                        storeType = StoreType.PARTNER
                        key = it.partnerId!!
                    }

                    add(StoreInfoParam(type = storeType.toString(),
                                       key = cryptoUtils.encryptEtc(key)))
                }
            }

            if (params.isEmpty()) {
                return null
            }

            val response = apiCallService.postForResponseObject(
                    ResourceRouteName.FRONT_PARTNER,
                    ObjectMapper().writeValueAsString(params),
                    "/store/infos",
                    object : ParameterizedTypeReference<ResponseObject<StoreInfoList>>() {},
                    HttpHeaders().apply {
                        contentType = MediaType.APPLICATION_JSON_UTF8
                    }
            )

            response?.data
        } catch (e: RuntimeException) {
            logger.error(e.message, e)
            null
        }
    }

    fun getUserProfileInfoByLastSeq(isApp: Boolean,
                                    encryptedMId: String,
                                    selfMId: Long?,
                                    lastReviewSeq: Long,
                                    limit: Long
    ): UserProfileInfoV4 =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                    .let {
                        validatorUtil.validateMIdOrThrowException(it)

                        val tbUserRecommendStoreList = tbUserRecommendStoreRepository.findByMIdOrderByPriority(it)

                        val newSingle = Schedulers.newSingle("store-single", true)

                        val storeMono = Mono.just(tbUserRecommendStoreList).map { storeList -> getStoreList(storeList) }
                                .doFinally { newSingle.dispose() }.subscribeOn(newSingle)

                        val profileMono =
                                Mono.just(UserProfileParam(isApp, it, selfMId, lastReviewSeq, emptyList(), limit))
                                        .map { param ->
                                            getProfileInfoByLastSeq(param.isApp,
                                                                    param.targetMId == param.selfMId,
                                                                    param.targetMId,
                                                                    param.selfMId ?: -1,
                                                                    param.lastReviewSeq,
                                                                    param.orderOptNos,
                                                                    param.limit)
                                        }.subscribeOn(Schedulers.immediate())

                        return storeMono.zipWith(profileMono)
                                .block()!!.let { tuple ->
                                    tuple.t2.apply {
                                        this.recommendStoreList = tuple.t1
                                    }
                                }
                    }

    fun getUserProfileInfoByLastSeq(isApp: Boolean,
                                    mId: Long,
                                    lastReviewSeq: Long,
                                    orderOptNos: List<BigInteger>,
                                    limit: Long
    ): UserProfileInfoV4 {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUserRecommendStoreList = tbUserRecommendStoreRepository.findByMIdOrderByPriority(mId)

        val newSingle = Schedulers.newSingle("store-single", true)

        val storeMono = Mono.just(tbUserRecommendStoreList).map { storeList -> getStoreList(storeList) }
                .doOnNext { self.delHasNewByMId(mId) }.doFinally { newSingle.dispose() }.subscribeOn(newSingle)

        val profileMono = Mono.just(UserProfileParam(isApp, mId, mId, lastReviewSeq, orderOptNos, limit)).map { param ->
            getProfileInfoByLastSeq(param.isApp,
                                    true,
                                    param.targetMId,
                                    param.selfMId!!,
                                    param.lastReviewSeq,
                                    param.orderOptNos,
                                    param.limit)
        }.subscribeOn(Schedulers.immediate())

        return storeMono.zipWith(profileMono)
                .block()!!.let { tuple ->
                    tuple.t2.apply {
                        this.recommendStoreList = tuple.t1
                    }
                }
    }

    fun getStoreList(tbUserRecommendStoreList: List<TbUserRecommendStore>): List<StoreInfo> {
        return getStoreInfoListByAPI(tbUserRecommendStoreList)?.stores ?: listOf()
    }

    private fun getProfileInfoByLastSeq(isApp: Boolean,
                                        isMine: Boolean,
                                        targetMId: Long,
                                        selfMId: Long,
                                        lastUserReviewSeq: Long,
                                        orderOptNos: List<BigInteger>,
                                        limit: Long
    ): UserProfileInfoV4 {
        val targetUser = userSnsService.getTbUser(targetMId)
        val user = self.getUserV4(true, isMine, targetUser, selfMId)
        val userFollowInfo = self.getUserFollowInfo(targetMId)
        val userMarketingChannelListPure = self.getUserMarketingChannelListPure(targetMId)
        val filterChipList = topicServiceV4.getTopicsForChannel(selfMId)

        var isFollowing: Boolean? = null
        if (!isMine) {
            isFollowing = null != tbUserFollowRepository.findByMIdAndMIdFollow(selfMId, targetUser.mId)
        }

        // 유저 신고
        val isUserReported = (0L < selfMId && !isMine)
                             && (null != tbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn(targetMId,
                                                                                                      selfMId,
                                                                                                      YnFlag.Const.N))

        return UserProfileInfoV4(
                isApp = isApp,
                isMine = isMine,
                user = user,
                reviews = getReviewListByLastReviewSeq(isMine,
                                                       targetMId,
                                                       selfMId,
                                                       user.isProfileAccessible,
                                                       user.isBanned,
                                                       lastUserReviewSeq,
                                                       limit,
                                                       FilterChipType.ALL, "",
                                                       photoReviewOnlyDefault
                ),
                tmpReviews = if (orderOptNos.isEmpty()) emptyList() else getTmpReviewStatus(selfMId, orderOptNos),
                followingCount = userFollowInfo.followingCount,
                followerCount = userFollowInfo.followerCount,
                marketingChannelListPure = userMarketingChannelListPure,
                filterChipList = filterChipList,
                isFollowing = isFollowing,
                isUserReported = isUserReported
        )
    }

    @Cacheable(cacheNames = [RedisCacheConfig.USER_FILTERCHIPS_CACHE_KEY],
               key = "#mId.toString().concat('-').concat(#isMine.toString())")
    fun getFilterChipsByUserReviews(mId: Long, isMine: Boolean): List<FilterChipResponse> {
        return topicServiceV4.getFilterChipsByUserReviews(mId, isMine)
    }

    private fun modifyProfileImageUri(userRequestV4: UserRequestV4, tbUser: TbUser): Boolean {
        var isUpdated = false
        userRequestV4.profileImageUri?.also { profileImageUri ->
            if (tbUser.profileImageUri != profileImageUri) {
                tbUser.profileImageUri = profileImageUri
                isUpdated = true
            }
        }
        return isUpdated
    }

    private fun modifyNickname(userRequestV4: UserRequestV4,
                               tbUser: TbUser,
                               mId: Long,
                               isUpdatedBefore: Boolean
    ): Boolean {
        var isUpdated = isUpdatedBefore
        userRequestV4.nickname?.also {
            validatorUtil.getValidNicknameV4(userRequestV4.nickname, mId).also { validNickname ->
                // 닉네임 사용. 변경
                if (tbUser.nickname != validNickname) {
                    tbUser.nickname = validNickname
                    isUpdated = true
                    tbUser.useNicknameYn = YnFlag.Const.Y
                }
            }
        }
        return isUpdated
    }

    private fun modifyIntroduction(userRequestV4: UserRequestV4, tbUser: TbUser, isUpdatedBefore: Boolean): Boolean {
        var isUpdated = isUpdatedBefore
        userRequestV4.introduction?.also {
            tbUser.introduction = userRequestV4.introduction
            isUpdated = true
        }
        return isUpdated
    }

    @Transactional
    fun modifyUserMarketingChannel(userRequestV4: UserRequestV4, tbUser: TbUser, mId: Long) {
        userRequestV4.userMarketingChannelRequestList?.also {
            userRequestV4.userMarketingChannelRequestList!!.forEach {
                if (it.value.isEmpty()) {
                    throw ReviewHaveNotRequireParameterException()
                }
            }

            // 전체 삭제 및 순서대로 저장
            if (userMarketingChannelLimitCount < userRequestV4.userMarketingChannelRequestList!!.size) {
                throw ReviewExceededLimitCountMarketingChannelException()
            }
            tbUserMarketingChannelRepository.deleteByMId(mId)
            userRequestV4.userMarketingChannelRequestList!!.forEach {
                tbUserMarketingChannelRepository.save(TbUserMarketingChannel(
                        marketingSeq = null,
                        mId = mId,
                        type = it.marketingChannelType.name,
                        url = it.value,
                        priority = it.priority,
                        regDt = Date()))
            }
        }
    }

    @Transactional
    fun modifyUserRecommendStore(userRequestV4: UserRequestV4, tbUser: TbUser, mId: Long) {
        userRequestV4.userRecommendStoreRequestList?.also {
            if (userRecommendStoreLimitCount < userRequestV4.userRecommendStoreRequestList!!.size) {
                throw ReviewExceededLimitCountRecommendStoreException()
            }

            userRequestV4.userRecommendStoreRequestList!!.forEach {

                val keyDecr = cryptoUtils.decryptEtc(it.key)
                if (StoreType.BRAND == it.type) {
                    it.brandStoreSeq = keyDecr.toBigInteger()
                } else if (StoreType.PARTNER == it.type) {
                    it.partnerId = keyDecr
                } else {
                    throw ReviewHaveNotRequireParameterException()
                }
            }

            // 전체 삭제 및 순서대로 저장
            tbUserRecommendStoreRepository.deleteByMId(mId)

            userRequestV4.userRecommendStoreRequestList!!.forEach {
                tbUserRecommendStoreRepository.save(TbUserRecommendStore(
                        recommendSeq = null,
                        mId = mId,
                        brandStoreSeq = it.brandStoreSeq,
                        partnerId = it.partnerId,
                        priority = it.priority,
                        regDt = Date()))
            }
        }
    }

    @Transactional(propagation = Propagation.NEVER)
    fun putUserProfileV4(isApp: Boolean, mId: Long, userRequestV4: UserRequestV4): UserProfileModifyResponseV4 {
        validatorUtil.validateMIdOrThrowException(mId)

        val tbUser = self.getTbUser(mId)
        val originTbUser = tbUser.copy()
        var isUpdated = false

        if (null == userRequestV4.profileImageUri && null == userRequestV4.nickname
            && null == userRequestV4.introduction && null == userRequestV4.userMarketingChannelRequestList
            && null == userRequestV4.userRecommendStoreRequestList) {
            throw ReviewHaveNotRequireParameterException()
        }

        // 프로필 이미지 변경
        isUpdated = modifyProfileImageUri(userRequestV4, tbUser)

        // 닉네임 변경
        isUpdated = modifyNickname(userRequestV4, tbUser, mId, isUpdated)

        // 설명 변경
        isUpdated = modifyIntroduction(userRequestV4, tbUser, isUpdated)

        if (isUpdated) {
            tbUserRepository.save(tbUser.apply {
                chgDt = LocalDate.now().toDate()
            })
        }

        if (YnFlag.isY(tbUser.useNicknameYn)) {
            try {
                validatorUtil.getValidNicknameV4(tbUser.nickname, mId)
            } catch (e: ReviewExistUserNameException) {
                // 동시에 중복된 닉네임 변경을 요청할 경우 늦은 요청을 롤백
                tbUserRepository.save(originTbUser)
                throw e
            }
        }

        self.modifyUserMarketingChannel(userRequestV4, tbUser, mId)
        self.modifyUserRecommendStore(userRequestV4, tbUser, mId)

        return UserProfileModifyResponseV4(getUserV4(isApp, true, tbUser, tbUser.mId))
    }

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

    fun getUserV4(isApp: Boolean, isMine: Boolean, tbUser: TbUser, mId: Long): UserV4 {
        val rankingDate =
                (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())

        val isHiddenProfile = !isMine && YnFlag.isN(tbUser.profileAccessibleYn)

        val isBanned = 0L < mId && !isMine
                       && YnFlag.isY(tbUserBanRepository.findByBannedMIdAndBanMId(tbUser.mId, mId)?.useYn ?: "")

        // 유저 신고
        val isUserReported = (0L < mId && !isMine)
                             && (null != tbUserReportRepository.findByReportedMIdAndReportMIdAndDelYn(tbUser.mId,
                                                                                                      mId,
                                                                                                      YnFlag.Const.N))

        return UserV4(isApp = isApp,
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
        }
    }

    fun getUserProfileImageUrl(mId: Long): String? =
            if (mId > 0) {
                validatorUtil.validateMIdOrThrowException(mId)
                tbUserRepository.findByMId(mId)?.profileImageUri?.let {
                    imageCdnRouteUtil.getCdnProfileImage(it, 0)
                } ?: ""
            } else null

    fun getUserFollow(isApp: Boolean, mId: Long): UserFollowListInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return getUserFollow(isApp, true, mId, mId)
    }

    fun getUserFollow(isApp: Boolean,
                      encryptedMId: String,
                      selfMId: Long?
    ): UserFollowListInfo {
        return ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                .let {
                    validatorUtil.validateMIdOrThrowException(it)

                    getUserFollow(isApp, it == selfMId, it, selfMId ?: -1)
                }
    }

    fun getUserFollow(isApp: Boolean,
                      isMine: Boolean,
                      targetMId: Long,
                      selfMId: Long
    ): UserFollowListInfo {
        val user = self.getUserV4(isApp, isMine, userSnsService.getTbUser(targetMId), selfMId)
        val userFollowInfo = self.getUserFollowInfo(targetMId)
        val rankingDate =
                (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())

        val param = UserFollowParam(
                targetMId = targetMId,
                selfMId = selfMId,
                rankingDate = rankingDate,
                limit = FOLLOWER_LIMIT
        )
        val followingList = userSlaveMapper.selectFollowingList(param)
        val followerList = userSlaveMapper.selectFollowerList(param)

        return UserFollowListInfo(
                isApp = isApp,
                isMine = isMine,
                user = user,
                followingCount = userFollowInfo.followingCount,
                followerCount = userFollowInfo.followerCount,
                followingList = convertSimple(followingList, selfMId),
                followerList = convertSimple(followerList, selfMId)
        )
    }

    fun getUserFollowerList(encryptedLastFollowerSortKey: String,
                            encryptedMId: String,
                            selfMId: Long
    ): UserFollowerResponse {
        return ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                .let {
                    getUserFollowerList(it == selfMId, encryptedLastFollowerSortKey, it)
                }
    }

    fun getUserFollowerList(encryptedLastFollowerSortKey: String,
                            mId: Long
    ): UserFollowerResponse {
        return getUserFollowerList(true, encryptedLastFollowerSortKey, mId)
    }

    fun getUserFollowerList(isMine: Boolean, encryptedLastFollowerSortKey: String, mId: Long): UserFollowerResponse {
        validatorUtil.validateMIdOrThrowException(mId)
        val rankingDate =
                (tbUserRankingRepository.findTopByOrderByRankingDateDesc()?.rankingDate ?: LocalDate.now().toDate())

        val param = UserFollowParam(
                targetMId = mId,
                selfMId = mId,
                rankingDate = rankingDate,
                limit = FOLLOWER_LIMIT + 1,
                lastFollowerSortKey = ReviewCryptoUtil.decrypt(encryptedLastFollowerSortKey).toBigInteger()
        )
        val followerList = userSlaveMapper.selectFollowerList(param)
        if (followerList.size <= FOLLOWER_LIMIT.toInt()) {
            return UserFollowerResponse(convertSimple(followerList, mId), isFollowerLastPage = true, isMine = isMine)
        }
        var returnFollowerList = followerList.toMutableList()
        returnFollowerList.removeAt(followerList.lastIndex)

        return UserFollowerResponse(convertSimple(returnFollowerList.toList(), mId),
                                    isFollowerLastPage = false,
                                    isMine = isMine)
    }

    fun convertSimple(target: List<FollowUser>, selfMId: Long): List<FollowUserInfo> {
        return target.mapIndexed { index, followUser ->
            val isMine = (selfMId == followUser.hiddenMId)
            val isWithdraw = UserStatus.isInActive(followUser.userStatus)
            val isHiddenProfile = !isMine && YnFlag.isN(followUser.profileAccessibleYn)

            val nickname = when {
                isWithdraw -> "*****"
                else       -> followUser.nickname
            }
            val profileImageUri = when {
                isWithdraw -> ""
                else       -> followUser.profileImageUri
            }.let {
                imageCdnRouteUtil.getCdnProfileImage(it, index)
            }

            FollowUserInfo(
                    mIdEnc = ReviewCryptoUtil.encrypt(followUser.hiddenMId),
                    followerSortKeyEnc = when {
                        followUser.followerSortKey == null -> null
                        else                               -> ReviewCryptoUtil.encrypt(followUser.followerSortKey!!)
                    },
                    profileImageUri = profileImageUri,
                    nickname = nickname,
                    isFollowing = followUser.isFollowing,
                    isMine = isMine,
                    isBanned = 0L < followUser.hiddenMId && !isMine
                               && YnFlag.isY(followUser.banUseYn ?: "")
            ).apply {
                if (!isHiddenProfile && (null != followUser.ranking)) {
                    badge.sortedBadge = mutableListOf<SortedBadge>().apply {
                        add(UserRankingBadgeSns(followUser.ranking!!))
                    }
                }
            }
        }
    }

    @Transactional
    fun putUserFollow(isApp: Boolean, encryptedMId: String, selfMId: Long?): DefaultResponse {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()
        validatorUtil.validateMIdOrThrowException(targetMId)
        validatorUtil.validateMIdOrThrowException(selfMId!!)
        validatorUtil.validationUserReport(targetMId, selfMId!!)

        if (targetMId == selfMId) {
            throw ReviewCanNotFollowMyselfException()
        }

        if (userFollowingLimitCount <= tbUserFollowRepository.countFollowingsByMId(selfMId)) {
            throw ReviewCanNotFollowAnymoreException()
        }

        val following = tbUserFollowRepository.findByMIdAndMIdFollow(selfMId, targetMId)
        if (null != following) {
            throw ReviewAlreadyFollowedUserException()
        } else {
            tbUserFollowRepository.insert(
                    TbUserFollow(
                            mId = selfMId,
                            mIdFollow = targetMId,
                            latestRead = UserFollowLatestReadFlag.UNREAD,
                            regDt = Date(),
                            chgDt = Date()))

            applicationEventPublisher.publishEvent(FollowEvent(targetMId, selfMId))
        }

        return DefaultResponse(isSuccess = true)
    }

    @Transactional
    fun putUserUnfollow(isApp: Boolean, encryptedMId: String, selfMId: Long?): DefaultResponse {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()
        validatorUtil.validateMIdOrThrowException(targetMId)
        validatorUtil.validateMIdOrThrowException(selfMId!!)
        validatorUtil.validationUserReport(targetMId, selfMId!!)

        if (targetMId == selfMId) {
            throw ReviewCanNotFollowMyselfException()
        }

        val following = tbUserFollowRepository.findByMIdAndMIdFollow(selfMId, targetMId)

        if (null == following) {
            throw ReviewNotFoundFollowingUserException()
        } else {
            tbUserFollowRepository.delete(following)
        }

        return DefaultResponse(isSuccess = true)
    }

    fun getValidNicknameV4(mId: Long, nickname: String?): DefaultResponse {
        validatorUtil.validateMIdOrThrowException(mId)
        validatorUtil.getValidNicknameV4(URLDecoder.decode(nickname, "UTF-8"), mId)

        return DefaultResponse(isSuccess = true)
    }

    fun getUserInfo(mId: Long): UserInfoResponse {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserInfoResponse(mId = mId)
    }

    @CachePut(cacheNames = [RedisCacheConfig.CHANNEL_HASNEW_CACHE_KEY], key = "#mId")
    fun putHasNewByMId(mId: Long) = true

    @CacheEvict(cacheNames = [RedisCacheConfig.CHANNEL_HASNEW_CACHE_KEY], key = "#mId")
    fun delHasNewByMId(mId: Long) = false

    @Cacheable(cacheNames = [RedisCacheConfig.CHANNEL_HASNEW_CACHE_KEY], key = "#mId", unless = "!#result")
    fun getHasNewByMId(mId: Long) = false

    @Transactional
    fun putUserBanCancel(encryptedMId: String,
                         selfMId: Long?,
                         reviewSeq: BigInteger?,
                         isApp: Boolean
    ): ReviewSaveResponse {
        val targetMId = ReviewCryptoUtil.decrypt(encryptedMId).toLong()

        userSnsService.postUserBan(targetMId, selfMId, YnFlag.Const.N)

        return self.getReviewSaveResponse(reviewSeq, selfMId ?: -1, isApp, false, false, true)
    }

    @Transactional
    fun getReviewSaveResponse(reviewSeq: BigInteger?,
                              mId: Long,
                              isApp: Boolean,
                              isMine: Boolean = false,
                              isChannelMain: Boolean = false,
                              isIncludeOgTagInfo: Boolean? = false
    ) = ReviewSaveResponse(
            isSuccess = true,
            review = if (reviewSeq != null) {
                reviewSlaveMapperKt.searchByReviewSeqV4(reviewSeq)
                        ?.let { review: ReviewV4 ->
                            reviewDtoConverter.convertEntityToDtoV4(
                                    isApp, isMine, isChannelMain, mId, listOf(review), isIncludeOgTagInfo)[0]
                        }
            } else {
                null
            }
    )

    fun getTmpReviewStatus(mId: Long, orderOptNos: List<BigInteger>): List<ReviewStatusOrdersInfo> {
        val maxOrderOptNoSearchCount = 100L

        if (orderOptNos.size > maxOrderOptNoSearchCount) {
            orderOptNos.subList(0, 100)
        }

        return mypageService.getReviewStatus(mId, orderOptNos)
    }
}