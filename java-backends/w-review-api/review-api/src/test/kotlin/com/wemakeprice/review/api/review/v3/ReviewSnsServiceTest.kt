package com.wemakeprice.review.api.review.v3

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.review.ReviewService
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20ReportType
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.exception.ReviewInActiveUserException
import com.wemakeprice.review.core.exception.ReviewNotFoundReviewException
import com.wemakeprice.review.core.exception.ReviewNotValidRangeException
import com.wemakeprice.review.core.exception.v3.ReviewAlreadyReportCanceled
import com.wemakeprice.review.core.exception.v3.ReviewNotFoundReport
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewReport
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewCommonCode
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import java.math.BigInteger
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

class ReviewSnsServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var reviewSnsService: ReviewSnsService

    @Autowired
    private lateinit var reviewService: ReviewService

    @Autowired
    private lateinit var productSnsService: ProductSnsService

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewOrderShippingInfoRepository: TbViewOrderShippingInfoRepository

    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    private fun givenProd(prodNo: BigInteger, dcateCd: Long, reviewDisp: String = ReviewExposeFlag.Expose) =
            tbViewBasicProdInfoRepository.save(
                    DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                        this.prodNo = prodNo
                        this.dcateCd = dcateCd
                        this.reviewDisp = reviewDisp
                    }
            )

    private fun setMemberAndUserData(mId: Long) =
            tbViewBasicMemberInfoRepository.save(
                    DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
                        this.mId = mId
                    }).let {
                tbUserRepository.save(
                        DefaultObjectCreator.getTbUser.apply {
                            this.mId = it.mId
                        }
                )
                it
            }

    private fun setOrderInfo(mId: Long, prodNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderMId = mId
                        this.prodNo = prodNo
                    }
            )

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 오 로그인 유저 요청 시 ReviewNotValidRangeException`() {
        val headerMId = -1L
        val reviewSeq: BigInteger = 1234.toBigInteger()

        try {
            reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true)
        } catch (e: ReviewNotValidRangeException) {
            return
        }

        fail("ReviewNotValidRangeException 이 발생해야 한다.")
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 비활성 상태 유저 요청시 ReviewInActiveUserException`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger = 1234.toBigInteger()

        try {
            reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true)
        } catch (e: ReviewInActiveUserException) {
            return
        }

        fail("ReviewInActiveUserException 이 발생해야 한다.")
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 없는 리뷰에 요청시 ReviewNotFoundReviewException`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger = 1234.toBigInteger()

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true)
        } catch (e: ReviewNotFoundReviewException) {
            return
        }

        fail("ReviewNotFoundReviewException 이 발생해야 한다.")
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 신고 내역이 없는 리뷰에 요청시 ReviewNotFoundReport`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger

        DefaultObjectCreator.getTbReview.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "eml@15770814109"
            userName = "양준열"
            email = "fb65f2554e5ceb65764a880feefdf3790bd3f5a158a7e2552d722d73a4fb3851"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        try {
            reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true)
        } catch (e: ReviewNotFoundReport) {
            return
        }

        fail("ReviewNotFoundReport 이 발생해야 한다.")
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 정상 처리`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 1
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        val reviewReport = DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = reviewSeq
            reportMId = 1L
        }.also {
            tbReviewReportRepository.save(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(2, it.reportCount, "reportCount")
            }
        }

        // 해제
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(1, it.reportCount, "reportCount")
            }
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(2, count(), "신고 카운트")

            forEach {
                when (it.reportSeq) {
                    reviewReport.reportSeq -> {
                        assertTrue(YnFlag.isN(it.delYn), "delYn")
                    }
                    else                   -> {
                        assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                        assertTrue(YnFlag.isY(it.delYn), "delYn")
                    }
                }
            }
        }
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 두번 해제 요청시 ReviewAlreadyReportCanceled`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 1
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(2, it.reportCount, "reportCount")
            }
        }

        // 해제
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        // 해제 두번쨰
        try {
            reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true)
        } catch (e: ReviewAlreadyReportCanceled) {
            return
        }

        fail("ReviewAlreadyReportCanceled 이 발생해야 한다.")
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, 신고수가 3(블라인드)인 리뷰를 신고 해제할 경우 non 블라인드 처리된다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 2
        }.also {
            tbReviewRepository.save(it)

            reviewSeq = it.reviewSeq!!
        }

        val reviewReports = mutableListOf<TbReviewReport>().apply {
            (1..2).forEach { i ->
                this.add(DefaultObjectCreator.getTbReviewReport.apply {
                    this.reviewSeq = reviewSeq
                    reportMId = i.toLong()
                })
            }
        }.also {
            tbReviewReportRepository.saveAll(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고 -> 블라인드 됨
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.Y, it.blindYn, "blindYn")
                assertEquals(3, it.reportCount, "reportCount")
            }
        }

        tbReviewViewStatusHistoryRepository.findAll().run {
            assertEquals(1, count(), "구매후기 전시상태 히스토리")

            forEach {
                assertEquals(ReviewCommonCode.ReviewViewStatusBlind.code.toLong(), it.viewStatusCd, "viewStatusCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportBlind.code.toLong(), it.actionCd, "actionCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportBlind.display, it.reasonContent, "reasonContent")
            }
        }
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()

        // 해제
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(2, it.reportCount, "reportCount")
            }
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(3, count(), "신고 카운트")

            forEach {
                when (it.reportSeq) {
                    reviewReports[0].reportSeq,
                    reviewReports[1].reportSeq -> {
                        assertTrue(YnFlag.isN(it.delYn), "delYn")
                    }
                    else                       -> {
                        assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                        assertTrue(YnFlag.isY(it.delYn), "delYn")
                    }
                }
            }
        }

        tbReviewViewStatusHistoryRepository.findAll().run {
            assertEquals(1, count(), "구매후기 전시상태 히스토리")

            forEach {
                assertEquals(ReviewCommonCode.ReviewViewStatusVisible.code.toLong(), it.viewStatusCd, "viewStatusCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportCancelExposure.code.toLong(), it.actionCd, "actionCd")
                assertEquals(ReviewCommonCode.ReviewActionCdReportCancelExposure.display,
                             it.reasonContent,
                             "reasonContent")
            }
        }
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 하기, Non 블라인드 리뷰 신고 해제시 블라인드 대상 갯수가 3이상이어도 블라인드 처리되면 안된다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger

        DefaultObjectCreator.getTbReview.apply {
            reportCount = 4
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        val reviewReports = mutableListOf<TbReviewReport>().apply {
            (1..4).forEach { i ->
                this.add(DefaultObjectCreator.getTbReviewReport.apply {
                    this.reviewSeq = reviewSeq
                    reportMId = i.toLong()
                })
            }
        }.also {
            tbReviewReportRepository.saveAll(it)
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = reviewSeq
            reportMId = headerMId
        }.also {
            tbReviewReportRepository.save(it)
        }

        // 해제, Non 블라인드 상태이기 때문에 블라인드 처리 안됨
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(4, it.reportCount, "reportCount")
            }
        }

        tbReviewReportRepository.findAll().run {
            assertEquals(5, count(), "신고 카운트")

            forEach {
                when (it.reportSeq) {
                    reviewReports[0].reportSeq,
                    reviewReports[1].reportSeq,
                    reviewReports[2].reportSeq,
                    reviewReports[3].reportSeq -> {
                        assertTrue(YnFlag.isN(it.delYn), "delYn")
                    }
                    else                       -> {
                        assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                        assertTrue(YnFlag.isY(it.delYn), "delYn")
                    }
                }
            }
        }
    }

    @Test
    fun `putReviewReportCancel - 신고 해제 두번 반복, 동일 reviewSeq, mId 라면, 신고 데이터는 여전히 1개여야 한다`() {
        val headerMId = MyPageReviewData.wmpMId
        val reviewSeq: BigInteger
        val reportRequest = ReportRequest(reportType = Review20ReportType.ABUSE,
                                          comment = "신고합니다.")

        DefaultObjectCreator.getTbReview.apply {
        }.also {
            tbReviewRepository.save(it)
            reviewSeq = it.reviewSeq!!
        }

        DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = headerMId
            userId = "yololza"
            userName = "양준열"
            userStatus = UserStatus.NORMAL
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }

        // 신고
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(1, it.reportCount, "reportCount")
            }
        }
        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "리뷰 신고")

            forEach {
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
            }
        }

        // 해제
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(0, it.reportCount, "reportCount")
            }
        }
        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "리뷰 신고")

            forEach {
                assertEquals(YnFlag.Const.Y, it.delYn, "delYn")
            }
        }

        // 신고
        reviewService.postReviewReport(headerMId, reviewSeq, reportRequest).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(1, it.reportCount, "reportCount")
            }
        }
        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "리뷰 신고")

            forEach {
                assertEquals(YnFlag.Const.N, it.delYn, "delYn")
            }
        }

        // 해제
        reviewSnsService.putReviewReportCancel(headerMId, reviewSeq, true).run {
            assertEquals(true, isSuccess, "isSuccess")
        }

        tbReviewRepository.findAll().run {
            assertEquals(1, count(), "리뷰")

            forEach {
                assertEquals(reviewSeq, it.reviewSeq, "reviewSeq")
                assertEquals(YnFlag.Const.N, it.blindYn, "blindYn")
                assertEquals(0, it.reportCount, "reportCount")
            }
        }
        tbReviewReportRepository.findAll().run {
            assertEquals(1, count(), "리뷰 신고")

            forEach {
                assertEquals(YnFlag.Const.Y, it.delYn, "delYn")
            }
        }
    }

    @Test
    fun `putReviewSns_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트"
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productSnsService.postReviewSns(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트",
                        listOf()
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewSnsService.putReviewSns(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                      ReviewRequest(
                                              4,
                                              "테스트1",
                                              listOf()
                                      ), true, preTrimmedContent).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트1"))
        assert(updatedTbReview.score == 0.3F)
    }

    @Test
    fun `putReviewSns_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = setMemberAndUserData(100)
        val prod = givenProd(100.toBigInteger(), 5)
        val orderInfo = setOrderInfo(memberInfo.mId, prod.prodNo)

        productSnsService.postReviewSns(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트",
                        listOf()
                )
        )

        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!

        // when
        reviewSnsService.putReviewSns(memberInfo.mId, tbReview.reviewSeq!!, "APP",
                                      ReviewRequest(
                                              4,
                                              "테스트1",
                                              listOf()
                                      ), true).also { assert(it!!.isSuccess) }

        val updatedTbReview = tbReviewRepository.findByReviewSeq(tbReview.reviewSeq!!)

        // then
        assert(updatedTbReview!!.content.equals("테스트1"))
        assert(updatedTbReview.score == 0.4F)
    }
}