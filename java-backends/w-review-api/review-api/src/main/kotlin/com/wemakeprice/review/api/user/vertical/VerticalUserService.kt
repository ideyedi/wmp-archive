package com.wemakeprice.review.api.user.vertical

import com.wemakeprice.review.api.user.dto.UserProfileInfo
import com.wemakeprice.review.api.user.dto.UserReviewList
import com.wemakeprice.review.api.user.dto.UserWritableProductList
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.UserDtoConverter
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewOrderShippingInfoRepository
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ImageCdnRouteUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.StringUtil
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.score.user.UserScoreComponent
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.annotation.PostConstruct

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRES_NEW,
        readOnly = true
)
@Service
class VerticalUserService(
        private val applicationContext: ApplicationContext,
        private val userScoreComponent: UserScoreComponent,
        private val tbUserRepository: TbUserRepository,
        private val tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository,
        private val tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val userDtoConverter: UserDtoConverter,
        private val reviewDtoConverter: ReviewDtoConverter,
        private val validatorUtil: ValidatorUtil,
        private val imageCdnRouteUtil: ImageCdnRouteUtil
) {
    private lateinit var self: VerticalUserService

    @PostConstruct
    fun setup() {
        self = applicationContext.getBean(VerticalUserService::class.java)
    }

    fun getUserWritableProductListByLastOrderOptionNo(
            mId: Long,
            lastOrderOptionNo: Long,
            limit: Long,
            reviewChannel: ReviewChannel
    ): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileInfo(
                isMine = true,
                writableReviews = getWritableProductListByLastOrderOptionNo(
                        mId,
                        lastOrderOptionNo,
                        limit,
                        reviewChannel
                )
        )
    }

    private fun getWritableProductListByLastOrderOptionNo(
            mId: Long,
            lastOrderOptionNo: Long,
            limit: Long,
            reviewChannel: ReviewChannel
    ) =
            UserWritableProductList(
                    writableCount = tbViewOrderShippingInfoRepository.countWritableReviewByMIdAndReviewChannel(
                            mId,
                            reviewChannel
                    ),
                    userWritableProducts = tbViewOrderShippingInfoRepository.searchUserWritableProductByLastOrderOptNoAndReviewChannel(
                            mId, lastOrderOptionNo, limit, reviewChannel
                    ).let {
                        userDtoConverter.convertProductEntityToDto(it)
                    }
            )

    fun getUserReviewListByLastReviewSeq(
            mId: Long,
            lastReviewSeq: Long,
            limit: Long,
            reviewChannel: ReviewChannel
    ): UserProfileInfo {
        validatorUtil.validateMIdOrThrowException(mId)

        return UserProfileInfo(
                isMine = true,
                reviews = getReviewListByLastReviewSeq(true, mId, lastReviewSeq, limit, reviewChannel)
        )
    }

    private fun getReviewListByLastReviewSeq(
            isMine: Boolean,
            mId: Long,
            lastReviewSeq: Long,
            limit: Long,
            reviewChannel: ReviewChannel
    ): UserReviewList =
            UserReviewList(
                    reviewCount = tbReviewRepository.countWrittenReviewAndReviewChannel(mId, isMine, reviewChannel),
                    userReviews = tbReviewRepository.searchUserReviewByLastReviewSeqAndReviewChannel(
                            mId, isMine, lastReviewSeq, limit, reviewChannel
                    ).let {
                        reviewDtoConverter.convertEntityToUserReviewDto(isMine, it)
                    }
            )

    /**
     * 프로필에 진입하는 시점에 TbUser 테이블에 정보가 없으면 새로 데이터를 생성.
     * 유저 점수 계산 후, TbViewBasicMemberInfo 테이블에서 유저 아이디 마스킹해서 넣어줌
     */
    @Transactional(
            transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
            propagation = Propagation.REQUIRES_NEW
    )
    fun getTbUser(mId: Long): TbUser = tbUserRepository.findByMId(mId)
                                       ?: userScoreComponent.saveScore(mId)

    @Transactional(
            transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
            propagation = Propagation.REQUIRES_NEW
    )
    fun getTbUsers(mIds: List<Long>): List<TbUser> {
        val oldTbUsers = tbUserRepository.findByMIdIn(mIds)

        val tbUserMIds = oldTbUsers.map { it.mId }
        val tbViewBasicMemberInfoMap = getTbViewBasicMemberInfoMap(tbUserMIds)
        val currentNicknameMap = tbUserMIds.associateWith {
            ReviewCryptoUtil.getMaskingNickname(tbViewBasicMemberInfoMap[it]
                                                ?: throw ReviewNotFoundUserException())
        }

        val updatedTbUsers = oldTbUsers.filter {
            YnFlag.isN(it.useNicknameYn) && YnFlag.isN(it.exposeNameYn) &&
            it.nickname != currentNicknameMap[it.mId]
        }.onEach {
            it.nickname = currentNicknameMap[it.mId].toString()
            it.chgDt = Date()
        }
        tbUserRepository.saveAll(updatedTbUsers)

        val newTbUsers = mIds.minus(tbUserMIds).map {
            userScoreComponent.saveScore(it)
        }

        return oldTbUsers.plus(newTbUsers).apply {
            this.forEachIndexed { index, it ->
                it.profileImageUri = imageCdnRouteUtil.getCdnProfileImage(it.profileImageUri, index)
                it.nickname = StringUtil.checkOverNickName(it.nickname)
            }
        }.sortedBy { it.mId }
    }

    private fun getTbViewBasicMemberInfoMap(mIds: List<Long>): Map<Long, TbViewBasicMemberInfo> =
            tbViewBasicMemberInfoRepository.findByMIdIn(mIds).associateBy { it.mId }
}