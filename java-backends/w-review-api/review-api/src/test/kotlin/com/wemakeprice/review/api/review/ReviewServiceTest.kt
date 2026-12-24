package com.wemakeprice.review.api.review

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequest
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequestSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRanking
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.dto.ReviewSurveyRequest
import com.wemakeprice.review.api.survey.SurveyTestData
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.ReviewUtil.getRoutedReviewImageUrl
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.*
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewReport
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.plusDays
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.*

class ReviewServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var reviewService: ReviewService

    @Autowired
    private lateinit var productService: ProductService

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewHelpfulRepository: TbReviewHelpfulRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingRepository: TbUserRankingRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    @Autowired
    private lateinit var tbReviewChannelProdInfoRepository: TbReviewChannelProdInfoRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var surveyTestData: SurveyTestData

    private val userAgentType = WmpUserAgentType.PC.name

    @MockBean
    private lateinit var messageService: MessageService

    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewHelpfulRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbReviewChannelProdInfoRepository.deleteAllInBatch()
        tbProdParentMappingRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()

        doNothing().`when`(messageService).sendMessageLike(any())
    }

    private fun givenProd(prodNo: BigInteger, dcateCd: Long, reviewDisp: String = ReviewExposeFlag.Expose) =
            tbViewBasicProdInfoRepository.save(
                    getTbViewBasicProdInfo.apply {
                        this.prodNo = prodNo
                        this.dcateCd = dcateCd
                        this.reviewDisp = reviewDisp
                    }
            )

    private fun setMemberAndUserData(mId: Long) =
            tbViewBasicMemberInfoRepository.save(
                    getTbViewBasicMemberInfo.apply {
                        this.mId = mId
                    }).let {
                tbUserRepository.save(
                        getTbUser.apply {
                            this.mId = it.mId
                        }
                )
                it
            }

    private fun setOrderInfo(mId: Long, prodNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    getTbViewOrderShippingInfo.apply {
                        this.orderMId = mId
                        this.prodNo = prodNo
                    }
            )

    @Category(TestV4::class)
    @Test
    fun `putReviewHelpful - 도움이 돼요 클릭시`() {
        val mId = 123456789L
        var reviewSeq: BigInteger
        val headerMId = 987654321L

        getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
            delYn = YnFlag.Const.N
        }.also { tbReview ->
            tbReviewRepository.save(tbReview)

            reviewSeq = tbReview.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(YnFlag.Const.Y,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
        assertEquals(1L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.1F, tbUserRepository.findByMId(headerMId)!!.feedbackScore, "tbUser.feedbackScore")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(null,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
        assertEquals(0L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.0F, tbUserRepository.findByMId(headerMId)!!.feedbackScore, "tbUser.feedbackScore")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(YnFlag.Const.Y,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
        assertEquals(1L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.1F, tbUserRepository.findByMId(headerMId)!!.feedbackScore, "tbUser.feedbackScore")
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewUnHelpful - 도움이 안돼요 클릭시`() {
        val mId = 123456789L
        var reviewSeq: BigInteger
        val headerMId = 987654321L

        getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
            delYn = YnFlag.Const.N
        }.also { tbReview ->
            tbReviewRepository.save(tbReview)

            reviewSeq = tbReview.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(true, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(YnFlag.Const.N,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(null,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(true, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(YnFlag.Const.N,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewHelpful - 본인 리뷰 도움이 돼요 클릭시`() {
        val mId = 987654321L
        var reviewSeq: BigInteger

        getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
            delYn = YnFlag.Const.N
            helpfulCount = 0
        }.also { tbReview ->
            tbReviewRepository.save(tbReview)

            reviewSeq = tbReview.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(
                YnFlag.Const.Y,
                tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)!!.helpfulYn,
                "helpfulYn"
        )
        assertEquals(1L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.1F, tbUserRepository.findByMId(mId)!!.feedbackScore, "tbUser.feedbackScore")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(
                null,
                tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)!!.helpfulYn,
                "helpfulYn"
        )
        assertEquals(0L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.0F, tbUserRepository.findByMId(mId)!!.feedbackScore, "tbUser.feedbackScore")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "tbReview.helpfulCount")
        assertEquals(
                YnFlag.Const.Y,
                tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)!!.helpfulYn,
                "helpfulYn"
        )
        assertEquals(1L, tbUserRepository.findByMId(mId)!!.helpfulCount, "tbUser.helpfulCount")
        assertEquals(0.1F, tbUserRepository.findByMId(mId)!!.feedbackScore, "tbUser.feedbackScore")
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewHelpful - 도움이 돼요 클릭시 - 노출 제한인 리뷰일 경우 본인여부에 따라 다르게 처리되어야 한다`() {
        val mId = 123456789L
        var reviewSeq: BigInteger
        val headerMId = 987654321L

        getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.N
            delYn = YnFlag.Const.N
            helpfulCount = 0
        }.also { tbReview ->
            tbReviewRepository.save(tbReview)

            reviewSeq = tbReview.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(false, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertNull(tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq),
                   "helpfulYn")

        reviewService.putReviewHelpful(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertEquals(YnFlag.Const.Y,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewHelpful(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertEquals(null,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(mId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewHelpful - putReviewUnHelpful - 도움이 돼요 - 안돼요 클릭시`() {
        val mId = 123456789L
        var reviewSeq: BigInteger
        val headerMId = 987654321L

        getTbReview.apply {
            reviewMId = mId
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
            delYn = YnFlag.Const.N
        }.also { tbReview ->
            tbReviewRepository.save(tbReview)

            reviewSeq = tbReview.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(true, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(YnFlag.Const.N,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertEquals(YnFlag.Const.Y,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertEquals(null,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(true, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(YnFlag.Const.N,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 돼요 클릭
        reviewService.putReviewHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(1, helpfulCount, "helpfulCount")
            assertEquals(true, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.helpfulCount, "helpfulCount")
        assertEquals(YnFlag.Const.Y,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(true, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(1, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(YnFlag.Const.N,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")

        // 도움이 안돼요 클릭
        reviewService.putReviewUnHelpful(headerMId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
            assertEquals(0, helpfulCount, "helpfulCount")
            assertEquals(false, isHelpful, "isHelpfulButtonActive")
            assertEquals(false, isUnhelpful, "isUnhelpfulButtonActive")
        }

        assertEquals(0, tbReviewRepository.findByReviewSeq(reviewSeq)!!.unhelpfulCount, "unhelpfulCount")
        assertEquals(null,
                     tbReviewHelpfulRepository.findByMIdAndReviewSeq(headerMId, reviewSeq)!!.helpfulYn,
                     "helpfulYn")
    }

    @Category(TestV4::class)
    @Test
    fun `postReviewReport - 신고하기 클릭시`() {
        val headerMId = MyPageReviewData.wmpMId
        var reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbReview.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고 클릭
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "신고 카운트")

            forEach {
                assertNotNull(it.reportSeq, "reportSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(ReviewCommonCode.ReviewReportDomainCd.code.toLong(), it.domainCd, "domainCd")
                assertEquals(Review20ReportType.ABUSE.value, it.reportTypeCd, "reportTypeCd")
                assertEquals("신고합니다.", it.reportContent, "reportContent")
                assertEquals(headerMId, it.reportMId, "reportMId")
                assertEquals("hsh**@internal.example.com", it.reportUserId, "reportUserId")
                assertEquals("양*열", it.reportUserName, "reportUserName")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
            }
        }
    }

    @Category(TestV4::class)
    @Test
    fun `postReviewReport - 구매후기 없는 경우 오류`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger = 1234.toBigInteger()
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            // 신고 클릭
            reviewService.postReviewReport(headerMId, reviewSeq, reportRequest)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Category(TestV4::class)
    @Test
    fun `postReviewReport - 이미 신고한 경우 오류`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbReview.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 기 신고된 데이터
        DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = reviewSeq
            this.reportMId = headerMId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewReportRepository.save(it)
        }

        try {
            // 신고 클릭
            reviewService.postReviewReport(headerMId, reviewSeq, reportRequest)
        } catch (e: ReviewAlreadyExistsReportException) {
            return // success
        }

        fail("ReviewAlreadyExistsReportException 이 발생해야 한다.")
    }

    @Category(TestV4::class)
    @Test
    fun `postReviewReport - 신고후 블라인드 대상이 된 경우`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbReview.apply {
            reportCount = 2
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고 클릭
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "신고 카운트")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.Y, it.blindYn, "blindYn")
                assertEquals(3, it.reportCount, "reportCount")
            }
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "신고 카운트")

            forEach {
                assertNotNull(it.reportSeq, "reportSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(ReviewCommonCode.ReviewReportDomainCd.code.toLong(), it.domainCd, "domainCd")
                assertEquals(Review20ReportType.ABUSE.value, it.reportTypeCd, "reportTypeCd")
                assertEquals("신고합니다.", it.reportContent, "reportContent")
                assertEquals(headerMId, it.reportMId, "reportMId")
                assertEquals("yol****", it.reportUserId, "reportUserId")
                assertEquals("양*열", it.reportUserName, "reportUserName")
                assertTrue(YnFlag.isN(it.delYn), "delYn")
            }
        }

        tbReviewViewStatusHistoryRepository.findAll().run {
            assertEquals(1, count(), "구매후기전시상태히스토리 카운트")

            forEach {
                assertNotNull(it.viewStatusHistorySeq, "reportSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(ReviewCommonCode.ReviewViewStatusBlind.code.toLong(), it.viewStatusCd, "viewStatusCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportBlind.code.toLong(), it.actionCd, "actionCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportBlind.display, it.reasonContent, "reasonContent")
                assertEquals("", it.empNo, "empNo")
                assertEquals("", it.empNm, "empNm")
                assertEquals("", it.empEmail, "empEmail")
                assertTrue(YnFlag.isN(it.delYn), "delYn")
            }
        }

        tbReviewProdInfoRepository.findAll().run {
            assertEquals(1, count(), "구매후기 상품 카운트")

            forEach {
                assertEquals(10001875.toBigInteger(), it.prodNo)
                assertEquals(0, it.totalReviewCount, "totalReviewCount")
                assertEquals(0, it.photoCount, "photoCount")
                assertEquals(0, it.totalPoint, "totalPoint")
                assertEquals(0, it.orderTotalPoint, "orderTotalPoint")
                assertEquals(0, it.shipTotalPoint, "shipTotalPoint")
                assertTrue(YnFlag.isN(it.delYn), "delYn")
            }
        }
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewReport - 신고 시, 본인 리뷰일 경우 오류`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbReview.also {
            it.reviewMId = headerMId
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            // 신고 클릭
            reviewService.postReviewReport(headerMId, reviewSeq, reportRequest)
        } catch (e: ReviewUnableToReportHisReviewException) {
            return // success
        }

        fail("ReviewUnableToReportHisReviewException 이 발생해야 한다.")
    }

    @Category(TestV4::class)
    @Test
    fun `putReviewReport - 신고 시, 누적 신고가 3 이상이면 블라인드 처리된다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        getTbReview.apply {
            reportCount = 3
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        mutableListOf<TbReviewReport>().apply {
            (1..3).forEach { i ->
                this.add(DefaultObjectCreator.getTbReviewReport.apply {
                    this.reviewSeq = reviewSeq
                    reportMId = i.toLong()
                })
            }
        }.also {
            tbReviewReportRepository.saveAll(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 누적 신고가 3 이상이므로 블라인드 처리됨
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.Y, it.blindYn, "blindYn")
                assertEquals(4, it.reportCount, "reportCount")
            }
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트 - OK`() {
        val mId = MyPageReviewData.wmpMId
        val defaultReview = getTbReview
        val defaultAttachFile = getTbReviewAttachFile
        val reviewSeq: BigInteger
        var satisfaction = 3
        var reviewContent = "구매후기 업데이트 ? OK"

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = defaultReview.prodNo
        })

        // 구매후기 등록
        defaultReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 구매후기 이미지 등록
        val imageAttachSeq1 = mutableListOf<BigInteger>().apply {
            listOf(
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    },
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    },
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    }
            ).forEach {
                tbReviewAttachFileRepository.save(it)
                add(it.attachSeq!!)
            }
        }

        var reviewRequest = ReviewRequest(satisfaction = satisfaction,
                                          content = reviewContent,
                                          imageAttachSeqList = imageAttachSeq1)

        reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰 개수")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultReview.orderNo, it.orderNo, "orderNo")
                assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
                assertEquals(defaultReview.prodNm, it.prodNm, "prodNm")
                assertEquals(defaultReview.optNo, it.optNo, "optNo")
                assertEquals(defaultReview.orderOptNo, it.orderOptNo, "orderOptNo")
                assertEquals(defaultReview.optTitle, it.optTitle, "optTitle")
                assertEquals(defaultReview.reviewContent, it.reviewContent, "reviewContent")
                assertEquals(reviewContent, it.content, "content")
                assertEquals(mId, it.reviewMId, "reviewMId")
                assertEquals(defaultReview.reviewUserId, it.reviewUserId, "reviewUserId")
                assertEquals(defaultReview.reviewUserName, it.reviewUserName, "reviewUserName")
                assertEquals(defaultReview.companyId, it.companyId, "companyId")
                assertEquals(defaultReview.companyName, it.companyName, "companyName")
                assertEquals(defaultReview.blindYn, it.blindYn, "blindYn")
                assertEquals(defaultReview.exposureYn, it.exposureYn, "exposureYn")
                assertEquals(defaultReview.reportCount, it.reportCount, "reportCount")
                assertEquals(defaultReview.likeCount, it.likeCount, "likeCount")
                assertEquals(0, it.helpfulCount, "helpfulCount")
                assertEquals(0, it.unhelpfulCount, "unhelpfulCount")
                assertEquals(defaultReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
                assertEquals(91.0F, it.score, "score")
                assertEquals(satisfaction * 2, it.totalSatisfaction, "totalSatisfaction")
                assertEquals(satisfaction, it.orderSatisfaction, "orderSatisfaction")
                assertEquals(satisfaction, it.shipSatisfaction, "shipSatisfaction")
                assertEquals(defaultReview.userAgentCd, it.userAgentCd, "userAgentCd")
                assertEquals(3, it.attachCount, "attachCount")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
                assertEquals(defaultReview.serviceCd, it.serviceCd, "serviceCd")
            }
        }

        val imageAttachSeq2 = mutableListOf<BigInteger>()
        tbReviewAttachFileRepository.findAll().run {
            assertEquals(3, count(), "이미지 개수")

            forEachIndexed { index, it ->
                assertNotNull(it.attachSeq, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")

                if (index > 0) {
                    imageAttachSeq2.add(it.attachSeq!!)
                }
            }
        }

        // #2 수정 - 기존 이미지 중 일부 이미지 삭제 케이스
        satisfaction = 5
        reviewContent = "구매후기 #2 수정"
        reviewRequest = ReviewRequest(satisfaction = satisfaction,
                                      content = reviewContent,
                                      imageAttachSeqList = imageAttachSeq2)

        reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰 개수")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultReview.orderNo, it.orderNo, "orderNo")
                assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
                assertEquals(defaultReview.prodNm, it.prodNm, "prodNm")
                assertEquals(defaultReview.optNo, it.optNo, "optNo")
                assertEquals(defaultReview.orderOptNo, it.orderOptNo, "orderOptNo")
                assertEquals(defaultReview.optTitle, it.optTitle, "optTitle")
                assertEquals(defaultReview.reviewContent, it.reviewContent, "reviewContent")
                assertEquals(reviewContent, it.content, "content")
                assertEquals(mId, it.reviewMId, "reviewMId")
                assertEquals(defaultReview.reviewUserId, it.reviewUserId, "reviewUserId")
                assertEquals(defaultReview.reviewUserName, it.reviewUserName, "reviewUserName")
                assertEquals(defaultReview.companyId, it.companyId, "companyId")
                assertEquals(defaultReview.companyName, it.companyName, "companyName")
                assertEquals(defaultReview.blindYn, it.blindYn, "blindYn")
                assertEquals(defaultReview.exposureYn, it.exposureYn, "exposureYn")
                assertEquals(defaultReview.reportCount, it.reportCount, "reportCount")
                assertEquals(defaultReview.likeCount, it.likeCount, "likeCount")
                assertEquals(0, it.helpfulCount, "helpfulCount")
                assertEquals(0, it.unhelpfulCount, "unhelpfulCount")
                assertEquals(defaultReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
                assertEquals(60.7F, it.score, "score")
                assertEquals(satisfaction * 2, it.totalSatisfaction, "totalSatisfaction")
                assertEquals(satisfaction, it.orderSatisfaction, "orderSatisfaction")
                assertEquals(satisfaction, it.shipSatisfaction, "shipSatisfaction")
                assertEquals(defaultReview.userAgentCd, it.userAgentCd, "userAgentCd")
                assertEquals(2, it.attachCount, "attachCount")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
                assertEquals(defaultReview.serviceCd, it.serviceCd, "serviceCd")
            }
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N).run {
            assertEquals(2, count(), "삭제되지 않은 이미지 개수")

            forEach {
                assertTrue(it.attachSeq in imageAttachSeq2, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
            }
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.Y).run {
            assertEquals(1, count(), "삭제된 이미지 개수")

            forEach {
                assertFalse(it.attachSeq in imageAttachSeq2, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.Y, it.delYn, "delYn")
            }
        }

        // #3 수정 - 기존 이미지 + 신규 이미지
        val attachSeq: BigInteger
        getTbReviewAttachFile.apply {
            this.reviewSeq = 0.toBigInteger()
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
            attachSeq = it.attachSeq!!
        }

        val imageAttachSeq3 = listOf(attachSeq, imageAttachSeq2.get(0))
        satisfaction = 5
        reviewContent = "구매후기 #3 수정"
        reviewRequest = ReviewRequest(satisfaction = satisfaction,
                                      content = reviewContent,
                                      imageAttachSeqList = imageAttachSeq3)

        reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰 개수")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultReview.orderNo, it.orderNo, "orderNo")
                assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
                assertEquals(defaultReview.prodNm, it.prodNm, "prodNm")
                assertEquals(defaultReview.optNo, it.optNo, "optNo")
                assertEquals(defaultReview.orderOptNo, it.orderOptNo, "orderOptNo")
                assertEquals(defaultReview.optTitle, it.optTitle, "optTitle")
                assertEquals(defaultReview.reviewContent, it.reviewContent, "reviewContent")
                assertEquals(reviewContent, it.content, "content")
                assertEquals(mId, it.reviewMId, "reviewMId")
                assertEquals(defaultReview.reviewUserId, it.reviewUserId, "reviewUserId")
                assertEquals(defaultReview.reviewUserName, it.reviewUserName, "reviewUserName")
                assertEquals(defaultReview.companyId, it.companyId, "companyId")
                assertEquals(defaultReview.companyName, it.companyName, "companyName")
                assertEquals(defaultReview.blindYn, it.blindYn, "blindYn")
                assertEquals(defaultReview.exposureYn, it.exposureYn, "exposureYn")
                assertEquals(defaultReview.reportCount, it.reportCount, "reportCount")
                assertEquals(defaultReview.likeCount, it.likeCount, "likeCount")
                assertEquals(0, it.helpfulCount, "helpfulCount")
                assertEquals(defaultReview.unhelpfulCount, it.unhelpfulCount, "unhelpfulCount")
                assertEquals(defaultReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
                assertEquals(60.7F, it.score, "score")
                assertEquals(satisfaction * 2, it.totalSatisfaction, "totalSatisfaction")
                assertEquals(satisfaction, it.orderSatisfaction, "orderSatisfaction")
                assertEquals(satisfaction, it.shipSatisfaction, "shipSatisfaction")
                assertEquals(defaultReview.userAgentCd, it.userAgentCd, "userAgentCd")
                assertEquals(2, it.attachCount, "attachCount")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
                assertEquals(defaultReview.serviceCd, it.serviceCd, "serviceCd")
            }
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N).run {
            assertEquals(2, count(), "삭제되지 않은 이미지 개수")

            forEach {
                assertTrue(it.attachSeq in imageAttachSeq3, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
            }
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.Y).run {
            assertEquals(2, count(), "삭제된 이미지 개수")

            forEach {
                assertFalse(it.attachSeq in imageAttachSeq3, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.Y, it.delYn, "delYn")
            }
        }

        // #4 수정 - 모든 이미지 삭제 케이스
        satisfaction = 5
        reviewContent = "구매후기 #4 수정"
        reviewRequest = ReviewRequest(satisfaction = satisfaction,
                                      content = reviewContent,
                                      imageAttachSeqList = listOf())

        reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰 개수")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultReview.orderNo, it.orderNo, "orderNo")
                assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
                assertEquals(defaultReview.prodNm, it.prodNm, "prodNm")
                assertEquals(defaultReview.optNo, it.optNo, "optNo")
                assertEquals(defaultReview.orderOptNo, it.orderOptNo, "orderOptNo")
                assertEquals(defaultReview.optTitle, it.optTitle, "optTitle")
                assertEquals(defaultReview.reviewContent, it.reviewContent, "reviewContent")
                assertEquals(reviewContent, it.content, "content")
                assertEquals(mId, it.reviewMId, "reviewMId")
                assertEquals(defaultReview.reviewUserId, it.reviewUserId, "reviewUserId")
                assertEquals(defaultReview.reviewUserName, it.reviewUserName, "reviewUserName")
                assertEquals(defaultReview.companyId, it.companyId, "companyId")
                assertEquals(defaultReview.companyName, it.companyName, "companyName")
                assertEquals(defaultReview.blindYn, it.blindYn, "blindYn")
                assertEquals(defaultReview.exposureYn, it.exposureYn, "exposureYn")
                assertEquals(defaultReview.reportCount, it.reportCount, "reportCount")
                assertEquals(defaultReview.likeCount, it.likeCount, "likeCount")
                assertEquals(0, it.helpfulCount, "helpfulCount")
                assertEquals(defaultReview.unhelpfulCount, it.unhelpfulCount, "unhelpfulCount")
                assertEquals(defaultReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
                assertEquals(0.7F, it.score, "score")
                assertEquals(satisfaction * 2, it.totalSatisfaction, "totalSatisfaction")
                assertEquals(satisfaction, it.orderSatisfaction, "orderSatisfaction")
                assertEquals(satisfaction, it.shipSatisfaction, "shipSatisfaction")
                assertEquals(defaultReview.userAgentCd, it.userAgentCd, "userAgentCd")
                assertEquals(0, it.attachCount, "attachCount")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
                assertEquals(defaultReview.serviceCd, it.serviceCd, "serviceCd")
            }
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.N).run {
            assertEquals(0, count(), "삭제되지 않은 이미지 개수")
        }

        tbReviewAttachFileRepository.findByReviewSeqAndDelYn(reviewSeq, YnFlag.Const.Y).run {
            assertEquals(4, count(), "삭제된 이미지 개수")

            forEach {
                assertNotNull(it.attachSeq, "attachSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultAttachFile.attachUrl, it.attachUrl, "attachUrl")
                assertEquals(defaultAttachFile.attachSize, it.attachSize, "attachSize")
                assertEquals(defaultAttachFile.attachWidth, it.attachWidth, "attachWidth")
                assertEquals(defaultAttachFile.attachHeight, it.attachHeight, "attachHeight")
                assertEquals(defaultAttachFile.thumbPcUrl, it.thumbPcUrl, "thumbPcUrl")
                assertEquals(defaultAttachFile.thumbPcSize, it.thumbPcSize, "thumbPcSize")
                assertEquals(defaultAttachFile.thumbPcWidth, it.thumbPcWidth, "thumbPcWidth")
                assertEquals(defaultAttachFile.thumbPcHeight, it.thumbPcHeight, "thumbPcHeight")
                assertEquals(defaultAttachFile.thumbMobileUrl, it.thumbMobileUrl, "thumbMobileUrl")
                assertEquals(defaultAttachFile.thumbMobileSize, it.thumbMobileSize, "thumbMobileSize")
                assertEquals(defaultAttachFile.thumbMobileWidth, it.thumbMobileWidth, "thumbMobileWidth")
                assertEquals(defaultAttachFile.thumbMobileHeight, it.thumbMobileHeight, "thumbMobileHeight")
                assertEquals(YnFlag.Const.Y, it.delYn, "delYn")
            }
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트 - 이미지는 후기 등록에 입력된 순서대로 sort_no가 부여되어야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1111.toBigInteger()
            prodNo = 10001875.toBigInteger()
            optNo = 403778341.toBigInteger()
            orderMId = 1345895
        })

        val tbReview = tbReviewRepository.save(getTbReview)

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
        }
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.putReview(1345895, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, getReviewRequest.apply {
            imageAttachSeqList = mutableListOf<BigInteger>().apply {
                add(imageAttachSeqs[4])
                add(imageAttachSeqs[1])
                add(imageAttachSeqs[0])
                add(imageAttachSeqs[2])
                add(imageAttachSeqs[3])
            }
        })!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findByOrderOptNo(tbReview.orderOptNo)!!.reviewSeq!!.also { reviewSeq ->
            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(reviewSeq).also {
                assertEquals(imageAttachSeqs[4], it[4].attachSeq)
                assertEquals(1, it[4].sortNo)
                assertEquals(imageAttachSeqs[1], it[1].attachSeq)
                assertEquals(2, it[1].sortNo)
                assertEquals(imageAttachSeqs[0], it[0].attachSeq)
                assertEquals(3, it[0].sortNo)
                assertEquals(imageAttachSeqs[2], it[2].attachSeq)
                assertEquals(4, it[2].sortNo)
                assertEquals(imageAttachSeqs[3], it[3].attachSeq)
                assertEquals(5, it[3].sortNo)
            }
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트 - 별점만 등록 상품은 내용이 업데이트 되지 않아야 한다`() {
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderNo = 1111.toBigInteger()
            prodNo = 10001875.toBigInteger()
            optNo = 403778341.toBigInteger()
            orderMId = 1345895
        })

        val tbReview = tbReviewRepository.save(getTbReview)

        val imageAttachSeqs = mutableListOf<BigInteger>().apply {
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
            add(tbReviewAttachFileRepository.save(getTbReviewAttachFile).attachSeq!!)
        }
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        reviewService.putReview(1345895, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, getReviewRequest.apply {
            imageAttachSeqList = mutableListOf<BigInteger>().apply {
                add(imageAttachSeqs[4])
                add(imageAttachSeqs[1])
                add(imageAttachSeqs[0])
                add(imageAttachSeqs[2])
                add(imageAttachSeqs[3])
            }
        })!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findByOrderOptNo(tbReview.orderOptNo)!!.also {
            assertEquals(10, it.totalSatisfaction)
            assertEquals(5, it.orderSatisfaction)
            assertEquals(5, it.shipSatisfaction)

            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.reviewContent)
            assertEquals(0, it.attachCount)

            tbReviewAttachFileRepository.findByReviewSeqOrderByAttachSeq(it.reviewSeq!!).also { attachFiles ->
                assertEquals(0, attachFiles.size)
            }
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트 - ReviewNotFoundReviewException #1`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq = 1.toBigInteger()
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트",
                                          imageAttachSeqList = listOf())

        // 구매후기 등록하지 않는다.

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 구매후기 이미지 등록
        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        try {
            reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `putReview - 구매후기 업데이트 - ReviewNotFoundReviewException #2`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트",
                                          imageAttachSeqList = listOf())

        // 구매후기 등록하지만 삭제처리
        getTbReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.Y
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 구매후기 이미지 등록
        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        try {
            reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `putReview - 구매후기 업데이트 - ReviewNotFoundReviewException #3`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트",
                                          imageAttachSeqList = listOf())

        // 구매후기 등록하지만 나의 구매후기가 아닌 경우
        getTbReview.apply {
            reviewMId = 123456789L
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 구매후기 이미지 등록
        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        try {
            reviewService.putReview(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `putReview - 구매후기 업데이트 - 기존 등록된 후기를 업데이트 하면 review_content는 놔두고 content에 등록돼야 한다`() {
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트 1234",
                                          imageAttachSeqList = listOf())

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.putReview(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }

        tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
            assertEquals("구매후기 업데이트 1234", it.content)
            assertEquals("abcdefg12345", it.reviewContent)
        }
    }

    @Test
    fun `deleteReview - 구매후기 삭제 - OK`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val prodNo = 10001875.toBigInteger()

        // 구매후기 등록
        val tbReview = getTbReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
            attachCount = 1
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        val tbReviews = mutableListOf<TbReview>().apply {
            for (i in 1..10) {
                add(tbReviewRepository.save(
                        getTbReview.apply {
                            orderSatisfaction = 2
                            shipSatisfaction = 5
                            totalSatisfaction = 7
                            attachCount = 3
                        }
                ))
            }
        }

        tbReviewRepository.save(tbReviews[0].apply { orderSatisfaction = 1; totalSatisfaction = 6; attachCount = 2 })
        tbReviewRepository.save(tbReviews[1].apply { orderSatisfaction = 1; totalSatisfaction = 6 })
        tbReviewRepository.save(tbReviews[2].apply { orderSatisfaction = 1; totalSatisfaction = 6 })

        // 이미지 등록
        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        getTbReviewProdInfo.apply {
            this.prodNo = prodNo
        }.also {
            tbReviewProdInfoRepository.save(it)
        }

        reviewService.deleteReview(mId, reviewSeq).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findByReviewSeq(reviewSeq)!!.let {
            assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
            assertEquals(tbReview.prodNo, it.prodNo, "prodNo")
            assertEquals(tbReview.prodNm, it.prodNm, "prodNm")
            assertEquals(tbReview.optNo, it.optNo, "optNo")
            assertEquals(tbReview.orderOptNo, it.orderOptNo, "orderOptNo")
            assertEquals(tbReview.optTitle, it.optTitle, "optTitle")
            assertEquals(tbReview.reviewContent, it.reviewContent, "reviewContent")
            assertEquals(mId, it.reviewMId, "reviewMId")
            assertEquals(tbReview.reviewUserId, it.reviewUserId, "reviewUserId")
            assertEquals(tbReview.reviewUserName, it.reviewUserName, "reviewUserName")
            assertEquals(tbReview.companyId, it.companyId, "companyId")
            assertEquals(tbReview.companyName, it.companyName, "companyName")
            assertEquals(tbReview.blindYn, it.blindYn, "blindYn")
            assertEquals(tbReview.exposureYn, it.exposureYn, "exposureYn")
            assertEquals(tbReview.reportCount, it.reportCount, "reportCount")
            assertEquals(tbReview.likeCount, it.likeCount, "likeCount")
            assertEquals(0, it.helpfulCount, "helpfulCount")
            assertEquals(0, it.unhelpfulCount, "unhelpfulCount")
            assertEquals(tbReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
            assertEquals(0.0F, it.score, "score")
            assertEquals(tbReview.totalSatisfaction, it.totalSatisfaction, "totalSatisfaction")
            assertEquals(tbReview.orderSatisfaction, it.orderSatisfaction, "orderSatisfaction")
            assertEquals(tbReview.shipSatisfaction, it.shipSatisfaction, "shipSatisfaction")
            assertEquals(tbReview.userAgentCd, it.userAgentCd, "userAgentCd")
            assertEquals(1, it.attachCount, "attachCount")
            assertTrue(YnFlag.isY(it.delYn), "delYn")
            assertEquals(tbReview.serviceCd, it.serviceCd, "serviceCd")
        }

        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, count(), "구매후기전시상태히스토리 카운트")

            forEach {
                assertNotNull(it.viewStatusHistorySeq, "reportSeq")
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(ReviewCommonCode.ReviewViewStatusDelete.code.toLong(), it.viewStatusCd, "viewStatusCd")
                assertEquals(ReviewCommonCode.ReviewActionCdUserDelete.code.toLong(), it.actionCd, "actionCd")
                assertEquals(ReviewCommonCode.ReviewActionCdUserDelete.display, it.reasonContent, "reasonContent")
                assertEquals("", it.empNo, "empNo")
                assertEquals("", it.empNm, "empNm")
                assertEquals("", it.empEmail, "empEmail")
                assertTrue(YnFlag.isY(it.delYn), "delYn")
            }
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)!!.run {
            assertEquals(prodNo, this.prodNo, "prodNo")
            assertEquals(10, this.totalReviewCount, "totalReviewCount")
            assertEquals(29, this.photoCount, "photoCount")
            assertEquals(67, this.totalPoint, "totalPoint")
            assertEquals(17, this.orderTotalPoint, "orderTotalPoint")
            assertEquals(50, this.shipTotalPoint, "shipTotalPoint")
            assertTrue(YnFlag.isN(this.delYn), "delYn")
        }
    }

    @Test
    fun `deleteReview - 구매후기 삭제 - ReviewNotFoundReviewException #1`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger

        // 구매후기 등록하지만 타인의 구매후기로
        getTbReview.apply {
            reviewMId = 123456789L
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 현재 유저 정보 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            reviewService.deleteReview(mId, reviewSeq)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `deleteReview - 구매후기 삭제 - ReviewNotFoundReviewException #2`() {
        val mId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger

        // 구매후기 등록하지만 삭제된 상태로
        getTbReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.Y
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 현재 유저 정보 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            reviewService.deleteReview(mId, reviewSeq)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `getReviewDetail - 구매후기 상세`() {
        val reviewSeq: BigInteger

        getTbReview.apply {
            reviewMId = MyPageReviewData.wmpMId
            orderNo = MyPageReviewData.orderNo
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderOptNo = MyPageReviewData.orderOptNo
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        getTbUser.apply {
            exposeNameYn = YnFlag.Const.N
            mId = MyPageReviewData.wmpMId
        }.also {
            tbUserRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = MyPageReviewData.prodNo
        })

        getTbViewOrderShippingInfo.apply {
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderNo = MyPageReviewData.orderNo
            orderOptNo = MyPageReviewData.orderOptNo
            orderMId = MyPageReviewData.wmpMId
        }.also {
            tbViewOrderShippingInfoRepository.save(it)
        }

        val requestMId = 2000L
        reviewService.getReviewDetail(requestMId, reviewSeq, true, userAgentType).run {
            assertNull(blindMessage, "blindMessage")
            assertEquals("명에게 도움이 되었습니다.", helpfulMessage, "helpfulMessage")
            // productOption
            assertEquals(tbViewBasicProdInfo.prodNo, productOption.productNo, "productOption.productNo")
            assertEquals("[TEST]출고일미정 상품4", productOption.productName, "productOption.productName")
            assertEquals("옵션명은 이것", productOption.optionName, "productOption.optionName")
            assertEquals(ReviewUtil.getProdImageUrlByProdNo(987654321.toBigInteger(), "_small.jpg"),
                         productOption.thumbnailUri,
                         "productOption.thumbnailUri")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals("양말", review.productName, "review.productName")
            assertEquals("양말 15", review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertFalse(review.isReported, "review.isReported")
            assertFalse(review.isBlind, "review.isBlind")
            assertFalse(review.isMine, "review.isMine")
            assertFalse(review.isHelpful, "review.isHelpful")
            assertFalse(review.isUnhelpful, "review.isUnhelpful")
            assertFalse(review.isWithdraw, "review.isWithdraw")
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), review.profileImageUri, "review.profileImageUri")
            assertEquals(review.satisfaction, 3, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            // review.badge
            assertNull(review.badge.userRanking, "review.badge.userRanking")
            assertNull(review.badge.hasRealName, "review.badge.hasRealName")
            assertEquals(0, review.badge.sortedBadge!!.count(), "review.badge.sortedBadge.count()")
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages[0].uri,
                         "review.reviewImages[0].uri")
            assertEquals(640, review.reviewImages[0].width, "review.reviewImages[0].width")
            assertEquals(358, review.reviewImages[0].height, "review.reviewImages[0].height")
        }

        reviewService.getReviewDetail(requestMId, reviewSeq, false, userAgentType).run {
            assertNull(blindMessage, "blindMessage")
            assertNull(helpfulMessage, "helpfulMessage")
            // productOption
            assertEquals(MyPageReviewData.prodNo, productOption.productNo, "productOption.productNo")
            assertEquals("[TEST]출고일미정 상품4", productOption.productName, "productOption.productName")
            assertEquals("옵션명은 이것", productOption.optionName, "productOption.optionName")
            assertEquals(ReviewUtil.getProdImageUrlByProdNo(987654321.toBigInteger(), "_small.jpg"),
                         productOption.thumbnailUri,
                         "productOption.thumbnailUri")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals("양말", review.productName, "review.productName")
            assertEquals("양말 15", review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertFalse(review.isReported, "review.isReported")
            assertFalse(review.isBlind, "review.isBlind")
            assertFalse(review.isMine, "review.isMine")
            assertFalse(review.isHelpful, "review.isHelpful")
            assertFalse(review.isUnhelpful, "review.isUnhelpful")
            assertFalse(review.isWithdraw, "review.isWithdraw")
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), review.profileImageUri, "review.profileImageUri")
            assertEquals(review.satisfaction, 3, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            // review.badge
            assertNull(review.badge.userRanking, "review.badge.userRanking")
            assertEquals(false, review.badge.hasRealName, "review.badge.hasRealName")
            assertNull(review.badge.sortedBadge, "review.badge.sortedBadge")
            // review.reviewImages
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages.get(0).uri,
                         "review.reviewImages[0].uri")
            assertEquals(640, review.reviewImages.get(0).width, "review.reviewImages[0].width")
            assertEquals(358, review.reviewImages.get(0).height, "review.reviewImages[0].height")
        }
    }

    @Test
    fun `getReviewDetail - 구매후기 상세 - 블라인드 리뷰`() {
        val reviewSeq: BigInteger

        getTbReview.apply {
            reviewMId = MyPageReviewData.wmpMId
            orderNo = MyPageReviewData.orderNo
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderOptNo = MyPageReviewData.orderOptNo
            delYn = YnFlag.Const.N
            blindYn = YnFlag.Const.Y
            exposureYn = YnFlag.Const.Y
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        getTbReviewAttachFile.apply {
            this.reviewSeq = reviewSeq
            attachUrl = "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        getTbUser.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbUserRepository.save(it)
        }

        getTbViewBasicMemberInfo.apply {
            mId = MyPageReviewData.wmpMId
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = MyPageReviewData.prodNo
        })

        getTbViewOrderShippingInfo.apply {
            prodNo = MyPageReviewData.prodNo
            optNo = MyPageReviewData.optNo
            orderNo = MyPageReviewData.orderNo
            orderOptNo = MyPageReviewData.orderOptNo
            orderMId = MyPageReviewData.wmpMId
        }.also {
            tbViewOrderShippingInfoRepository.save(it)
        }

        // 자신의 리뷰를 본다.
        reviewService.getReviewDetail(MyPageReviewData.wmpMId, reviewSeq, true, userAgentType).run {
            assertEquals("이 글은 상품과 무관한 후기로 게시가 중단되었습니다.", blindMessage, "blindMessage")
            assertEquals("명에게 도움이 되었습니다.", helpfulMessage, "helpfulMessage")
            assertEquals(5, badgeViewInfo!!.experienceGroupBadge.count(), "experienceGroupBadge count")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_1.png",
                         badgeViewInfo!!.experienceGroupBadge[0].uri,
                         "experienceGroupBadge[0].uri")
            assertEquals(576L, badgeViewInfo!!.experienceGroupBadge[0].width, "experienceGroupBadge[0].width")
            assertEquals(340L, badgeViewInfo!!.experienceGroupBadge[0].height, "experienceGroupBadge[0].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_2.png",
                         badgeViewInfo!!.experienceGroupBadge[1].uri,
                         "experienceGroupBadge[1].uri")
            assertEquals(576L, badgeViewInfo!!.experienceGroupBadge[1].width, "experienceGroupBadge[1].width")
            assertEquals(330L, badgeViewInfo!!.experienceGroupBadge[1].height, "experienceGroupBadge[1].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_3.png",
                         badgeViewInfo!!.experienceGroupBadge[2].uri,
                         "experienceGroupBadge[2].uri")
            assertEquals(576L, badgeViewInfo!!.experienceGroupBadge[2].width, "experienceGroupBadge[2].width")
            assertEquals(400L, badgeViewInfo!!.experienceGroupBadge[2].height, "experienceGroupBadge[2].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_4.png",
                         badgeViewInfo!!.experienceGroupBadge[3].uri,
                         "experienceGroupBadge[3].uri")
            assertEquals(576L, badgeViewInfo!!.experienceGroupBadge[3].width, "experienceGroupBadge[3].width")
            assertEquals(320L, badgeViewInfo!!.experienceGroupBadge[3].height, "experienceGroupBadge[3].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/experience_guide_app_5.png",
                         badgeViewInfo!!.experienceGroupBadge[4].uri,
                         "experienceGroupBadge[4].uri")
            assertEquals(576L, badgeViewInfo!!.experienceGroupBadge[4].width, "experienceGroupBadge[4].width")
            assertEquals(355L, badgeViewInfo!!.experienceGroupBadge[4].height, "experienceGroupBadge[4].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_1.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[0].uri,
                         "brandnewItemExperienceGroupBadge[0].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[0].width,
                         "brandnewItemExperienceGroupBadge[0].width")
            assertEquals(245L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[0].height,
                         "brandnewItemExperienceGroupBadge[0].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_2.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[1].uri,
                         "brandnewItemExperienceGroupBadge[1].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[1].width,
                         "brandnewItemExperienceGroupBadge[1].width")
            assertEquals(460L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[1].height,
                         "brandnewItemExperienceGroupBadge[1].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_3.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[2].uri,
                         "brandnewItemExperienceGroupBadge[2].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[2].width,
                         "brandnewItemExperienceGroupBadge[2].width")
            assertEquals(270L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[2].height,
                         "brandnewItemExperienceGroupBadge[2].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_4.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[3].uri,
                         "brandnewItemExperienceGroupBadge[3].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[3].width,
                         "brandnewItemExperienceGroupBadge[3].width")
            assertEquals(365L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[3].height,
                         "brandnewItemExperienceGroupBadge[3].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide_app_5.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[4].uri,
                         "brandnewItemExperienceGroupBadge[4].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[4].width,
                         "brandnewItemExperienceGroupBadge[4].width")
            assertEquals(345L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[4].height,
                         "brandnewItemExperienceGroupBadge[4].height")
            assertEquals("http://internal.example.com/images/resources_v2/mobile/app/new_prd_guide1_app_6.png",
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[5].uri,
                         "brandnewItemExperienceGroupBadge[5].uri")
            assertEquals(620L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[5].width,
                         "brandnewItemExperienceGroupBadge[5].width")
            assertEquals(522L,
                         badgeViewInfo!!.brandnewItemExperienceGroupBadge[5].height,
                         "brandnewItemExperienceGroupBadge[5].height")
            assertEquals("<strong>TOP 리뷰어</strong> : 정보성과 신뢰도가 높은 후기들을 작성한 고객들을 대상으로 활동량에 따라 TOP 리뷰어 뱃지가 부여되며 랭킹은 주기적으로 업데이트됩니다.<br/><br/><strong>실명 리뷰어</strong> : 마이페이지 구매후기의 설정 메뉴에서 실명 공개 동의를 한 리뷰어에 한해 뱃지가 부여됩니다. 실명을 사용하면 작성한 후기의 신뢰도를 높일 수 있습니다.",
                         badgeViewInfo!!.realNameBadge,
                         "experienceGroupBadge.realNameBadge")

            // productOption
            assertEquals(tbViewBasicProdInfo.prodNo, productOption.productNo, "productOption.productNo")
            assertEquals("[TEST]출고일미정 상품4", productOption.productName, "productOption.productName")
            assertEquals("옵션명은 이것", productOption.optionName, "productOption.optionName")
            assertEquals(ReviewUtil.getProdImageUrlByProdNo(987654321.toBigInteger(), "_small.jpg"),
                         productOption.thumbnailUri,
                         "productOption.thumbnailUri")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals("양말", review.productName, "review.productName")
            assertEquals("양말 15", review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertFalse(review.isReported, "review.isReported")
            assertTrue(review.isBlind, "review.isBlind")
            assertTrue(review.isMine, "review.isMine")
            assertFalse(review.isHelpful, "review.isHelpful")
            assertFalse(review.isUnhelpful, "review.isUnhelpful")
            assertFalse(review.isWithdraw, "review.isWithdraw")
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), review.profileImageUri, "review.profileImageUri")
            assertEquals(review.satisfaction, 3, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages[0].uri,
                         "uri")
            assertEquals(640L, review.reviewImages[0].width, "width")
            assertEquals(358L, review.reviewImages[0].height, "height")
            // review.badge
            assertNull(review.badge.userRanking, "review.badge.userRanking")
            assertNull(review.badge.hasRealName, "review.badge.hasRealName")
            assertEquals(0, review.badge.sortedBadge!!.count(), "review.badge.sortedBadge.count()")
        }

        reviewService.getReviewDetail(MyPageReviewData.wmpMId, reviewSeq, false, userAgentType).run {
            assertEquals("이 글은 상품과 무관한 후기로 게시가 중단되었습니다.", blindMessage, "blindMessage")
            assertNull(helpfulMessage, "helpfulMessage")
            assertNull(badgeViewInfo, "badgeViewInfo")
            assertTrue(isExposeReview, "isExposeReview")

            // productOption
            assertEquals(MyPageReviewData.prodNo, productOption.productNo, "productOption.productNo")
            assertEquals("[TEST]출고일미정 상품4", productOption.productName, "productOption.productName")
            assertEquals("옵션명은 이것", productOption.optionName, "productOption.optionName")
            assertEquals(ReviewUtil.getProdImageUrlByProdNo(987654321.toBigInteger(), "_small.jpg"),
                         productOption.thumbnailUri,
                         "productOption.thumbnailUri")
            // review
            assertEquals(reviewSeq, review.reviewSeq, "review.reviewSeq")
            assertEquals("양말", review.productName, "review.productName")
            assertEquals("양말 15", review.optionName, "review.optionName")
            assertEquals("테스터", review.userName, "review.userName")
            assertFalse(review.isReported, "review.isReported")
            assertTrue(review.isBlind, "review.isBlind")
            assertTrue(review.isMine, "review.isMine")
            assertFalse(review.isHelpful, "review.isHelpful")
            assertFalse(review.isUnhelpful, "review.isUnhelpful")
            assertFalse(review.isWithdraw, "review.isWithdraw")
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), review.profileImageUri, "review.profileImageUri")
            assertEquals(review.satisfaction, 3, "review.satisfaction")
            assertEquals("2019-11-19 18:52:30".toDate(), review.reviewDate, "review.reviewDate")
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", review.reviewContent, "review.reviewContent")
            assertEquals(1, review.helpfulCount, "review.helpfulCount")
            assertEquals(1, review.reviewImages.count(), "review.reviewImages count")
            assertEquals(getRoutedReviewImageUrl("24/201706/28/k72cvtnzg6f0t8sk.jpeg", 1),
                         review.reviewImages[0].uri,
                         "uri")
            assertEquals(640L, review.reviewImages[0].width, "width")
            assertEquals(358L, review.reviewImages[0].height, "height")
        }

        try {
            // 남의 리뷰를 본다.
            reviewService.getReviewDetail(2000L, reviewSeq, true, userAgentType)
        } catch (e: ReviewNotFoundReviewException) {
            return // success
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `getReviewDetail - 구매후기 상세 - 유저 랭킹은 현재 가장 마지막 랭킹날짜를 기준으로 보여져야 한다`() {
        val mId = 1234L

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            prodNo = tbReview.prodNo
            orderOptNo = tbReview.orderOptNo!!
            orderMId = mId
        })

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

        reviewService.getReviewDetail(0L, tbReview.reviewSeq!!, false, userAgentType).also {
            assertEquals(null, it.review.badge.userRanking)
        }

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            this.mId = mId
            this.ranking = 3
            this.rankingDate = now.plusDays(-1)
        })

        reviewService.getReviewDetail(0L, tbReview.reviewSeq!!, false, userAgentType).also {
            assertEquals("top3", it.review.badge.userRanking)
        }

        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now
        })

        reviewService.getReviewDetail(0L, tbReview.reviewSeq!!, false, userAgentType).also {
            assertEquals("top1", it.review.badge.userRanking)
        }
    }

    @Test
    fun `getReviewDetail - 구매후기 상세 - 탈퇴한 유저의 이름과 프로필은 가려져야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = tbViewBasicMemberInfo.mId
        })

        tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            reviewSeq = tbReview.reviewSeq!!
        })
        tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = tbReview.orderOptNo!!
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 2000L
            userStatus = UserStatus.NORMAL
        })

        reviewService.getReviewDetail(2000L, tbReview.reviewSeq!!, true, userAgentType).also {
            assertEquals(1, it.review.reviewImages.size)
            assertEquals("*****", it.review.userName)
            assertEquals("", it.review.profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.review.reviewContent)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW_DONE
        })

        reviewService.getReviewDetail(2000L, tbReview.reviewSeq!!, true, userAgentType).also {
            assertEquals(1, it.review.reviewImages.size)
            assertEquals("*****", it.review.userName)
            assertEquals("", it.review.profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.review.reviewContent)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.NORMAL
        })

        reviewService.getReviewDetail(2000L, tbReview.reviewSeq!!, true, userAgentType).also {
            assertEquals(1, it.review.reviewImages.size)
            assertEquals("테스터", it.review.userName)
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), it.review.profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.review.reviewContent)
        }
    }

    @Test
    fun `getReviewModify - 구매후기 작성창 - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.getReviewModify(tbUser.mId, tbReview.reviewSeq!!, true, null).also {
            assertEquals("abcdefg12345", it.review.reviewContent)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "리뷰2.0입니다. 레거지 바바이"
        })

        reviewService.getReviewModify(tbUser.mId, tbReview.reviewSeq!!, true, null).also {
            assertEquals("리뷰2.0입니다. 레거지 바바이", it.review.reviewContent)
        }
    }

    @Test
    fun `getReviewDetail - 구매후기 상세 - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.getReviewDetail(tbUser.mId, tbReview.reviewSeq!!, true, userAgentType).also {
            assertEquals("abcdefg12345", it.review.reviewContent)
        }

        tbReviewRepository.save(tbReview.apply {
            content = "리뷰2.0입니다. 레거지 바바이"
        })

        reviewService.getReviewDetail(tbUser.mId, tbReview.reviewSeq!!, true, userAgentType).also {
            assertEquals("리뷰2.0입니다. 레거지 바바이", it.review.reviewContent)
        }
    }

    @Test
    fun `v2_1 - putReviewSurvey - 구매후기 수정 (기존 기능 확인, 서베이 없음) - OK`() {
        // given
        val mId = MyPageReviewData.wmpMId
        val defaultReview = getTbReview
        val reviewSeq: BigInteger
        val satisfaction = 3
        val reviewContent = "구매후기 업데이트 ? OK"

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = defaultReview.prodNo
        })

        // 구매후기 등록
        defaultReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 구매후기 이미지 등록
        val imageAttachSeq1 = mutableListOf<BigInteger>().apply {
            listOf(
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    },
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    },
                    getTbReviewAttachFile.apply {
                        this.reviewSeq = 0.toBigInteger()
                        delYn = YnFlag.Const.N
                    }
            ).forEach {
                tbReviewAttachFileRepository.save(it)
                add(it.attachSeq!!)
            }
        }

        val reviewRequest = getReviewRequestSurveyAnswer.copy(
                satisfaction = satisfaction,
                content = reviewContent,
                imageAttachSeqList = imageAttachSeq1,
                surveyAnswers = null
        )

        reviewService.putReviewSurvey(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)!!.run {
            assertTrue(isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰 개수")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(defaultReview.orderNo, it.orderNo, "orderNo")
                assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
                assertEquals(defaultReview.prodNm, it.prodNm, "prodNm")
                assertEquals(defaultReview.optNo, it.optNo, "optNo")
                assertEquals(defaultReview.orderOptNo, it.orderOptNo, "orderOptNo")
                assertEquals(defaultReview.optTitle, it.optTitle, "optTitle")
                assertEquals(defaultReview.reviewContent, it.reviewContent, "reviewContent")
                assertEquals(reviewContent, it.content, "content")
                assertEquals(mId, it.reviewMId, "reviewMId")
                assertEquals(defaultReview.reviewUserId, it.reviewUserId, "reviewUserId")
                assertEquals(defaultReview.reviewUserName, it.reviewUserName, "reviewUserName")
                assertEquals(defaultReview.companyId, it.companyId, "companyId")
                assertEquals(defaultReview.companyName, it.companyName, "companyName")
                assertEquals(defaultReview.blindYn, it.blindYn, "blindYn")
                assertEquals(defaultReview.exposureYn, it.exposureYn, "exposureYn")
                assertEquals(defaultReview.reportCount, it.reportCount, "reportCount")
                assertEquals(defaultReview.likeCount, it.likeCount, "likeCount")
                assertEquals(0, it.helpfulCount, "helpfulCount")
                assertEquals(0, it.unhelpfulCount, "unhelpfulCount")
                assertEquals(defaultReview.experienceGroupYn, it.experienceGroupYn, "experienceGroupYn")
                assertEquals(91.0F, it.score, "score")
                assertEquals(satisfaction * 2, it.totalSatisfaction, "totalSatisfaction")
                assertEquals(satisfaction, it.orderSatisfaction, "orderSatisfaction")
                assertEquals(satisfaction, it.shipSatisfaction, "shipSatisfaction")
                assertEquals(defaultReview.userAgentCd, it.userAgentCd, "userAgentCd")
                assertEquals(3, it.attachCount, "attachCount")
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
                assertEquals(defaultReview.serviceCd, it.serviceCd, "serviceCd")
            }
        }

        tbReviewProdInfoRepository.findByProdNo(defaultReview.prodNo)?.let {
            assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(3, it.photoCount, "photoCount")
            assertEquals(6, it.totalPoint, "totalPoint")
            assertEquals(3, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(3, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
        tbReviewChannelProdInfoRepository.findByProdNoAndReviewChannel(defaultReview.prodNo,
                                                                       ReviewChannel.Constants.WMP)?.let {
            assertEquals(defaultReview.prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(3, it.photoCount, "photoCount")
            assertEquals(6, it.totalPoint, "totalPoint")
            assertEquals(3, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(3, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
    }

    @Test
    fun `v2_1 - putReviewSurvey - 구매후기 수정 불가 - 질문은 있지만 isExposeReview == false 일때`() {
        // given
        val mId = MyPageReviewData.wmpMId
        val defaultReview = getTbReview
        val reviewSeq: BigInteger
        val dcateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        surveyTestData.setTbSurveyQuestionProductRating().also {
            surveyTestData.setTbSurveyQuestionCategoryMapping(dcateCd, it.questionSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = defaultReview.prodNo
            reviewDisp = ReviewExposeFlag.UnExpose
            this.dcateCd = dcateCd
        })

        // 구매후기 등록
        defaultReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // surveyAnswers is not empty
        var reviewRequest = getReviewRequestSurveyAnswer.copy(
                content = "",
                imageAttachSeqList = listOf()
        )

        try {
            // when
            reviewService.putReviewSurvey(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)
            fail("ReviewCanNotWritableProductException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewCanNotWritableProductException::class.java, e::class.java)
        }

        // surveyAnswers is not null, but empty
        reviewRequest = getReviewRequestSurveyAnswer.copy(
                content = "",
                imageAttachSeqList = listOf(),
                surveyAnswers = listOf()
        )

        try {
            // when
            reviewService.putReviewSurvey(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)
            fail("ReviewSurveyAnswerRequiredException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewSurveyAnswerRequiredException::class.java, e::class.java)
        }
    }

    @Test
    fun `v2_1 - putReviewSurvey - 구매후기 수정 가능 - 질문은 있지만 isExposeReview == false 일때`() {
        // given
        val mId = MyPageReviewData.wmpMId
        val defaultReview = getTbReview
        val reviewSeq: BigInteger
        val dcateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        surveyTestData.setTbSurveyQuestionProductRating().also {
            surveyTestData.setTbSurveyQuestionCategoryMapping(dcateCd, it.questionSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = defaultReview.prodNo
            reviewDisp = ReviewExposeFlag.UnExpose
            this.dcateCd = dcateCd
        })

        // 구매후기 등록
        defaultReview.apply {
            reviewMId = mId
            delYn = YnFlag.Const.N
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        // 구매후기 작성자 등록
        getTbViewBasicMemberInfo.apply {
            this.mId = mId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        val reviewRequest = getReviewRequestSurveyAnswer.copy(
                satisfaction = 1,
                content = "",
                imageAttachSeqList = listOf(),
                surveyAnswers = null
        )

        reviewService.putReviewSurvey(mId, reviewSeq, WmpUserAgentType.Const.MWEB, reviewRequest)

        tbReviewRepository.findByReviewMIdAndDelYn(mId, "N").also {
            assertEquals(1, it.count())
            assertEquals(reviewSeq, it[0].reviewSeq)
            assertEquals(1, it[0].orderSatisfaction)
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트 - review_channel=null 이면 review_channel 다시 셋팅`() {
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트 1234",
                                          imageAttachSeqList = listOf())

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        // review_channel=null && order_type=null 이면 review_channel=WMP
        var tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = 1.toBigInteger()
            orderType = null
        })
        var tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            reviewChannel = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.putReview(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }

        tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
            assertEquals("구매후기 업데이트 1234", it.content)
            assertEquals("abcdefg12345", it.reviewContent)
            assertEquals(ReviewChannel.Constants.WMP, it.reviewChannel)
        }

        // review_channel=null && order_type=unknown 이면 review_channel=unknown
        tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = 2.toBigInteger()
            orderType = "unknown"
        })

        tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            reviewChannel = null
        })
        reviewService.putReview(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }

        tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
            assertEquals("구매후기 업데이트 1234", it.content)
            assertEquals("abcdefg12345", it.reviewContent)
            assertEquals("unknown", it.reviewChannel)
        }
    }

    @Test
    fun `putReviewSurvey - 구매후기 업데이트 - review_channel=null 이면 review_channel 다시 셋팅`() {
        val reviewRequest = ReviewSurveyRequest(satisfaction = 3,
                                                content = "구매후기 업데이트 1234",
                                                imageAttachSeqList = listOf(),
                                                surveyAnswers = null)

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        // review_channel=null && order_type=null 이면 review_channel=WMP
        var tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = 1.toBigInteger()
            orderType = null
        })
        var tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            reviewChannel = null
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })

        reviewService.putReviewSurvey(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }

        tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
            assertEquals("구매후기 업데이트 1234", it.content)
            assertEquals("abcdefg12345", it.reviewContent)
            assertEquals(ReviewChannel.Constants.WMP, it.reviewChannel)
        }

        // review_channel=null && order_type=unknown 이면 review_channel=unknown
        tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            orderOptNo = 2.toBigInteger()
            orderType = null
        })
        tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            reviewChannel = "unknown"
        })

        // review_channel=null && order_type=null 이면 review_channel=WMP
        reviewService.putReviewSurvey(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }

        tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
            assertEquals("구매후기 업데이트 1234", it.content)
            assertEquals("abcdefg12345", it.reviewContent)
            assertEquals("unknown", it.reviewChannel)
        }
    }

    @Test
    fun `putReview - 구매후기 업데이트시 부모상품 포함하여 tbReviewProdInfo가 수정 되어야한다`() {
        val prodNo = 100017825.toBigInteger()
        val parentProdNo = 1000.toBigInteger()
        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트 1234",
                                          imageAttachSeqList = listOf())

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val parentTbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 19000.toBigInteger()
            this.orderOptNo = 12344.toBigInteger()
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = prodNo
        })
        val parentTbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = parentTbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = parentProdNo
            this.attachVodCount = 5
            this.attachCount = 7
            this.totalSatisfaction = 10
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })

        // 부모상품 매핑 추가
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        reviewService.putReview(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }.apply {
                    tbReviewProdInfoRepository.findAll()[0].also {
                        //부모상품 매핑 정보
                        assertEquals(2, it.totalReviewCount)
                        assertEquals(5, it.vodCount)
                        assertEquals(16, it.totalPoint)
                        assertEquals(7, it.photoCount)

                        // 원상품 정보
                        assertEquals(1, it.originTotalReviewCount)
                        assertEquals(0, it.originVodCount)
                        assertEquals(3, it.originOrderTotalPoint)
                        assertEquals(0, it.originPhotoCount)
                    }
                }.apply {
                    tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
                        assertEquals("구매후기 업데이트 1234", it.content)
                        assertEquals("abcdefg12345", it.reviewContent)
                    }
                }
    }

    @Test
    fun `putReview_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트123456789"
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productService.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트123456789",
                        listOf()
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewService.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                ReviewRequest(
                                        4,
                                        "테스트12345678910",
                                        listOf()
                                ), preTrimmedContent).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트12345678910"))
        assert(updatedTbReview.score == 1.2F)
    }

    @Test
    fun `putReview_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productService.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트123456789",
                        listOf()
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewService.putReview(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                ReviewRequest(
                                        4,
                                        "테스트123456789a",
                                        listOf()
                                )).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트123456789a"))
        assert(updatedTbReview.score == 1.4F)
    }

    @Test
    fun `putReviewSns_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트123456789"
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productService.postReviewSurvey(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewSurveyRequest(
                        5,
                        "테스트123456789",
                        listOf(),
                        null
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewService.putReviewSurvey(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                      ReviewSurveyRequest(
                                              4,
                                              "테스트12345678910",
                                              listOf(),
                                              null
                                      ), preTrimmedContent).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트12345678910"))
        assert(updatedTbReview.score == 1.2F)
    }

    @Test
    fun `putReviewSns_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productService.postReviewSurvey(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewSurveyRequest(
                        5,
                        "테스트123456789",
                        listOf(),
                        null
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewService.putReviewSurvey(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                      ReviewSurveyRequest(
                                              4,
                                              "테스트123456789a",
                                              listOf(),
                                              null
                                      )).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트123456789a"))
        assert(updatedTbReview.score == 1.4F)
    }

    @Test
    fun `deleteReview - 구매후기 삭제시 부모 상품 포함하여 tbReviewProdInfo가 수정되어야 한다`() {
        val prodNo = 100017825.toBigInteger()
        val parentProdNo = 1000.toBigInteger()
        val parentProdNo2 = 1000.toBigInteger()

        val reviewRequest = ReviewRequest(satisfaction = 3,
                                          content = "구매후기 업데이트 1234",
                                          imageAttachSeqList = listOf())

        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)
        val tbUser = tbUserRepository.save(getTbUser.apply {
            mId = tbViewBasicMemberInfo.mId
            exposeNameYn = YnFlag.Const.Y
        })

        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo)
        val parentTbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 19000.toBigInteger()
            this.orderOptNo = 12344.toBigInteger()
        })
        val parentTbViewOrderShippingInfo2 = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 190001.toBigInteger()
            this.orderOptNo = 1234.toBigInteger()
        })
        val parentTbViewOrderShippingInfo3 = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            this.orderNo = 190002.toBigInteger()
            this.orderOptNo = 12.toBigInteger()
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = tbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = prodNo
        })
        val parentTbReview = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = parentTbViewOrderShippingInfo.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = parentProdNo
            this.attachVodCount = 5
            this.attachCount = 7
            this.totalSatisfaction = 10
        })
        val parentTbReview2 = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = parentTbViewOrderShippingInfo2.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = parentProdNo2
            this.attachVodCount = 5
            this.attachCount = 7
            this.totalSatisfaction = 10
        })
        val parentTbReview3 = tbReviewRepository.save(getTbReview.apply {
            orderOptNo = parentTbViewOrderShippingInfo3.orderOptNo
            reviewMId = tbViewBasicMemberInfo.mId
            reviewContent = "abcdefg12345"
            content = null
            this.prodNo = parentProdNo2
            this.attachVodCount = 5
            this.attachCount = 7
            this.totalSatisfaction = 10
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo2
        })
        // 부모상품 매핑 추가
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo2
        })


        reviewService.putReview(tbUser.mId, tbReview.reviewSeq!!, WmpUserAgentType.Const.MWEB, reviewRequest)
                .also {
                    assertEquals(true, it!!.isSuccess)
                }.apply {
                    tbReviewProdInfoRepository.findAll()[0].also {
                        //부모상품 매핑 정보
                        assertEquals(4, it.totalReviewCount)
                        assertEquals(15, it.vodCount)
                        assertEquals(36, it.totalPoint)
                        assertEquals(21, it.photoCount)

                        // 원상품 정보
                        assertEquals(1, it.originTotalReviewCount)
                        assertEquals(0, it.originVodCount)
                        assertEquals(3, it.originOrderTotalPoint)
                        assertEquals(0, it.originPhotoCount)
                    }
                }.apply {
                    tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)!!.also {
                        assertEquals("구매후기 업데이트 1234", it.content)
                        assertEquals("abcdefg12345", it.reviewContent)
                    }
                }

        reviewService.deleteReview(tbViewBasicMemberInfo.mId, tbReview.reviewSeq!!).run {
            assertEquals(true, isSuccess, "isSuccess")
        }.apply {
            tbReviewProdInfoRepository.findByProdNo(prodNo).also {
                //부모상품 매핑 정보
                assertEquals(3, it!!.totalReviewCount)
                assertEquals(15, it!!.vodCount)
                assertEquals(30, it!!.totalPoint)
                assertEquals(21, it!!.photoCount)

                // 원상품 정보
                assertEquals(0, it!!.originTotalReviewCount)
                assertEquals(0, it!!.originVodCount)
                assertEquals(0, it!!.originOrderTotalPoint)
                assertEquals(0, it!!.originPhotoCount)
            }
        }
    }
}
