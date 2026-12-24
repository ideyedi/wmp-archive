package com.wemakeprice.review.common

import com.wemakeprice.green.util.WmpImagePathUtils
import com.wemakeprice.green.util.config.ImageType
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.MWEB
import com.wemakeprice.review.common.enums.WmpUserAgentType.Const.PC
import com.wemakeprice.review.dao.wmp_review.entity.custom.Review20
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewAttachFileRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.env.Environment
import org.springframework.test.context.junit4.SpringRunner
import kotlin.test.*

@RunWith(SpringRunner::class)
@SpringBootTest
class ReviewDtoConverterTest {

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var reviewDtoConverter: ReviewDtoConverter

    @Autowired
    private lateinit var env: Environment

    fun cleanUp() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
    }

    @Before
    fun dataSetUp() {
        cleanUp()
    }

    @Test
    fun `convertEntityToMustExposeReviewDto`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = 12270683L
            delYn = YnFlag.Const.N
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
        })

        tbReviewAttachFileRepository.saveAll(listOf(
                getTbReviewAttachFile.apply {
                    reviewSeq = tbReview.reviewSeq!!
                    attachUrl = "https://internal.example.com/review/00/202012/29/i9796mo91szk7kbg.jpg"
                    attachWidth = 1000
                    attachHeight = 869
                    delYn = YnFlag.Const.N
                    sortNo = 4
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = tbReview.reviewSeq!!
                    attachUrl = "https://internal.example.com/review/00/202012/29/37oarrwgo9u3eluc.jpg"
                    attachWidth = 1000
                    attachHeight = 1193
                    delYn = YnFlag.Const.N
                    sortNo = 3
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = tbReview.reviewSeq!!
                    attachUrl = "https://internal.example.com/review/00/202012/29/kwrc38ndt2js91we.jpg"
                    attachWidth = 1000
                    attachHeight = 1078
                    delYn = YnFlag.Const.N
                    sortNo = 1
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = tbReview.reviewSeq!!
                    attachUrl = "https://internal.example.com/review/00/202012/29/ntxcng8ndzglb5ou.jpg"
                    attachWidth = 1000
                    attachHeight = 1778
                    delYn = YnFlag.Const.N
                    sortNo = 2
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = tbReview.reviewSeq!!
                    attachUrl = "https://internal.example.com/00/aos_sample.mp4"
                    attachType = AttachType.VOD.name
                }
        ))

        val review20 = Review20(
                reviewSeq = tbReview.reviewSeq!!,
                productNo = tbReview.prodNo,
                orderOptNo = tbReview.orderOptNo!!,
                productName = tbReview.prodNm,
                optionName = tbReview.optTitle,
                mId = tbReview.reviewMId,
                blindYn = tbReview.blindYn,
                experienceGroupYn = tbReview.experienceGroupYn,
                satisfaction = tbReview.orderSatisfaction,
                isAdult = false,
                isExposeReview = true,
                review10Content = tbReview.reviewContent,
                review20Content = tbReview.content,
                helpfulCount = tbReview.helpfulCount,
                reviewDate = tbReview.regDate
        )

        reviewDtoConverter.convertEntityToMustExposeReviewDto(isApp = true,
                                                              mId = tbReview.reviewMId,
                                                              review = review20,
                                                              userAgentCd = 1).run {
            assertEquals(tbReview.reviewSeq, reviewSeq, "reviewSeq")
            assertEquals(tbReview.prodNm, productName, "productName")
            assertEquals(tbReview.optTitle, optionName, "optionName")
            assertEquals(tbReview.reviewMId, mId, "mId")
            assertEquals("", userName, "userName")
            assertFalse(isAdult, "isAdult")
            assertFalse(isReported, "isReported")
            assertFalse(isBlind, "isBlind")
            assertTrue(isMine, "isMine")
            assertFalse(isHelpful, "isHelpful")
            assertFalse(isUnhelpful, "isUnhelpful")
            assertFalse(isWithdraw, "isWithdraw")
            assertEquals("", profileImageUri, "profileImageUri")
            assertEquals(tbReview.orderSatisfaction, satisfaction, "satisfaction")
            assertEquals(tbReview.regDate, reviewDate, "reviewDate")
            assertNull(badge.userRanking, "badge.userRanking")
            assertNull(badge.hasRealName, "badge.hasRealName")
            assertEquals(0, badge.sortedBadge!!.count(), "badge.sortedBadge 개수")
            assertEquals(tbReview.reviewContent, reviewContent, "reviewContent")
            assertEquals(tbReview.helpfulCount, helpfulCount, "helpfulCount")
            assertEquals(4, reviewImages.count(), "reviewImages 개수")

            reviewImages.forEach {
                when (it.sortNo) {
                    1L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/kwrc38ndt2js91we.jpg",
                                     it.uri,
                                     "uri")
                    }
                    2L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/ntxcng8ndzglb5ou.jpg",
                                     it.uri,
                                     "uri")
                    }
                    3L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/37oarrwgo9u3eluc.jpg",
                                     it.uri,
                                     "uri")
                    }
                    4L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/i9796mo91szk7kbg.jpg",
                                     it.uri,
                                     "uri")
                    }
                    else -> {
                        fail("unexpected")
                    }
                }
            }
        }
    }

    fun `convertEntityToBrandStoreReviewDto_PC 이미지는 large`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = 12270683L
            delYn = YnFlag.Const.N
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
        })

        val reviews = listOf(Review20(
                reviewSeq = tbReview.reviewSeq!!,
                productNo = tbReview.prodNo,
                orderOptNo = tbReview.orderOptNo!!,
                productName = tbReview.prodNm,
                optionName = tbReview.optTitle,
                mId = tbReview.reviewMId,
                blindYn = tbReview.blindYn,
                experienceGroupYn = tbReview.experienceGroupYn,
                satisfaction = tbReview.orderSatisfaction,
                isAdult = false,
                isExposeReview = true,
                review10Content = tbReview.reviewContent,
                review20Content = tbReview.content,
                helpfulCount = tbReview.helpfulCount,
                reviewDate = tbReview.regDate
        ))

        reviewDtoConverter.convertEntityToBrandStoreReviewDto(mId = tbReview.reviewMId,
                                                              reviews = reviews,
                                                              userAgentType = PC).run {
            assertEquals(tbReview.reviewSeq, this[0].reviewResponse.reviewSeq, "reviewSeq")
            assertEquals(tbReview.prodNm, this[0].reviewResponse.productName, "productName")
            assertEquals(tbReview.optTitle, this[0].reviewResponse.optionName, "optionName")
            assertEquals(tbReview.reviewMId, this[0].reviewResponse.mId, "mId")
            assertEquals("", this[0].reviewResponse.userName, "userName")
            assertFalse(this[0].reviewResponse.isAdult, "isAdult")
            assertFalse(this[0].reviewResponse.isReported, "isReported")
            assertFalse(this[0].reviewResponse.isBlind, "isBlind")
            assertTrue(this[0].reviewResponse.isMine, "isMine")
            assertFalse(this[0].reviewResponse.isHelpful, "isHelpful")
            assertFalse(this[0].reviewResponse.isUnhelpful, "isUnhelpful")
            assertFalse(this[0].reviewResponse.isWithdraw, "isWithdraw")
            assertEquals("", this[0].reviewResponse.profileImageUri, "profileImageUri")
            assertEquals(tbReview.orderSatisfaction, this[0].reviewResponse.satisfaction, "satisfaction")
            assertEquals(tbReview.regDate, this[0].reviewResponse.reviewDate, "reviewDate")
            assertNull(this[0].reviewResponse.badge.userRanking, "badge.userRanking")
            assertNull(this[0].reviewResponse.badge.hasRealName, "badge.hasRealName")
            assertEquals(0, this[0].reviewResponse.badge.sortedBadge!!.count(), "badge.sortedBadge 개수")
            assertEquals(tbReview.reviewContent, this[0].reviewResponse.reviewContent, "reviewContent")
            assertEquals(tbReview.helpfulCount, this[0].reviewResponse.helpfulCount, "helpfulCount")
            assertEquals(4, this[0].reviewResponse.reviewImages.count(), "reviewImages 개수")

            this[0].reviewResponse.reviewImages.forEach {
                when (it.sortNo) {
                    1L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/kwrc38ndt2js91we.jpg",
                                     it.uri,
                                     "uri")
                    }
                    2L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/ntxcng8ndzglb5ou.jpg",
                                     it.uri,
                                     "uri")
                    }
                    3L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/37oarrwgo9u3eluc.jpg",
                                     it.uri,
                                     "uri")
                    }
                    4L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/i9796mo91szk7kbg.jpg",
                                     it.uri,
                                     "uri")
                    }
                    else -> {
                        fail("unexpected")
                    }
                }
            }

            val thumbnailUri = WmpImagePathUtils.getImagePath(tbReview.prodNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_LARGE)

            assertEquals(tbReview.prodNo, this[0].productNo, "productNo")
            assertEquals(thumbnailUri, this[0].thumbnailUri, "thumbnailUri")
        }
    }

    fun `convertEntityToBrandStoreReviewDto_MWEB 이미지는 small`() {
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = 12270683L
            delYn = YnFlag.Const.N
            blindYn = YnFlag.Const.N
            exposureYn = YnFlag.Const.Y
        })

        val reviews = listOf(Review20(
                reviewSeq = tbReview.reviewSeq!!,
                productNo = tbReview.prodNo,
                orderOptNo = tbReview.orderOptNo!!,
                productName = tbReview.prodNm,
                optionName = tbReview.optTitle,
                mId = tbReview.reviewMId,
                blindYn = tbReview.blindYn,
                experienceGroupYn = tbReview.experienceGroupYn,
                satisfaction = tbReview.orderSatisfaction,
                isAdult = false,
                isExposeReview = true,
                review10Content = tbReview.reviewContent,
                review20Content = tbReview.content,
                helpfulCount = tbReview.helpfulCount,
                reviewDate = tbReview.regDate
        ))

        reviewDtoConverter.convertEntityToBrandStoreReviewDto(mId = tbReview.reviewMId,
                                                              reviews = reviews,
                                                              userAgentType = MWEB).run {
            assertEquals(tbReview.reviewSeq, this[0].reviewResponse.reviewSeq, "reviewSeq")
            assertEquals(tbReview.prodNm, this[0].reviewResponse.productName, "productName")
            assertEquals(tbReview.optTitle, this[0].reviewResponse.optionName, "optionName")
            assertEquals(tbReview.reviewMId, this[0].reviewResponse.mId, "mId")
            assertEquals("", this[0].reviewResponse.userName, "userName")
            assertFalse(this[0].reviewResponse.isAdult, "isAdult")
            assertFalse(this[0].reviewResponse.isReported, "isReported")
            assertFalse(this[0].reviewResponse.isBlind, "isBlind")
            assertTrue(this[0].reviewResponse.isMine, "isMine")
            assertFalse(this[0].reviewResponse.isHelpful, "isHelpful")
            assertFalse(this[0].reviewResponse.isUnhelpful, "isUnhelpful")
            assertFalse(this[0].reviewResponse.isWithdraw, "isWithdraw")
            assertEquals("", this[0].reviewResponse.profileImageUri, "profileImageUri")
            assertEquals(tbReview.orderSatisfaction, this[0].reviewResponse.satisfaction, "satisfaction")
            assertEquals(tbReview.regDate, this[0].reviewResponse.reviewDate, "reviewDate")
            assertNull(this[0].reviewResponse.badge.userRanking, "badge.userRanking")
            assertNull(this[0].reviewResponse.badge.hasRealName, "badge.hasRealName")
            assertEquals(0, this[0].reviewResponse.badge.sortedBadge!!.count(), "badge.sortedBadge 개수")
            assertEquals(tbReview.reviewContent, this[0].reviewResponse.reviewContent, "reviewContent")
            assertEquals(tbReview.helpfulCount, this[0].reviewResponse.helpfulCount, "helpfulCount")
            assertEquals(4, this[0].reviewResponse.reviewImages.count(), "reviewImages 개수")

            this[0].reviewResponse.reviewImages.forEach {
                when (it.sortNo) {
                    1L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/kwrc38ndt2js91we.jpg",
                                     it.uri,
                                     "uri")
                    }
                    2L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/ntxcng8ndzglb5ou.jpg",
                                     it.uri,
                                     "uri")
                    }
                    3L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/37oarrwgo9u3eluc.jpg",
                                     it.uri,
                                     "uri")
                    }
                    4L   -> {
                        assertEquals("https://internal.example.com/review/00/202012/29/i9796mo91szk7kbg.jpg",
                                     it.uri,
                                     "uri")
                    }
                    else -> {
                        fail("unexpected")
                    }
                }
            }

            val thumbnailUri = WmpImagePathUtils.getImagePath(tbReview.prodNo.toLong(),
                                                              env.activeProfiles[0],
                                                              ImageType.PRODUCT_MAIN_SMALL)

            assertEquals(tbReview.prodNo, this[0].productNo, "productNo")
            assertEquals(thumbnailUri, this[0].thumbnailUri, "thumbnailUri")
        }
    }
}