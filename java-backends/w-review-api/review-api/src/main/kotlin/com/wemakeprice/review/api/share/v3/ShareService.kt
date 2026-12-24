package com.wemakeprice.review.api.share.v3

import com.wemakeprice.review.api.share.v3.dto.ShareProfileInfo
import com.wemakeprice.review.api.share.v3.dto.ShareReviewInfo
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.ReviewNotFoundReviewException
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.lib.ImageCdnRouteUtil
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.ValidatorUtil
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger

@Transactional(transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
               propagation = Propagation.REQUIRED,
               readOnly = true)
@Service
class ShareService(
        private val tbReviewRepository: TbReviewRepository,
        private val tbReviewAttachFileRepository: TbReviewAttachFileRepository,
        private val userSnsService: UserSnsService,
        private val imageCdnRouteUtil: ImageCdnRouteUtil,
        private val validatorUtil: ValidatorUtil
) {
    fun getShareProfileInfo(encryptedMId: String): ShareProfileInfo =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                    .let { mId ->
                        var isInActiveUser = false

                        try {
                            validatorUtil.validateMIdOrThrowException(mId)
                        } catch (e: ReviewInActiveUserException) {
                            isInActiveUser = true
                        }

                        userSnsService.getTbUser(mId).let { tbUser ->
                            ShareProfileInfo(
                                    ogImage = getProfileImage(isInActiveUser,
                                                              imageCdnRouteUtil.getCdnProfileImage(tbUser.profileImageUri,
                                                                                                   0)),
                                    ogTitle = "${getNickname(isInActiveUser, tbUser.nickname)}의 위메프 채널 홈",
                                    mId = getMId(isInActiveUser, ReviewCryptoUtil.encrypt(mId))
                            ).apply {
                                changeOgImageToDefaultWhenEmpty()
                            }
                        }
                    }

    fun getShareReviewInfo(encryptedMId: String, reviewSeq: BigInteger): ShareReviewInfo =
            ReviewCryptoUtil.decrypt(encryptedMId).toLong()
                    .let { mId ->
                        var isInActiveUser = false

                        try {
                            validatorUtil.validateMIdOrThrowException(mId)
                        } catch (e: ReviewInActiveUserException) {
                            isInActiveUser = true
                        }

                        tbReviewRepository.findByReviewSeqAndReviewMId(reviewSeq, mId)
                        ?: throw ReviewNotFoundReviewException()

                        userSnsService.getTbUser(mId).let { tbUser ->
                            val tbReviewAttachFile =
                                    tbReviewAttachFileRepository.findOneByReviewSeqAndMIdOrderBySortNo(reviewSeq,
                                                                                                       mId)
                            ShareReviewInfo(
                                    ogImage = tbReviewAttachFile?.attachUrl,
                                    ogTitle = "${getNickname(isInActiveUser, tbUser.nickname)}의 위메프 게시물",
                                    mId = getMId(isInActiveUser, ReviewCryptoUtil.encrypt(mId)),
                                    reviewSeq = reviewSeq
                            )
                        }
                    }

    private fun getNickname(isInActiveUser: Boolean, nickname: String): String {
        return if (isInActiveUser) {
            "*****"
        } else {
            nickname
        }
    }

    private fun getProfileImage(isInActiveUser: Boolean, profileImageUri: String): String {
        return if (isInActiveUser) {
            ""
        } else {
            profileImageUri
        }
    }

    private fun getMId(isInActiveUser: Boolean, encryptedMId: String): String {
        return if (isInActiveUser) {
            ""
        } else {
            encryptedMId
        }
    }
}