package com.wemakeprice.review.api.user.v3

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.nhaarman.mockitokotlin2.doReturn
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.common.constants.RestrictionDivision
import com.wemakeprice.review.common.constants.RestrictionKind
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.core.exception.ReviewAlreadyExistsReportException
import com.wemakeprice.review.core.exception.ReviewRequireLoginException
import com.wemakeprice.review.core.exception.v3.ReviewAlreadyProcessedRequestException
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundBanException
import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.ValidatorUtil
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.fail

class UserSnsServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var wishlistRepository: WishlistRepository

    @Autowired
    private lateinit var tbViewMngRestrictionInfoRepository: TbViewMngRestrictionInfoRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var tbUserReportRepository: TbUserReportRepository

    @Autowired
    private lateinit var userSnsService: UserSnsService

    @MockBean
    private lateinit var validatorUtil: ValidatorUtil

    @Before
    fun before() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        wishlistRepository.deleteAllInBatch()
        tbViewMngRestrictionInfoRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
        tbUserReportRepository.deleteAllInBatch()
    }

    fun givenBaseData(): TbViewOrderShippingInfo {
        // member and user info
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = tbViewBasicMemberInfo.mId
        })

        // prod
        val prodInfo = tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.Expose
        })

        // order
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                    prodNo = prodInfo.prodNo
                    orderMId = tbViewBasicMemberInfo.mId
                })
        return tbViewOrderShippingInfo
    }

    @Test
    fun `mid 유저의 작성한 후기 - 동영상 노출`() {
        val orderInfo = givenBaseData()

        val mId = orderInfo.orderMId
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = orderInfo.orderOptNo
            reviewMId = mId
            prodNo = orderInfo.prodNo
        })

        // 동영상 노출 확인
        val attachUrl = "https://internal.example.com/00/aos_sample.mp4"
        val attachType = AttachType.VOD.name
        val vodDuration = 30

        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.attachUrl = attachUrl
            this.attachType = attachType
            this.vodDuration = vodDuration
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
        })

        doNothing().`when`(validatorUtil).validateMIdOrThrowException(mId)

        userSnsService.getUserReviewSnsListByLastReviewSeq(mId, ReviewCryptoUtil.encrypt(mId), -1, 10).let {
            assertEquals(AttachType.VOD.name, it.reviews!!.userReviews[0].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviews!!.userReviews[0].reviewImages[0].vod?.uri)
            assertEquals("00:30", it.reviews!!.userReviews[0].reviewImages[0].vod?.duration)
            assertEquals(AttachType.IMG.name, it.reviews!!.userReviews[0].reviewImages[1].attachType)
            assertNull(it.reviews!!.userReviews[0].reviewImages[1].vod)
        }

        userSnsService.getUserReviewSnsListByLastReviewSeq(mId, -1, 10).let {
            assertEquals(AttachType.VOD.name, it.reviews!!.userReviews[0].reviewImages[0].attachType)
            assertEquals(attachUrl, it.reviews!!.userReviews[0].reviewImages[0].vod?.uri)
            assertEquals("00:30", it.reviews!!.userReviews[0].reviewImages[0].vod?.duration)
        }
    }

    @Test
    fun `유저 프로필 - 작성한 후기 - 동영상 노출`() {
        val orderInfo = givenBaseData()

        val mId = orderInfo.orderMId
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = orderInfo.orderOptNo
            reviewMId = mId
            prodNo = orderInfo.prodNo
        })

        val vodUrl = "https://internal.example.com/00/aos_sample.mp4"
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = vodUrl
            attachType = AttachType.VOD.name
            vodDuration = 30
        })

        userSnsService.getUserProfileSnsInfoByLastSeq(true, ReviewCryptoUtil.encrypt(mId), mId, -1, 10).let {
            assertEquals(AttachType.VOD.name, it.reviews!!.userReviews[0].reviewImages[0].attachType)
            assertEquals(vodUrl, it.reviews!!.userReviews[0].reviewImages[0].vod?.uri)
            assertEquals("00:30", it.reviews!!.userReviews[0].reviewImages[0].vod?.duration)
        }
        userSnsService.getUserProfileSnsInfoByLastSeq(true, mId, -1, 10).let {
            assertEquals(AttachType.VOD.name, it.reviews!!.userReviews[0].reviewImages[0].attachType)
            assertEquals(vodUrl, it.reviews!!.userReviews[0].reviewImages[0].vod?.uri)
            assertEquals("00:30", it.reviews!!.userReviews[0].reviewImages[0].vod?.duration)
        }
    }

    @Test
    fun `유저 프로필 조회(page) - 찜 여부는 같은 리뷰라도 조회하는 사람의 mId에 따라 다르게 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        wishlistRepository.save(DefaultObjectCreator.getWishlist)

        userSnsService.getUserProfileSnsInfoByPage(false, tbViewBasicMemberInfo.mId, 1, 10).also {
            assertEquals(true, it.reviews?.userReviews?.get(0)?.isWishlist)
        }

        userSnsService.getUserProfileSnsInfoByPage(
                false, ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1, 1, 10
        ).also {
            assertEquals(false, it.reviews?.userReviews?.get(0)?.isWishlist)
        }
    }

    @Test
    fun `유저 리뷰 조회(page) - 찜 여부는 같은 리뷰라도 조회하는 사람의 mId에 따라 다르게 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        wishlistRepository.save(DefaultObjectCreator.getWishlist)

        userSnsService.getUserReviewSnsListByPage(tbViewBasicMemberInfo.mId, 1, 10).also {
            assertEquals(true, it.userReviews?.get(0)?.isWishlist)
        }

        userSnsService.getUserReviewSnsListByPage(ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1L, 1, 10).also {
            assertEquals(false, it.userReviews?.get(0)?.isWishlist)
        }
    }

    @Test
    fun `유저 리뷰 조회(lastSeq) - 찜 여부는 같은 리뷰라도 조회하는 사람의 mId에 따라 다르게 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        wishlistRepository.save(DefaultObjectCreator.getWishlist)

        userSnsService.getUserReviewSnsListByLastReviewSeq(tbViewBasicMemberInfo.mId, -1, 10).reviews!!.also {
            assertEquals(true, it.userReviews?.get(0)?.isWishlist)
        }

        userSnsService.getUserReviewSnsListByLastReviewSeq(1,
                                                           ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId),
                                                           -1,
                                                           10).reviews!!.also {
            assertEquals(false, it.userReviews?.get(0)?.isWishlist)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 찜 여부는 같은 리뷰라도 조회하는 사람의 mId에 따라 다르게 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        wishlistRepository.save(DefaultObjectCreator.getWishlist)

        userSnsService.getUserProfileSnsInfoByLastSeq(true, tbViewBasicMemberInfo.mId, -1, 10).also {
            assertEquals(true, it.reviews?.userReviews?.get(0)?.isWishlist)
        }

        userSnsService.getUserProfileSnsInfoByLastSeq(
                true, ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 1, -1, 10
        ).also {
            assertEquals(false, it.reviews?.userReviews?.get(0)?.isWishlist)
        }
    }

    @Test
    fun `유저 프로필 조회(lastSeq) - 성인 카테고리 상품에 대한 리뷰는 타인이 조회하면 보이지 않아야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo)
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1
        })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        val tbViewOrderShippingInfo =
                tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
        })
        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            dcateCd = 0
        })

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            restrictionDivision = RestrictionDivision.ADULT
            cateCd = 0
        })

        userSnsService.getUserProfileSnsInfoByLastSeq(true, tbViewBasicMemberInfo.mId, -1, 10).also {
            assertEquals(1, it.reviews?.reviewCount)
            assertEquals(1, it.reviews?.userReviews?.size)
        }

        userSnsService.getUserProfileSnsInfoByLastSeq(
                true, ReviewCryptoUtil.encrypt(tbViewBasicMemberInfo.mId), 0, -1, 10
        ).also {
            assertEquals(0, it.reviews?.reviewCount)
            assertEquals(0, it.reviews?.userReviews?.size)
        }
    }

    @Test
    fun `유저 차단, 차단 해제 - 성공`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user1.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        // 유저 user2가 user1 차단
        userSnsService.postUserBan(encUser1MId, user2.mId)

        tbUserBanRepository.findAll().run {
            assertEquals(1, this.size)

            forEach {
                assertEquals(user2.mId, it.banMId)
                assertEquals(user1.mId, it.bannedMId)
                assertEquals(YnFlag.Const.Y, it.useYn)
            }
        }

        // 유저 user2가 user1 차단 해제
        userSnsService.putUserBanCancel(encUser1MId, user2.mId, null, true)

        tbUserBanRepository.findAll().run {
            assertEquals(1, this.size)

            forEach {
                assertEquals(user2.mId, it.banMId)
                assertEquals(user1.mId, it.bannedMId)
                assertEquals(YnFlag.Const.N, it.useYn)
            }
        }
    }

    @Test
    fun `유저 차단, 차단 해제 - 로그인하지 않은 유저 요청 시 ReviewRequireLoginException`() {
        val encUserMId = ReviewCryptoUtil.encrypt(1)

        try {
            userSnsService.postUserBan(encUserMId, null)
        } catch (e: ReviewRequireLoginException) {
            assertEquals(ReviewRequireLoginException::class.java, e::class.java)
            return
        }

        fail("ReviewRequireLoginException 이 발생해야 한다.")
    }

    @Test
    fun `유저 차단, 차단 해제 - 중복 차단 요청 시 ReviewAlreadyProcessedRequestException`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user1.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        // 유저 user2가 user1 차단
        userSnsService.postUserBan(encUser1MId, user2.mId)

        try {
            userSnsService.postUserBan(encUser1MId, user2.mId)
        } catch (e: ReviewAlreadyProcessedRequestException) {
            assertEquals(ReviewAlreadyProcessedRequestException::class.java, e::class.java)
            return
        }

        fail("ReviewAlreadyProcessedRequestException 이 발생해야 한다.")
    }

    @Test
    fun `유저 차단, 차단 해제 - 차단하지 않은 유저 차단해제 요청 시 ReviewNotFoundBanException`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user1.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        // 유저 user2가 user1 차단 해제
        try {
            userSnsService.putUserBanCancel(encUser1MId, user2.mId, null, true)
        } catch (e: ReviewNotFoundBanException) {
            assertEquals(ReviewNotFoundBanException::class.java, e::class.java)
            return
        }

        fail("ReviewNotFoundBanException 이 발생해야 한다.")
    }

    @Test
    fun `getTbUser - tbUser 생성 및 닉네임 변경 체크`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })

        userSnsService.getTbUser(user1.mId)

        tbUserRepository.findAll().run {
            assertEquals(1, this.size)
        }

        tbUserRepository.deleteAllInBatch()

        tbUserRepository.save(
                DefaultObjectCreator.getTbUser.apply {
                    mId = user1.mId
                    exposeNameYn = YnFlag.Const.N
                    useNicknameYn = YnFlag.Const.N
                })

        userSnsService.getTbUser(user1.mId)

        tbUserRepository.findByMId(user1.mId)!!.run {
            assertEquals("mor*****", this!!.nickname)
        }
    }

    @Test
    fun `getUserSns - 닉네임 6자 초과 테스트`() {
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.nickname = "일이삼사오육칠팔구십일이삼사"
        }).also {
            tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                this.mId = it.mId
            })
            userSnsService.getUserSimpleSns(it.mId).also { result ->
                assert(result.userName == "일이삼사오...")
            }
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.nickname = "onetwothree*"
        }).also {
            tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                this.mId = it.mId
            })
            userSnsService.getUserSimpleSns(it.mId).also { result ->
                assert(result.userName == "onetwothree*")
            }
        }

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.nickname = "onetwothree"
        }).also {
            tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                this.mId = it.mId
            })
            userSnsService.getUserSimpleSns(it.mId).also { result ->
                assert(result.userName == "onetwothree")
            }
        }
    }

    @Test
    fun `유저 신고하기`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user2.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        doReturn("신고").`when`(validatorUtil).getReplacedEmoticonString(any())

        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고")).also {
            val result = tbUserReportRepository.findAll().filter { it.reportMId == user1.mId }

            assert(result[0].reportedMId == user2.mId)
            assert(result[0].delYn == YnFlag.Const.N)
        }
    }

    @Test
    fun `유저 신고하기 - 중복시 에러 리턴`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user2.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        doReturn("신고").`when`(validatorUtil).getReplacedEmoticonString(any())

        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고"))

        try {
            userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고"))
        } catch (e: ReviewAlreadyExistsReportException) {
            assertEquals(ReviewAlreadyExistsReportException::class.java, e::class.java)
            return
        }

        fail("ReviewAlreadyExistsReportException 발생 되어야한다.")
    }

    @Test
    fun `유저 신고하기 해제`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user2.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        doReturn("신고").`when`(validatorUtil).getReplacedEmoticonString(any())

        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고"))

        userSnsService.putUserReportCancel(user1.mId, encUser1MId, null, false).also {
            val result = tbUserReportRepository.findAll().filter { it.reportMId == user1.mId }

            assert(result[0].reportedMId == user2.mId)
            assert(result[0].delYn == YnFlag.Const.Y)
        }
    }

    @Test
    fun `유저 신고하기 해제 - 리턴 리뷰 확인`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })

        val encUser1MId = ReviewCryptoUtil.encrypt(user2.mId)

        val tbReview = tbReviewRepository.save(DefaultObjectCreator.getTbReview.apply {
            this.reviewMId = user2.mId
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        doReturn("신고").`when`(validatorUtil).getReplacedEmoticonString(any())

        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고"))

        userSnsService.putUserReportCancel(user1.mId, encUser1MId, tbReview.reviewSeq, false).also {
            val result = tbUserReportRepository.findAll().filter { it.reportMId == user1.mId }

            assert(result[0].reportedMId == user2.mId)
            assert(result[0].delYn == YnFlag.Const.Y)

            assert(it.review!!.reviewSeq == tbReview.reviewSeq)
        }
    }

    @Test
    fun `유저 신고하기 - 해제 - 신고`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })
        val user2 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 2 })
        val encUser1MId = ReviewCryptoUtil.encrypt(user2.mId)

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user2.mId })

        doReturn("신고").`when`(validatorUtil).getReplacedEmoticonString(any())

        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고"))
        userSnsService.putUserReportCancel(user1.mId, encUser1MId, null, false)
        userSnsService.putUserReport(user1.mId, encUser1MId, ReportRequest(Review20ReportType.ABUSE, "신고")).also {
            assert(it.isSuccess)
            val result = tbUserReportRepository.findAll().filter { it.reportMId == user1.mId }

            assert(result[0].reportedMId == user2.mId)
            assert(result[0].delYn == YnFlag.Const.N)
        }
    }

    @Test
    fun `작성가능한 리뷰 목록 - review disp 확인 - n`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderMId = user1.mId
            this.prodNo = 1234.toBigInteger()
            this.orderOptNo = 123.toBigInteger()
            this.orderDt = LocalDate.now().minusMonths(1).toDate()
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = 1234.toBigInteger()
        })

        userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(user1.mId,
                                                                        LocalDate.now().minusMonths(6),
                                                                        LocalDate.now(),
                                                                        -1,
                                                                        10).also {
            assertEquals(true, it.writableReviews!!.userWritableProducts[0].isExposeReview)
        }
    }

    @Test
    fun `작성가능한 리뷰 목록 - review disp 확인 - p`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderMId = user1.mId
            this.prodNo = 1234.toBigInteger()
            this.orderOptNo = 123.toBigInteger()
            this.orderDt = LocalDate.now().minusMonths(1).toDate()
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = 1234.toBigInteger()
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(user1.mId,
                                                                        LocalDate.now().minusMonths(6),
                                                                        LocalDate.now(),
                                                                        -1,
                                                                        10).also {
            assertEquals(false, it.writableReviews!!.userWritableProducts[0].isExposeReview)
        }
    }

    @Test
    fun `작성가능한 리뷰 목록 - review disp 확인 - 카테고리 노출 제한`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderMId = user1.mId
            this.prodNo = 1234.toBigInteger()
            this.orderOptNo = 123.toBigInteger()
            this.orderDt = LocalDate.now().minusMonths(1).toDate()
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = 1234.toBigInteger()
            this.dcateCd = 12
        })

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.restrictionKind = RestrictionKind.DCATE_CD
            this.cateCd = 12
            this.restrictionDivision = RestrictionDivision.REVIEW
            this.useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(user1.mId,
                                                                        LocalDate.now().minusMonths(6),
                                                                        LocalDate.now(),
                                                                        -1,
                                                                        10).also {
            assertEquals(false, it.writableReviews!!.userWritableProducts[0].isExposeReview)
        }
    }

    @Test
    fun `작성가능한 리뷰 목록 - limit 에 따른 count 확`() {
        val user1 =
                tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply { mId = 1 })

        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply { mId = user1.mId })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderMId = user1.mId
            this.prodNo = 1234.toBigInteger()
            this.orderOptNo = 123.toBigInteger()
            this.orderDt = LocalDate.now().minusMonths(1).toDate()
        })

        tbViewOrderShippingInfoRepository.save(DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
            this.orderMId = user1.mId
            this.prodNo = 1234.toBigInteger()
            this.orderOptNo = 1234.toBigInteger()
            this.orderDt = LocalDate.now().minusMonths(1).toDate()
        })

        tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
            this.prodNo = 1234.toBigInteger()
            this.dcateCd = 12
        })

        tbViewMngRestrictionInfoRepository.save(DefaultObjectCreator.getTbViewMngRestrictionInfo.apply {
            this.restrictionKind = RestrictionKind.DCATE_CD
            this.cateCd = 12
            this.restrictionDivision = RestrictionDivision.REVIEW
            this.useYn = ReviewExposeFlag.UnExposeLowerCase
        })

        userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(user1.mId,
                                                                        LocalDate.now().minusMonths(6),
                                                                        LocalDate.now(),
                                                                        -1,
                                                                        10).also {
            assertEquals(2, it.writableReviews!!.writableCount)
            assertEquals(false, it.writableReviews!!.userWritableProducts[0].isExposeReview)
        }

        userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(user1.mId,
                                                                        LocalDate.now().minusMonths(6),
                                                                        LocalDate.now(),
                                                                        -1,
                                                                        1).also {
            assertEquals(1, it.writableReviews!!.writableCount)
            assertEquals(false, it.writableReviews!!.userWritableProducts[0].isExposeReview)
        }
    }
}
