package com.wemakeprice.review.api.admin

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getAdminSearchParam
import com.wemakeprice.review.abstracts.ReviewControllerTestAbstract
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.dto.model.AdminSearchParam
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.ExperienceGroupType
import com.wemakeprice.review.enums.YnFlag
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.util.LinkedMultiValueMap

class AdminControllerProdInfoReviewListTest : ReviewControllerTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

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

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    val prodNo = 10000033.toBigInteger()
    val gcateCd = 1111.toLong()

    val header = HttpHeaders().apply {
        add("Accept", "application/json")
        add(AdminHeaderKey.EMPLOYEE_NUMBER, "10")
    }

    private fun getMultiValueMapParam(adminSearchParam: AdminSearchParam) =
            LinkedMultiValueMap<String, String>().apply {
                add("empNo", adminSearchParam.empNo)
                add("empNm", adminSearchParam.empNm)
                add("startDate", adminSearchParam.startDate)
                add("endDate", adminSearchParam.endDate)
                add("userAgent", adminSearchParam.userAgent.toString())
                add("viewStatus", adminSearchParam.viewStatus.toString())
                add("reportType", adminSearchParam.reportType.toString())
                add("reportStatus", adminSearchParam.reportStatus)
                add("blindRequestStatus", adminSearchParam.blindRequestStatus)
                add("reviewMId", adminSearchParam.reviewMId.toString())
                add("searchKey", adminSearchParam.searchKey.toString())
                add("searchValue", adminSearchParam.searchValue)
                add("searchDateType", adminSearchParam.searchDateType.toString())
                add("page", adminSearchParam.page.toString())
                add("limit", adminSearchParam.limit.toString())
                add("startLimit", adminSearchParam.startLimit.toString())
                add("excel", adminSearchParam.excel.toString())
                add("topicName", adminSearchParam.topicName.toString())
            }

    private fun setDefaultData() {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 11
            nickname = "테스터"
        })
        val tbReview = DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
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
        tbReviewAttachFileRepository.save(DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
            it.attachUrl = "www.naver.com"
            it.attachType = AttachType.VOD.name
        })

        tbCategoryRepository.save(DefaultObjectCreator.getTbCategory).also {
            it.gcateCd = gcateCd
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
    }


    @Before
    fun reset() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbTopicReviewRepository.deleteAllInBatch()
        tbCategoryRepository.deleteAllInBatch()
        tbViewCategoryGroupLargeRepository.deleteAllInBatch()
        tbViewCategoryDivideRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
    }

    @Test
    fun `상품 검색 기간이 1개월을 초과할 경우`() {
        mvc.perform(MockMvcRequestBuilders.get("/admin/registered")
                            .params(getMultiValueMapParam(getAdminSearchParam.apply {
                                endDate = "20160202"
                            })))
                .andExpect(MockMvcResultMatchers.status().isBadRequest)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].status", Matchers.`is`("400")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code", Matchers.`is`("100401")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.`is`("1개월 이내만 검색 가능합니다.")))
    }

    @Test
    fun `startDate endDate 을 통한 데이터 조회`() {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 11
            nickname = "테스터"
        })
        DefaultObjectCreator.getTbReview.also {
            it.prodNo = prodNo
            it.reviewMId = tbUser.mId
        }.also {
            tbReviewRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/registered")
                            .params(getMultiValueMapParam(getAdminSearchParam.apply {
                                startDate = "20191119"
                                endDate = "20191129"
                                topicName = ""
                            }))
                            .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNo",
                                                          Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNm",
                                                          Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].orderSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].shipSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachYn",
                                                          Matchers.`is`("N")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewUserName",
                                                          Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].companyId",
                                                          Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].regDate",
                                                          Matchers.`is`("2019-11-19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].viewStatusCdText",
                                                          Matchers.`is`("노출중")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
    }


    @Test
    fun `startDate endDate 을 통한 데이터 조회, content 데이터에 후기가 있을 경우, 해당 데이터로 후기를 보여줌`() {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 11
            nickname = "테스터"
        })
        DefaultObjectCreator.getTbReview.also {
            it.content = "새 후기 데이터 등럭 됨"
            it.prodNo = prodNo
            it.reviewMId = tbUser.mId
        }.also {
            tbReviewRepository.save(it)
        }

        mvc.perform(MockMvcRequestBuilders.get("/admin/registered")
                            .params(getMultiValueMapParam(getAdminSearchParam.apply {
                                startDate = "20191119"
                                endDate = "20191129"
                                topicName = ""
                            }))
                            .headers(header))
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("새 후기 데이터 등럭 됨")))
    }

    @Test
    fun `엑셀 다운로드용 호출, 인플루언서 정보를 포함하여 해당 데이터로 후기를 보여줌`() {
        val tbUser = tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            mId = 11
            nickname = "테스터"
        })
        val tbReview = DefaultObjectCreator.getTbReview.also {
            it.content = "새 후기 데이터 등럭 됨"
            it.prodNo = prodNo
            it.experienceGroupYn = YnFlag.Const.Y
            it.experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
            it.reviewMId = tbUser.mId
        }.also {
            tbReviewRepository.save(it)
        }

        DefaultObjectCreator.getTbReviewAttachFile.also {
            it.reviewSeq = tbReview.reviewSeq!!
        }.also {
            tbReviewAttachFileRepository.save(it)
        }

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/registered")
                        .params(getMultiValueMapParam(getAdminSearchParam.apply {
                            startDate = "20191119"
                            endDate = "20191129"
                            excel = 1
                            topicName = ""
                        }))
                        .headers(header)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("새 후기 데이터 등럭 됨")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewMId",
                                                          Matchers.`is`(11)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachCnt",
                                                          Matchers.`is`(1)))
    }

    @Test
    fun `(startDate endDate) & 토픽명을 통한 데이터 조회`() {
        setDefaultData()

        val param = getMultiValueMapParam(getAdminSearchParam.apply {
            startDate = "20191119"
            endDate = "20191129"
        })

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/registered")
                        .params(param)
                        .headers(header)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(
                        MockMvcResultMatchers.jsonPath(
                                "$.data.list[0].prodNo",
                                Matchers.`is`(10000033)
                        )
                )
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNo",
                                                          Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNm",
                                                          Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].orderSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].shipSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachYn",
                                                          Matchers.`is`("N")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewUserName",
                                                          Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].companyId",
                                                          Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].regDate",
                                                          Matchers.`is`("2019-11-19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].viewStatusCdText",
                                                          Matchers.`is`("노출중")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].nickname",
                                                          Matchers.`is`("테스터")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].topicNames",
                                                          Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].gcateCds",
                                                          Matchers.`is`("")))
    }

    @Test
    fun `(startDate endDate) & 닉네임을 통한 데이터 조회`() {
        setDefaultData()

        val param = getMultiValueMapParam(getAdminSearchParam.apply {
            startDate = "20191119"
            endDate = "20191129"
            searchKey = 6
            searchValue = "테스터"
        })

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/registered")
                        .params(param)
                        .headers(header)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNo",
                                                          Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNm",
                                                          Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].orderSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].shipSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachYn",
                                                          Matchers.`is`("N")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewUserName",
                                                          Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].companyId",
                                                          Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].regDate",
                                                          Matchers.`is`("2019-11-19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].viewStatusCdText",
                                                          Matchers.`is`("노출중")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].nickname",
                                                          Matchers.`is`("테스터")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].topicNames",
                                                          Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].gcateCds",
                                                          Matchers.`is`("")))
    }

    @Test
    fun `(startDate endDate) & 토픽명 & 닉네임을 통한 데이터 조회`() {
        setDefaultData()

        val param = getMultiValueMapParam(getAdminSearchParam.apply {
            startDate = "20191119"
            endDate = "20191129"
            searchKey = 6
            searchValue = "테스터"
            topicName = "토픽2"
        })

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/registered")
                        .params(param)
                        .headers(header)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNo",
                                                          Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNm",
                                                          Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].orderSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].shipSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachYn",
                                                          Matchers.`is`("N")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewUserName",
                                                          Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].companyId",
                                                          Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].regDate",
                                                          Matchers.`is`("2019-11-19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].viewStatusCdText",
                                                          Matchers.`is`("노출중")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].nickname",
                                                          Matchers.`is`("테스터")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].topicNames",
                                                          Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].gcateCds",
                                                          Matchers.`is`("")))

    }
    
    @Test
    fun `(startDate endDate) & 대대카테고리를 통한 데이터 조회`() {
        setDefaultData()

        val param = getMultiValueMapParam(getAdminSearchParam.apply {
            startDate = "20191119"
            endDate = "20191129"
            searchKey = 7
            searchValue = gcateCd.toString()
        })

        mvc.perform(
                MockMvcRequestBuilders.get("/admin/registered")
                        .params(param)
                        .headers(header)
        )
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNo",
                                                          Matchers.`is`(10000033)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].prodNm",
                                                          Matchers.`is`("양말")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].orderSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].shipSatisfaction",
                                                          Matchers.`is`(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewContent",
                                                          Matchers.`is`("당신이 떠나시던 그 날은 그렇게 비가 왔어요")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].attachYn",
                                                          Matchers.`is`("N")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reviewUserName",
                                                          Matchers.`is`("박*필")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].companyId",
                                                          Matchers.`is`("daiso123")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].regDate",
                                                          Matchers.`is`("2019-11-19 18:52:30")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].viewStatusCdText",
                                                          Matchers.`is`("노출중")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].nickname",
                                                          Matchers.`is`("테스터")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].topicNames",
                                                          Matchers.`is`("")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].reportCount",
                                                          Matchers.`is`(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].gcateCds",
                                                          Matchers.`is`("")))

    }
}