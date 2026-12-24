package com.wemakeprice.review.api.admin

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewViewStatusHistory
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.abstracts.checkData
import com.wemakeprice.review.api.mobile.controller.MyPageReviewData
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.ReviewReportType
import com.wemakeprice.review.dto.model.ReviewFileInfoDto
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

class AdminControllerTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbReviewViewStatusHistoryRepository: TbReviewViewStatusHistoryRepository

    @Autowired
    lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbTopicReviewRepository: TbTopicReviewRepository

    @Autowired
    private lateinit var tbCategoryRepository: TbCategoryRepository

    @Autowired
    private lateinit var tbViewCategoryGroupLargeRepository: TbViewCategoryGroupLargeRepository

    @Autowired
    private lateinit var tbViewCategoryDivideRepository: TbViewCategoryDivideRepository

    @Before
    fun resetApiMock() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewViewStatusHistoryRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
    }

    val prodNo = 10000033.toBigInteger()

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.EMPLOYEE_NUMBER, "10")
        add(AdminHeaderKey.EMPLOYEE_NAME, "테스트이름")
        add(AdminHeaderKey.EMPLOYEE_EMAIL, "test@email")
    }

    private fun setDefaultData(ynFlag: YnFlag): TbReview {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 1345895
            nickname = "테스터"
        })
        val tbReview = DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.blindYn = ynFlag.code
            it.reviewMId = tbUser.mId
        }.also {
            tbReviewRepository.save(it)
        }
        val tbTopic = tbTopicRepository.save(DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
            topicName = "토픽1"
        })
        val tbTopic2 = tbTopicRepository.save(DefaultObjectCreator.getTbTopic.apply {
            priority = 1
            useYn = YnFlag.Const.N
            topicName = "토픽2"
        })
        tbTopicReviewRepository.save(DefaultObjectCreator.getTbTopicReview.apply {
            topicSeq = tbTopic.topicSeq!!
            reviewSeq = tbReview.reviewSeq!!
        })
        tbTopicReviewRepository.save(DefaultObjectCreator.getTbTopicReview.apply {
            topicSeq = tbTopic2.topicSeq!!
            reviewSeq = tbReview.reviewSeq!!
        })

        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory).also {
            tbViewCategoryGroupLargeRepository.save(DefaultObjectCreator.getTbViewCategoryGroupLarge.apply {
                this.gcateCd = it.gcateCd
            }).also {
                val tbViewCategoryDivide =
                        tbViewCategoryDivideRepository.save(DefaultObjectCreator.getTbViewCategoryDivide.apply {
                            this.dcateCd = dcateCd
                            this.lcateCd = it.lcateCd
                        })

                tbViewBasicProdInfoRepository.save(DefaultObjectCreator.getTbViewBasicProdInfo.apply {
                    dcateCd = tbViewCategoryDivide.dcateCd
                    prodNo = tbReview.prodNo
                })
            }
        }

        return tbReview
    }

    @Test
    fun `reviewSnsInfo blind 된 리뷰`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })
        val tbReview = setDefaultData(YnFlag.Y)
        getTbReviewViewStatusHistory.also {
            it.reviewSeq = tbReview.reviewSeq!!
        }.also {
            tbReviewViewStatusHistoryRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/detail/{reviewSeq}",
                                               tbReview.reviewSeq))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewSeq",
                                                          Matchers.`is`(tbReview.reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.orderNo", Matchers.`is`(tbReview.orderNo.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodNo", Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodNm", Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.optNo", Matchers.`is`(403778341)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.orderOptNo",
                                                          Matchers.`is`(tbReview.orderOptNo!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewMId", Matchers.`is`(1345895)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewUserId", Matchers.`is`("hip*********")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewUserName", Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.companyId", Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.companyName", Matchers.`is`("다이소")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.totalSatisfaction", Matchers.`is`(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.totalSatisfactionPoint", Matchers.`is`(3.0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.orderSatisfaction", Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.shipSatisfaction", Matchers.`is`(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.likeCount", Matchers.`is`(10)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.helpfulCount", Matchers.`is`(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.isFavorited", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodOnecutImageUrl",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/3/003/10000033/10000033_large.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodOnecutImageWidth", Matchers.`is`(368)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodOnecutImageHeight", Matchers.`is`(368)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodAppOnecutImageUrl",
                                                          Matchers.`is`("https://internal.example.com/wmp-product/3/003/10000033/10000033_wide.jpg")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodAppOnecutImageWidth", Matchers.`is`(460)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.prodAppOnecutImageHeight", Matchers.`is`(236)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.regDate", Matchers.`is`("2019.11.19 18:52")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.modifyDate", Matchers.`is`("2019.11.19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.snsShareTimestamp", Matchers.`is`(1574189550000)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.isAdultProd", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewFileInfoDtoList",
                                                          Matchers.`is`(listOf<ReviewFileInfoDto>())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[0].code", Matchers.`is`(100501)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[0].linkUri",
                                                          Matchers.`is`("http://internal.example.com/redirect")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[0].method", Matchers.`is`("GET")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[0].title", Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[1].code", Matchers.`is`(100502)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[1].linkUri",
                                                          Matchers.`is`("http://internal.example.com/v1/m/api/{reviewSeq}/like")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[1].method", Matchers.`is`("POST")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.actionLinkList[1].title", Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.useSnsShare", Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.isMine", Matchers.`is`(false)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.delYn", Matchers.`is`(YnFlag.Const.N)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.blindReason.blindTitle", Matchers.`is`("게시중단 사유")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.blindReason.reasonContent",
                                                          Matchers.`is`("5회 신고 블라인드")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.blindReason.regDate",
                                                          Matchers.`is`("2017.07.11 18:27")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.exposureYn", Matchers.`is`(YnFlag.Const.Y)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewDispYn",
                                                          Matchers.`is`(ReviewExposeFlag.Expose)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.snsShareEnabled", Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.modificationEnabled", Matchers.`is`(true)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.likeCountEnabled", Matchers.`is`(true)))
    }

    @Test
    fun `reviewSnsInfo blind 되지 않은 리뷰`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })
        val tbReview = setDefaultData(YnFlag.N)
        getTbReviewViewStatusHistory.also {
            it.reviewSeq = tbReview.reviewSeq!!
        }.also {
            tbReviewViewStatusHistoryRepository.save(it)
        }

        val tbReviewAttachFile1 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 1
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        val tbReviewAttachFile2 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 2
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/detail/{reviewSeq}",
                                               tbReview.reviewSeq))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("orderNo", tbReview.orderNo.toInt())
                .checkData("prodNo", 10000033)
                .checkData("prodNm", "양말")
                .checkData("optNo", 403778341)
                .checkData("orderOptNo", tbReview.orderOptNo!!.toInt())
                .checkData("reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewMId", 1345895)
                .checkData("reviewUserId", "hip*********")
                .checkData("reviewUserName", "박*필")
                .checkData("companyId", "daiso123")
                .checkData("companyName", "다이소")
                .checkData("totalSatisfaction", 6)
                .checkData("totalSatisfactionPoint", 3.0)
                .checkData("orderSatisfaction", 3)
                .checkData("shipSatisfaction", 2)
                .checkData("likeCount", 10)
                .checkData("helpfulCount", 1)
                .checkData("isFavorited", false)
                .checkData("prodOnecutImageUrl",
                           "https://internal.example.com/wmp-product/3/003/10000033/10000033_large.jpg")
                .checkData("prodOnecutImageWidth", 368)
                .checkData("prodOnecutImageHeight", 368)
                .checkData("prodAppOnecutImageUrl",
                           "https://internal.example.com/wmp-product/3/003/10000033/10000033_wide.jpg")
                .checkData("prodAppOnecutImageWidth", 460)
                .checkData("prodAppOnecutImageHeight", 236)
                .checkData("regDate", "2019.11.19 18:52")
                .checkData("modifyDate", "2019.11.19 18:52:30")
                .checkData("snsShareTimestamp", 1574189550000)
                .checkData("isAdultProd", false)
                .checkData("reviewFileInfoDtoList[0].attachSeq", tbReviewAttachFile1.attachSeq!!.toInt())
                .checkData("reviewFileInfoDtoList[0].imageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewFileInfoDtoList[0].pcThumbImageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")
                .checkData("reviewFileInfoDtoList[0].pcThumbImageWidth", 180)
                .checkData("reviewFileInfoDtoList[0].pcThumbImageHeight", 180)
                .checkData("reviewFileInfoDtoList[1].attachSeq", tbReviewAttachFile2.attachSeq!!.toInt())
                .checkData("reviewFileInfoDtoList[1].imageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewFileInfoDtoList[1].pcThumbImageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")
                .checkData("reviewFileInfoDtoList[1].pcThumbImageWidth", 180)
                .checkData("reviewFileInfoDtoList[1].pcThumbImageHeight", 180)
                .checkData("actionLinkList[0].code", 100501)
                .checkData("actionLinkList[0].linkUri", "http://internal.example.com/redirect")
                .checkData("actionLinkList[0].method", "GET")
                .checkData("actionLinkList[0].title", "")
                .checkData("actionLinkList[1].code", 100502)
                .checkData("actionLinkList[1].linkUri", "http://internal.example.com/v1/m/api/{reviewSeq}/like")
                .checkData("actionLinkList[1].method", "POST")
                .checkData("actionLinkList[1].title", "")
                .checkData("useSnsShare", true)
                .checkData("isMine", false)
                .checkData("delYn", YnFlag.Const.N)
                .checkData("exposureYn", YnFlag.Const.Y)
                .checkData("reviewDispYn", ReviewExposeFlag.Expose)
                .checkData("snsShareEnabled", true)
                .checkData("modificationEnabled", true)
                .checkData("likeCountEnabled", true)
    }

    @Test
    fun `reviewSnsInfo blind 되지 않은 리뷰, content 데이터에 후기가 있을 경우, 해당 데이터로 후기를 보여줌`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        setApiGetOptionData()

        val tbReview = getTbReview.also {
            it.content = "새 후기 데이터 등럭 됨"
            it.prodNo = prodNo
        }.also {
            tbReviewRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/detail/{reviewSeq}",
                                               tbReview.reviewSeq))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewSeq",
                                                          Matchers.`is`(tbReview.reviewSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reviewContent",
                                                          Matchers.`is`("새 후기 데이터 등럭 됨")))
    }

    @Test
    fun `신고 리스트 조회`() {
        val headerMId = MyPageReviewData.wmpMId
        val tbReview = getTbReview.also {
            tbReviewRepository.save(it)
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
        val tbReviewReport = DefaultObjectCreator.getTbReviewReport.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.reportMId = headerMId
            this.reportTypeCd = ReviewReportType.ABUSE.code.toLong()
            this.reportUserId = "yol****@nate.com"
            this.reportUserName = "양*일"
            delYn = YnFlag.Const.N
        }.also {
            tbReviewReportRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/reported/?startDate=&endDate=&searchKey=5&searchValue={reviewSeq}",
                                               tbReview.reviewSeq!!)
                            .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportSeq",
                                                          Matchers.`is`(tbReviewReport.reportSeq!!.toInt())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportTypeCd",
                                                          Matchers.`is`(101100)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportTypeCdText",
                                                          Matchers.`is`("욕설 또는 비방")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportContent",
                                                          Matchers.`is`("신고내용 : 별로 안좋음")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportUserId",
                                                          Matchers.`is`("yol**** (14988815)")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].reportUserName", Matchers.`is`("양*일")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].domainCd",
                                                          Matchers.`is`(100)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.reportList[0].delYn",
                                                          Matchers.`is`(YnFlag.Const.N)))
    }

    @Test
    fun `reviewSnsInfo - 동영상만 있을시`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        setApiGetOptionData()

        val tbReview = getTbReview.also {
            it.prodNo = prodNo
        }.also {
            tbReviewRepository.save(it)
        }

        val tbReviewAttachFile1 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 1
            it.attachType = AttachType.VOD.name
            it.attachUrl = "https://www.youtube.com"
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        val tbReviewAttachFile2 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 2
            it.attachType = AttachType.VOD.name
            it.attachUrl = "https://www.youtube.com"
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get(
                        "/admin/detail/{reviewSeq}",
                        tbReview.reviewSeq
                )
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("orderNo", tbReview.orderNo.toInt())
                .checkData("prodNo", 10000033)
                .checkData("prodNm", "양말")
                .checkData("optNo", 403778341)
                .checkData("orderOptNo", tbReview.orderOptNo!!.toInt())
                .checkData("optTitle", "1 | 2 | 테스트 t옵션 1 : 3 | 테스트 t옵션 2 : 4")
                .checkData("reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewMId", 1345895)
                .checkData("reviewUserId", "hip*********")
                .checkData("reviewUserName", "박*필")
                .checkData("companyId", "daiso123")
                .checkData("companyName", "다이소")
                .checkData("totalSatisfaction", 6)
                .checkData("totalSatisfactionPoint", 3.0)
                .checkData("orderSatisfaction", 3)
                .checkData("shipSatisfaction", 2)
                .checkData("likeCount", 10)
                .checkData("helpfulCount", 1)
                .checkData("isFavorited", false)
                .checkData("prodAppOnecutImageWidth", 460)
                .checkData("prodAppOnecutImageHeight", 236)
                .checkData("regDate", "2019.11.19 18:52")
                .checkData("modifyDate", "2019.11.19 18:52:30")
                .checkData("snsShareTimestamp", 1574189550000)
                .checkData("isAdultProd", false)
                .checkData("reviewFileInfoDtoList[0].attachUrl", "https://www.youtube.com")
                .checkData("reviewFileInfoDtoList[1].attachUrl", "https://www.youtube.com")
                .checkData("actionLinkList[0].code", 100501)
                .checkData("actionLinkList[0].linkUri", "http://internal.example.com/redirect")
                .checkData("actionLinkList[0].method", "GET")
                .checkData("actionLinkList[0].title", "")
                .checkData("actionLinkList[1].code", 100502)
                .checkData("actionLinkList[1].linkUri", "http://internal.example.com/v1/m/api/{reviewSeq}/like")
                .checkData("actionLinkList[1].method", "POST")
                .checkData("actionLinkList[1].title", "")
                .checkData("useSnsShare", true)
                .checkData("isMine", false)
                .checkData("delYn", YnFlag.Const.N)
                .checkData("exposureYn", YnFlag.Const.Y)
                .checkData("reviewDispYn", ReviewExposeFlag.Expose)
                .checkData("snsShareEnabled", true)
                .checkData("modificationEnabled", true)
                .checkData("likeCountEnabled", true)
    }

    @Test
    fun `reviewSnsInfo - 동영상&이미지 있을시`() {
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.also { it.prodNo = prodNo })

        setApiGetOptionData()

        val tbReview = getTbReview.also {
            it.prodNo = prodNo
        }.also {
            tbReviewRepository.save(it)
        }

        val tbReviewAttachFile1 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 1
            it.attachType = AttachType.IMG.name
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        val tbReviewAttachFile2 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 2
            it.attachType = AttachType.IMG.name
        }.also {
            tbReviewAttachFileRepository.save(it)
        }
        val tbReviewAttachFile3 = getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.sortNo = 3
            it.attachType = AttachType.VOD.name
            it.attachUrl = "https://www.youtube.com"
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get(
                        "/admin/detail/{reviewSeq}",
                        tbReview.reviewSeq
                )
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .checkData("reviewSeq", tbReview.reviewSeq!!.toInt())
                .checkData("orderNo", tbReview.orderNo.toInt())
                .checkData("prodNo", 10000033)
                .checkData("prodNm", "양말")
                .checkData("optNo", 403778341)
                .checkData("orderOptNo", tbReview.orderOptNo!!.toInt())
                .checkData("optTitle", "1 | 2 | 테스트 t옵션 1 : 3 | 테스트 t옵션 2 : 4")
                .checkData("reviewContent", "당신이 떠나시던 그 날은 그렇게 비가 왔어요")
                .checkData("reviewMId", 1345895)
                .checkData("reviewUserId", "hip*********")
                .checkData("reviewUserName", "박*필")
                .checkData("companyId", "daiso123")
                .checkData("companyName", "다이소")
                .checkData("totalSatisfaction", 6)
                .checkData("totalSatisfactionPoint", 3.0)
                .checkData("orderSatisfaction", 3)
                .checkData("shipSatisfaction", 2)
                .checkData("likeCount", 10)
                .checkData("helpfulCount", 1)
                .checkData("isFavorited", false)
                .checkData("prodOnecutImageUrl",
                           "https://internal.example.com/wmp-product/3/003/10000033/10000033_large.jpg")
                .checkData("prodOnecutImageWidth", 368)
                .checkData("prodOnecutImageHeight", 368)
                .checkData("prodAppOnecutImageUrl",
                           "https://internal.example.com/wmp-product/3/003/10000033/10000033_wide.jpg")
                .checkData("prodAppOnecutImageWidth", 460)
                .checkData("prodAppOnecutImageHeight", 236)
                .checkData("regDate", "2019.11.19 18:52")
                .checkData("modifyDate", "2019.11.19 18:52:30")
                .checkData("snsShareTimestamp", 1574189550000)
                .checkData("isAdultProd", false)
                .checkData("reviewFileInfoDtoList[0].attachSeq", tbReviewAttachFile1.attachSeq!!.toInt())
                .checkData("reviewFileInfoDtoList[0].imageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewFileInfoDtoList[0].pcThumbImageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")
                .checkData("reviewFileInfoDtoList[0].pcThumbImageWidth", 180)
                .checkData("reviewFileInfoDtoList[0].pcThumbImageHeight", 180)
                .checkData("reviewFileInfoDtoList[1].attachSeq", tbReviewAttachFile2.attachSeq!!.toInt())
                .checkData("reviewFileInfoDtoList[1].imageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk.jpeg")
                .checkData("reviewFileInfoDtoList[1].pcThumbImageUrl",
                           "https://internal.example.com/review/24/201706/28/k72cvtnzg6f0t8sk_pc.jpeg")
                .checkData("reviewFileInfoDtoList[2].attachUrl", "https://www.youtube.com")
                .checkData("reviewFileInfoDtoList[1].pcThumbImageWidth", 180)
                .checkData("reviewFileInfoDtoList[1].pcThumbImageHeight", 180)
                .checkData("actionLinkList[0].code", 100501)
                .checkData("actionLinkList[0].linkUri", "http://internal.example.com/redirect")
                .checkData("actionLinkList[0].method", "GET")
                .checkData("actionLinkList[0].title", "")
                .checkData("actionLinkList[1].code", 100502)
                .checkData("actionLinkList[1].linkUri", "http://internal.example.com/v1/m/api/{reviewSeq}/like")
                .checkData("actionLinkList[1].method", "POST")
                .checkData("actionLinkList[1].title", "")
                .checkData("useSnsShare", true)
                .checkData("isMine", false)
                .checkData("delYn", YnFlag.Const.N)
                .checkData("exposureYn", YnFlag.Const.Y)
                .checkData("reviewDispYn", ReviewExposeFlag.Expose)
                .checkData("snsShareEnabled", true)
                .checkData("modificationEnabled", true)
                .checkData("likeCountEnabled", true)
    }
}
