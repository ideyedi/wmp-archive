package com.wemakeprice.review.api.admin

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import org.hamcrest.Matchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.math.BigInteger
import kotlin.test.assertEquals

class AdminControllerReviewModifyTest : ReviewControllerTestAbstract() {
    val urlAdminReviewModify = "/admin/review/modify"
    val y = YnFlag.Const.Y
    val n = YnFlag.Const.N

    // viewStatusCd 전시상태 변경 코드. 0 or null = 변경 없음, 1 = 노출, 2 = 블라인드, 3 = 노출중지
    val viewStatusCdForExpose = "1"
    val viewStatusCdForBlind = "2"
    val viewStatusCdForNoExpose = "3"

    val valueOrigin = "원래 값"
    val valueIncreased = "증감"
    val valueDecreased = "차감"
    val valueUnchanged = "그대로"
    val valueChanged = "변경"

    @Autowired
    lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    lateinit var tbReviewBlindRequestRepository: TbReviewBlindRequestRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    fun feedReview(blindYn: String, exposureYn: String, prodNo: BigInteger): BigInteger {
        val tbReview = DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.attachCount = 2
            it.blindYn = blindYn
            it.exposureYn = exposureYn
        }.also {
            tbReviewRepository.save(it)
        }
        return tbReview.reviewSeq!!
    }

    fun feedBlindRequest(reviewSeq: BigInteger): BigInteger {
        val tbReviewBlindRequest = DefaultObjectCreator.getTbReviewBlindRequest.also {
            it.reviewSeq = reviewSeq
        }.also {
            tbReviewBlindRequestRepository.save(it)
        }
        return tbReviewBlindRequest.blindSeq!!
    }

    fun feedProdInfo1(prodNo: BigInteger) {
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prodNo
            it.totalReviewCount = 1
            it.totalPoint = 5
            it.orderTotalPoint = 3
            it.shipTotalPoint = 2
            it.photoCount = 2

            it.originTotalReviewCount = 1
            it.originOrderTotalPoint = 3
            it.originPhotoCount = 2
        }.also {
            tbReviewProdInfoRepository.save(it)
        }
    }

    fun feedProdInfo2(prodNo: BigInteger) {
        DefaultObjectCreator.getTbReviewProdInfo.also {
            it.prodNo = prodNo
            it.totalReviewCount = 0
            it.totalPoint = 0
            it.orderTotalPoint = 0
            it.shipTotalPoint = 0
            it.photoCount = 0

            it.originTotalReviewCount = 0
            it.originOrderTotalPoint = 0
            it.originPhotoCount = 0
        }.also {
            tbReviewProdInfoRepository.save(it)
        }
    }

    fun feedOtherData(reviewSeq: BigInteger) {
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = reviewSeq
            it.attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = reviewSeq
            it.attachUrl = "https://internal.example.com/review/50/201911/25/6s9l7bieg5dsjkvc.png"
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        DefaultObjectCreator.getTbViewBasicMemberInfo.also {
            it.mId = 1345895
        }.also {
            tbViewBasicMemberInfoRepository.save(it)
        }
    }

    @Before
    override fun setUp() {
        super.setUp()
    }

    @After
    fun tearDown() {
        tbReviewBlindRequestRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
    }

    val originalTotalReviewCount = 1
    val originalOrderTotalPoint = 3
    val originalShipTotalPoint = 2
    val originalTotalPoint = 5
    val originalPhotoCount = 2

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.EMPLOYEE_NUMBER, "10")
        add(AdminHeaderKey.EMPLOYEE_NAME, "테스트이름")
        add(AdminHeaderKey.EMPLOYEE_EMAIL, "test@email")
    }

    val paramNoApprove = mutableMapOf(
            "blindSeq" to "90",
            "blindRequestApprovalYn" to n,
            "blindRequestApprovalReason" to "반려 하면 비정상"
    )

    val paramApprove = mutableMapOf(
            "blindSeq" to "90",
            "blindRequestApprovalYn" to y,
            "blindRequestApprovalReason" to "반려 하면 비정상"
    )

    val paramBlind = mutableMapOf(
            "reviewSeq" to "626",
            "viewStatusCd" to viewStatusCdForBlind,
            "viewStatusReason" to "블라인드 테스트"
    )

    val paramExposure = mutableMapOf(
            "reviewSeq" to "626",
            "viewStatusCd" to viewStatusCdForNoExpose,
            "viewStatusReason" to "블라인드 테스트"
    )

    val paramBlind2Exposure = mutableMapOf(
            "reviewSeq" to "639",
            "viewStatusCd" to viewStatusCdForExpose,
            "viewStatusReason" to "블라인드 to 노출 테스트"
    )

    val paramBlind2ExposureN = mutableMapOf(
            "reviewSeq" to "643",
            "viewStatusCd" to viewStatusCdForNoExpose,
            "viewStatusReason" to "블라인드 to 노출중지 테스트"
    )

    val paramExposureN2Exposure = mutableMapOf(
            "reviewSeq" to "652",
            "viewStatusCd" to viewStatusCdForExpose,
            "viewStatusReason" to "노출중지 to 노출 테스트"
    )

    @Test
    fun `블라인드 요청 반려 시, 블라인드 요청, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(n, y, prodNo)
        val blindSeq = feedBlindRequest(reviewSeq)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueOrigin)
            assertEquals(originalTotalPoint, this.totalPoint, valueOrigin)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueOrigin)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueOrigin)
            assertEquals(originPhotoCount, this.photoCount, valueOrigin)
        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(n, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramNoApprove.also {
                                     it.set("blindSeq",
                                            blindSeq.toString())
                                 })
                                 ))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueUnchanged)
            assertEquals(originalTotalPoint, this.totalPoint, valueUnchanged)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueUnchanged)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueUnchanged)
            assertEquals(originPhotoCount, this.photoCount, valueUnchanged)
        }
        tbReviewBlindRequestRepository.findByBlindSeq(blindSeq).run {
            assertEquals(n, this!!.approvalYn, valueChanged)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(n, this!!.blindYn, valueUnchanged)
            assertEquals(y, this.exposureYn, valueUnchanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }

    }

    @Test
    fun `블라인드 요청 승인 시, 리뷰, 상품 정보, 블라인드 요청, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(n, y, prodNo)
        val blindSeq = feedBlindRequest(reviewSeq)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueOrigin)
            assertEquals(originalTotalPoint, this.totalPoint, valueOrigin)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueOrigin)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueOrigin)
            assertEquals(originPhotoCount, this.photoCount, valueOrigin)

        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(n, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramApprove.also {
                                     it.set("blindSeq",
                                            blindSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount + 1, valueDecreased)
            assertEquals(originalTotalPoint,
                         this.totalPoint + (targetReview!!.orderSatisfaction + targetReview.shipSatisfaction),
                         valueDecreased)
            assertEquals(originalOrderTotalPoint, this.orderTotalPoint + targetReview.orderSatisfaction, valueDecreased)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint + targetReview.shipSatisfaction, valueDecreased)
            assertEquals(originalPhotoCount, this.photoCount + targetReview.attachCount, valueDecreased)
        }
        tbReviewBlindRequestRepository.findByBlindSeq(blindSeq).run {
            assertEquals(y, this!!.approvalYn, valueChanged)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(y, this!!.blindYn, valueChanged)
            assertEquals(y, this.exposureYn, valueUnchanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }
    }

    @Test
    fun `전시상태 노출 to 블라인드 처리 시, 리뷰, 상품 정보, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(n, y, prodNo)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueOrigin)
            assertEquals(originalTotalPoint, this.totalPoint, valueOrigin)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueOrigin)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueOrigin)
            assertEquals(originPhotoCount, this.photoCount, valueOrigin)
        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(n, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramBlind.also {
                                     it.set("reviewSeq",
                                            reviewSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount + 1, valueDecreased)
            assertEquals(originalTotalPoint,
                         this.totalPoint + (targetReview!!.orderSatisfaction + targetReview.shipSatisfaction),
                         valueDecreased)
            assertEquals(originalOrderTotalPoint, this.orderTotalPoint + targetReview.orderSatisfaction, valueDecreased)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint + targetReview.shipSatisfaction, valueDecreased)
            assertEquals(originalPhotoCount, this.photoCount + targetReview.attachCount, valueDecreased)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(y, this!!.blindYn, valueChanged)
            assertEquals(y, this.exposureYn, valueUnchanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }
    }

    @Test
    fun `전시상태 노출 to 노출중지 처리 시, 리뷰, 상품 정보, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(n, y, prodNo)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueOrigin)
            assertEquals(originalTotalPoint, this.totalPoint, valueOrigin)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueOrigin)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueOrigin)
            assertEquals(originPhotoCount, this.photoCount, valueOrigin)
        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(n, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramExposure.also {
                                     it.set("reviewSeq",
                                            reviewSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount + 1, valueDecreased)
            assertEquals(originalTotalPoint,
                         this.totalPoint + (targetReview!!.orderSatisfaction + targetReview.shipSatisfaction),
                         valueDecreased)
            assertEquals(originalOrderTotalPoint, this.orderTotalPoint + targetReview.orderSatisfaction, valueDecreased)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint + targetReview.shipSatisfaction, valueDecreased)
            assertEquals(originalPhotoCount, this.photoCount + targetReview.attachCount, valueDecreased)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(n, this!!.blindYn, valueUnchanged)
            assertEquals(n, this.exposureYn, valueChanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }
    }

    @Test
    fun `전시상태 블라인드 to 노출 처리 시, 리뷰, 상품 정보, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(y, y, prodNo)
        feedProdInfo2(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(0, this!!.totalReviewCount, valueOrigin)
            assertEquals(0, this.totalPoint, valueOrigin)
            assertEquals(0, this.orderTotalPoint, valueOrigin)
            assertEquals(0, this.shipTotalPoint, valueOrigin)
            assertEquals(0, this.photoCount, valueOrigin)
        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(y, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramBlind2Exposure.also {
                                     it.set("reviewSeq",
                                            reviewSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(0, this!!.totalReviewCount - 1, valueIncreased)
            assertEquals(0,
                         this.totalPoint - (targetReview!!.orderSatisfaction + targetReview.shipSatisfaction),
                         valueIncreased)
            assertEquals(0, this.orderTotalPoint - targetReview.orderSatisfaction, valueIncreased)
            assertEquals(0, this.shipTotalPoint - targetReview.shipSatisfaction, valueIncreased)
            assertEquals(0, this.photoCount - targetReview.attachCount, valueIncreased)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(n, this!!.blindYn, valueChanged)
            assertEquals(y, this.exposureYn, valueUnchanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }
    }

    @Test
    fun `전시상태 블라인드 to 노출중지 처리 시, 리뷰, 상품 정보, 전시상태 히스토리가 업데이트 되어야 한다`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(y, y, prodNo)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueOrigin)
            assertEquals(originalTotalPoint, this.totalPoint, valueOrigin)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueOrigin)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueOrigin)
            assertEquals(originPhotoCount, this.photoCount, valueOrigin)
        }
        val targetReview = tbReviewRepository.findByReviewSeq(reviewSeq)
        targetReview.run {
            assertEquals(y, this!!.blindYn, valueOrigin)
            assertEquals(y, this.exposureYn, valueOrigin)
        }

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramBlind2ExposureN.also {
                                     it.set("reviewSeq",
                                            reviewSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.data.result",
                        Matchers.`is`(ResponseCode.SUCCESS.name.toLowerCase())
                ))

        tbReviewProdInfoRepository.findByProdNo(prodNo).run {
            assertEquals(originalTotalReviewCount, this!!.totalReviewCount, valueUnchanged)
            assertEquals(originalTotalPoint, this.totalPoint, valueUnchanged)
            assertEquals(originOrderTotalPoint, this.orderTotalPoint, valueUnchanged)
            assertEquals(originalShipTotalPoint, this.shipTotalPoint, valueUnchanged)
            assertEquals(originPhotoCount, this.photoCount, valueUnchanged)
        }
        tbReviewRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(y, this!!.blindYn, valueUnchanged)
            assertEquals(n, this.exposureYn, valueChanged)
        }
        tbReviewViewStatusHistoryRepository.findByReviewSeq(reviewSeq).run {
            assertEquals(1, this.count().toLong(), "구매후기 전시상태관리 등록")
        }
    }

    @Test
    fun `전시상태 노출중지 to 노출 처리 시, 에러`() {
        val prodNo = 101006545.toBigInteger()
        val reviewSeq = feedReview(y, n, prodNo)
        feedProdInfo1(prodNo)
        feedOtherData(reviewSeq)

        mvc
                .perform(MockMvcRequestBuilders
                                 .post(urlAdminReviewModify)
                                 .contentType(MediaType.APPLICATION_JSON)
                                 .headers(header)
                                 .content(ObjectMapper().writeValueAsString(paramExposureN2Exposure.also {
                                     it.set("reviewSeq",
                                            reviewSeq.toString())
                                 })))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .andExpect(MockMvcResultMatchers.jsonPath(
                        "$.errors[0].detail",
                        Matchers.`is`("노출중지인 구매후기는 변경 불가합니다.")
                ))
    }
}