package com.wemakeprice.review.api.user

import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRanking
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.DefaultObjectCreator.getUserRequest
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.dto.badge.BadgeActionType
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.plusDays
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import kotlin.test.assertEquals

class UserServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingRepository: TbUserRankingRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var userService: UserService

    @Before
    fun before() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
    }

    @Test
    fun `유저 프로필 조회(page) - 별점만 등록 상품을 타인이 조회하면 리뷰 내용이 비어있어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })

        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals(1, it.reviews!!.reviewCount)
            assertEquals(tbReview.reviewContent, it.reviews!!.userReviews[0].content)
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         it.reviews!!.userReviews[0].reviewImages[0].uri)
        }

        userService.getUserProfileInfoByPage(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1, 1, 1, 10).also {
            assertEquals(1, it.reviews!!.reviewCount)
            assertEquals("", it.reviews!!.userReviews[0].content)
            assertEquals(0, it.reviews!!.userReviews[0].reviewImages.size)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 아직 닉네임을 미설정한 유저는 닉네임이 빈 문자열이어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals("", it.user!!.nickname)
            assertEquals("mor*****", it.user!!.userName)
        }

        userService.getUserProfileInfoByPage(ReviewCryptoUtil.encrypt(1), tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals("", it.user!!.nickname)
            assertEquals("mor*****", it.user!!.userName)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 닉네임을 한번이라도 설정한 유저는 마지막 닉네임이 있어야 한다`() {
        val nick = "닉네임"

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })

        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            nickname = nick
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }

        userService.getUserProfileInfoByPage(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1, 1, 1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 리뷰어 랭킹에 따라 배지 상태가 변경돼야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })
        val tbUserRankingDaily = tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            mId = tbViewBasicMemberInfo.mId
        })

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals(null, it.user!!.badge.hasRealName)
            assertEquals("top1", it.user!!.badge.userRanking)
            assertEquals(null, it.user!!.badge.sortedBadge)
        }

        tbUserRankingDailyRepository.save(tbUserRankingDaily.apply {
            ranking = 40
        })

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals(null, it.user!!.badge.hasRealName)
            assertEquals("top50", it.user!!.badge.userRanking)
            assertEquals(null, it.user!!.badge.sortedBadge)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 유저 랭킹은 현재 가장 마지막 랭킹날짜를 기준으로 보여져야 한다`() {
        val mId = 1234L
        val now = LocalDate.now().toDate()

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
            this.exposeNameYn = YnFlag.Const.Y
        })
        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now.plusDays(-1)
        })
        tbUserRankingDailyRepository.saveAll(listOf(
                getTbUserRankingDaily.apply {
                    this.mId = mId
                    this.ranking = 6
                    this.rankingDate = now.plusDays(-2)
                },
                getTbUserRankingDaily.apply {
                    this.mId = 1L
                    this.ranking = 4
                    this.rankingDate = now.plusDays(-1)
                },
                getTbUserRankingDaily.apply {
                    this.mId = mId
                    this.ranking = 1
                    this.rankingDate = now
                }
        ))

        userService.getUserProfileInfoByPage(mId, 1, 1, 10).also {
            assertEquals(null, it.user!!.badge.userRanking)
            assertEquals("1,000+", it.user!!.userRanking)
        }

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            this.mId = mId
            this.ranking = 3
            this.rankingDate = now.plusDays(-1)
        })

        userService.getUserProfileInfoByPage(mId, 1, 1, 10).also {
            assertEquals("top3", it.user!!.badge.userRanking)
            assertEquals("3", it.user!!.userRanking)
        }

        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now
        })

        userService.getUserProfileInfoByPage(mId, 1, 1, 10).also {
            assertEquals("top1", it.user!!.badge.userRanking)
            assertEquals("1", it.user!!.userRanking)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abc"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals("abc", it.reviews!!.userReviews[0].content)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "abcdefg"
        })

        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals("abcdefg", it.reviews!!.userReviews[0].content)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 별점만 등록 상품을 타인이 조회하면 리뷰 내용이 비어있어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(1, it.reviews!!.reviewCount)
            assertEquals(tbReview.reviewContent, it.reviews!!.userReviews[0].content)
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         it.reviews!!.userReviews[0].reviewImages[0].uri)
        }

        userService.getUserProfileInfoByLastSeq(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), -1, -1, 10).also {
            assertEquals(1, it.reviews!!.reviewCount)
            assertEquals("", it.reviews!!.userReviews[0].content)
            assertEquals(0, it.reviews!!.userReviews[0].reviewImages.size)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 아직 닉네임을 미설정한 유저는 닉네임이 빈 문자열이어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals("", it.user!!.nickname)
            assertEquals("mor*****", it.user!!.userName)
        }

        userService.getUserProfileInfoByLastSeq(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), -1, -1, 10).also {
            assertEquals("", it.user!!.nickname)
            assertEquals("mor*****", it.user!!.userName)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 닉네임을 한번이라도 설정한 유저는 마지막 닉네임이 있어야 한다`() {
        val nick = "닉네임"

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            nickname = nick
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }

        userService.getUserProfileInfoByLastSeq(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), -1, -1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 리뷰어 랭킹에 따라 배지 상태가 변경돼야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })
        val tbUserRankingDaily = tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            mId = tbViewBasicMemberInfo.mId
        })

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(null, it.user!!.badge.hasRealName)
            assertEquals(null, it.user!!.badge.userRanking)
            assertEquals(1, it.user!!.badge.sortedBadge!!.size)
            assertEquals("userRankingBadge", it.user!!.badge.sortedBadge!![0].badgeName)
            assertEquals(BadgeActionType.HTML, it.user!!.badge.sortedBadge!![0].type)
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type1_top1.png",
                         it.user!!.badge.sortedBadge!![0].uri)
            assertEquals(40, it.user!!.badge.sortedBadge!![0].width)
            assertEquals(40, it.user!!.badge.sortedBadge!![0].height)
        }

        tbUserRankingDailyRepository.save(tbUserRankingDaily.apply {
            ranking = 40
        })

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(null, it.user!!.badge.hasRealName)
            assertEquals(null, it.user!!.badge.userRanking)
            assertEquals(1, it.user!!.badge.sortedBadge!!.size)
            assertEquals("userRankingBadge", it.user!!.badge.sortedBadge!![0].badgeName)
            assertEquals(BadgeActionType.HTML, it.user!!.badge.sortedBadge!![0].type)
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type1_top50.png",
                         it.user!!.badge.sortedBadge!![0].uri)
            assertEquals(110, it.user!!.badge.sortedBadge!![0].width)
            assertEquals(36, it.user!!.badge.sortedBadge!![0].height)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abc"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals("abc", it.reviews!!.userReviews[0].content)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "abcdefg"
        })

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals("abcdefg", it.reviews!!.userReviews[0].content)
        }
    }

    @Test
    fun `유저 프로필 업데이트 - 닉네임을 설정하지 않으면 업데이트를 해도 닉네임 설정 여부가 변경되면 안된다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        val userName = "mor*****"
        val profileImage = "https://internal.example.com/profile/new_image.jpg"

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = true
        }).also {
            assertEquals("", it.nickname)
            assertEquals(userName, it.userName)
        }
        assertEquals(YnFlag.Const.N, tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.useNicknameYn)

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            profileImageUri = profileImage
        }).also {
            assertEquals("", it.nickname)
            assertEquals(userName, it.userName)
        }
        assertEquals(YnFlag.Const.N, tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.useNicknameYn)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals("", it.user!!.nickname)
            assertEquals(userName, it.user!!.userName)
            assertEquals(getRoutedProfileImageUrl("new_image.jpg", 1), it.user!!.profileImageUri)
        }
    }

    @Test
    fun `유저 프로필 업데이트 - 닉네임을 설정하면 업데이트를 해도 닉네임 설정 여부가 변경되면 안된다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        val nick = "닉네임"

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = false
            nickname = nick
        }).also {
            assertEquals(nick, it.nickname)
            assertEquals(nick, it.userName)
        }
        assertEquals(YnFlag.Const.Y, tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.useNicknameYn)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = true
        }).also {
            assertEquals(nick, it.nickname)
            assertEquals(nick, it.userName)
        }
        assertEquals(YnFlag.Const.Y, tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.useNicknameYn)

        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals(nick, it.user!!.nickname)
            assertEquals(nick, it.user!!.userName)
        }
    }

    @Ignore
    @Test
    fun `유저 프로필 업데이트 - 실명 사용 여부에 따라 리뷰어 점수가 반영돼야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        val userName = "유일호"
        val nick = "닉네임"

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = false
            nickname = nick
        }).also {
            assertEquals(nick, it.nickname)
            assertEquals(nick, it.userName)
        }

        tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.also {
            assertEquals(0F, it.feedbackScore)
            assertEquals(0F, it.reviewScore)
            assertEquals(0F, it.totalScore)
        }

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = true
        }).also {
            assertEquals(nick, it.nickname)
            assertEquals(userName, it.userName)
        }

        tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.also {
            assertEquals(0F, it.feedbackScore)
            assertEquals(0F, it.reviewScore)
            assertEquals(0F, it.totalScore)
        }

        userService.putUserProfile(true, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = false
            nickname = nick
        }).also {
            assertEquals(nick, it.nickname)
            assertEquals(nick, it.userName)
        }

        tbUserRepository.findByMId(tbViewBasicMemberInfo.mId)!!.also {
            assertEquals(0F, it.feedbackScore)
            assertEquals(0F, it.reviewScore)
            assertEquals(0F, it.totalScore)
        }
    }

    @Test
    fun `유저 리뷰 조회(page) - 별점만 등록 상품을 타인이 조회하면 리뷰 내용이 비어있어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        userService.getUserReviewListByPage(tbViewBasicMemberInfo.mId, 1, 10).also {
            assertEquals(1, it.reviewCount)
            assertEquals(tbReview.reviewContent, it.userReviews[0].content)
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         it.userReviews[0].reviewImages[0].uri)
        }

        userService.getUserReviewListByPage(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1, 10).also {
            assertEquals(1, it.reviewCount)
            assertEquals("", it.userReviews[0].content)
            assertEquals(0, it.userReviews[0].reviewImages.size)
        }
    }

    @Test
    fun `유저 리뷰 조회(page) - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abc"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserReviewListByPage(tbViewBasicMemberInfo.mId, 1, 10).also {
            assertEquals("abc", it.userReviews[0].content)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "abcdefg"
        })

        userService.getUserReviewListByPage(tbViewBasicMemberInfo.mId, 1, 10).also {
            assertEquals("abcdefg", it.userReviews[0].content)
        }
    }

    @Test
    fun `유저 리뷰 조회(lastSeq) - 별점만 등록 상품을 타인이 조회하면 리뷰 내용이 비어있어야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        userService.getUserReviewListByLastReviewSeq(tbViewBasicMemberInfo.mId, -1, 10).reviews!!.also {
            assertEquals(1, it.reviewCount)
            assertEquals(tbReview.reviewContent, it.userReviews[0].content)
            assertEquals(ReviewUtil.getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         it.userReviews[0].reviewImages[0].uri)
        }

        userService.getUserReviewListByLastReviewSeq(1,
                                                     ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                                                     -1,
                                                     10).reviews!!.also {
            assertEquals(1, it.reviewCount)
            assertEquals("", it.userReviews[0].content)
            assertEquals(0, it.userReviews[0].reviewImages.size)
        }
    }

    @Test
    fun `유저 리뷰 조회(lastSeq) - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abc"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo)

        userService.getUserReviewListByLastReviewSeq(tbViewBasicMemberInfo.mId, -1, 10).reviews!!.also {
            assertEquals("abc", it.userReviews[0].content)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "abcdefg"
        })

        userService.getUserReviewListByLastReviewSeq(1,
                                                     ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                                                     -1,
                                                     10).reviews!!.also {
            assertEquals("abcdefg", it.userReviews[0].content)
        }
    }

    @Test
    fun `유저 프로필 조회 시 실명 제거 PC, MWEB, APP`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        userService.putUserProfile(false, tbViewBasicMemberInfo.mId, getUserRequest.apply {
            isExposeName = true
        })

        // PC, MWEB
        userService.getUserProfileInfoByPage(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                                             tbViewBasicMemberInfo.mId,
                                             1,
                                             1,
                                             10).also {
            assertEquals("mor*****", it.user!!.userName)
        }
        userService.getUserProfileInfoByPage(tbViewBasicMemberInfo.mId, 1, 1, 10).also {
            assertEquals("mor*****", it.user!!.userName)
        }

        // APP
        userService.getUserProfileInfoByLastSeq(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), -1, -1, 10).also {
            assertEquals("mor*****", it.user!!.userName)
        }
        userService.getUserProfileInfoByLastSeq(tbViewBasicMemberInfo.mId, -1, -1, 10).also {
            assertEquals("mor*****", it.user!!.userName)
        }
    }
}
