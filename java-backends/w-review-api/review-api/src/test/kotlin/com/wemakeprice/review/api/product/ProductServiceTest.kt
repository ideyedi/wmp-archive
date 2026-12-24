package com.wemakeprice.review.api.product

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequest
import com.wemakeprice.review.DefaultObjectCreator.getReviewRequestSurveyAnswer
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewProdInfoInherit
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRanking
import com.wemakeprice.review.DefaultObjectCreator.getTbUserRankingDaily
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewOrderShippingInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.dto.ReviewSurveyRequest
import com.wemakeprice.review.api.survey.SurveyTestData
import com.wemakeprice.review.common.ReviewUtil
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.constants.ReviewExposeFlag
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewCanNotWritableProductException
import com.wemakeprice.review.core.exception.ReviewExceptionAbstract
import com.wemakeprice.review.core.exception.ReviewSurveyAnswerRequiredException
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbReviewAttachFile
import com.wemakeprice.review.dao.wmp_review.entity.TbViewBasicMemberInfo
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.ExperienceGroupType
import com.wemakeprice.review.enums.OrderType
import com.wemakeprice.review.enums.ReviewChannel
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.plusDays
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.cache.RedisCacheManager
import java.math.BigInteger
import java.time.LocalDate
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.fail

class ProductServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewProdInfoRepository: TbReviewProdInfoRepository

    @Autowired
    private lateinit var tbReviewProdInfoInheritRepository: TbReviewProdInfoInheritRepository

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
    private lateinit var tbReviewChannelProdInfoRepository: TbReviewChannelProdInfoRepository

    @Autowired
    private lateinit var tbProdParentMappingRepository: TbProdParentMappingRepository

    @Autowired
    private lateinit var productService: ProductService

    @Autowired
    private lateinit var surveyTestData: SurveyTestData

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    private val userAgentType = WmpUserAgentType.PC.name

    @Before
    fun before() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewProdInfoInheritRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewOrderShippingInfoRepository.deleteAllInBatch()
        tbViewBasicProdInfoRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbReviewChannelProdInfoRepository.deleteAllInBatch()
        tbProdParentMappingRepository.deleteAllInBatch()

        clearAllCache()
    }

    private fun clearAllCache() {
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BEST_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEWS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_BASIC_PROD_INFOS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTIONS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_SATISFACTION_RATES_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_PHOTO_REVIEW_COUNTS_CACHE_KEY)?.clear()
        redisCacheManager.getCache(RedisCacheConfig.PRODUCT_ORIGIN_REVIEW_COUNTS_CACHE_KEY)?.clear()
    }

    private fun givenMember(mId: Long): TbViewBasicMemberInfo {
        tbUserRepository.save(DefaultObjectCreator.getTbUser.apply {
            this.mId = mId
        })

        return tbViewBasicMemberInfoRepository.save(DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
    }

    private fun givenProd(vararg prodNoList: BigInteger) {
        tbViewBasicProdInfoRepository.saveAll(prodNoList.map {
            getTbViewBasicProdInfo.apply {
                this.prodNo = it
            }
        })
    }

    private fun givenOrder(mId: Long, prodNo: BigInteger) =
            tbViewOrderShippingInfoRepository.save(
                    DefaultObjectCreator.getTbViewOrderShippingInfo.apply {
                        this.orderMId = mId
                        this.prodNo = prodNo
                    }
            )

    @Test
    fun `구매후기 전체 조회 - 이전 구매후기 버튼은 optionId가 (null || 0)일 때 미노출되야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
            this.photoCount = 2
        })
        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 5
        })

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        val tbViewBasicProdInfo = tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.optionId = null
            this.saleEndDt = Date().plusDays(-1)
        })

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(it.isExposeLegacyReview, false)
            assertEquals(it.legacyReviewCount, 0)
        }

        tbViewBasicProdInfoRepository.save(tbViewBasicProdInfo.apply {
            optionId = 0
        })

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(it.isExposeLegacyReview, false)
            assertEquals(it.legacyReviewCount, 0)
        }

        tbViewBasicProdInfoRepository.save(tbViewBasicProdInfo.apply {
            optionId = 1111L
        })

        clearAllCache()

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(it.isExposeLegacyReview, false)
            assertEquals(it.legacyReviewCount, 0)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 판매종료된 상품도 후기를 볼 수 있어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
        })
        val tbReviewAttachFile1 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.sortNo = 1
        })
        val tbReviewAttachFile2 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.sortNo = 2
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
            this.photoCount = 2
        })

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.saleEndDt = Date().plusDays(-1)
        })

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(tbReview.reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(2, it.photoReviewList.photoReviewCount)
            assertEquals(2, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFile1.attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFile2.attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
        }
    }

    @Test
    fun `구매후기 전체 조회 - 전체 검색은 캐시가 적용돼야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.saleEndDt = Date().plusDays(-1)
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 0
            this.photoCount = 0
        })

        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            totalReviewCount = 3
        })

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(0, it.legacyReviewCount)
            assertEquals(null, it.dealId)
            assertEquals(null, it.optionId)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
            this.photoCount = 2
        })

        // 데이터 변경 후 캐시 미삭제/조회
        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(0, it.legacyReviewCount)
            assertEquals(null, it.dealId)
            assertEquals(null, it.optionId)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
        })
        val tbReviewAttachFile1 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.sortNo = 1
        })
        val tbReviewAttachFile2 = tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
            this.reviewSeq = tbReview.reviewSeq!!
            this.sortNo = 2
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        Thread.sleep(5000)

        // 데이터 변경 후 캐시 expire 후 조회
        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(2, it.reviewList.photoReviewCount)
            assertEquals(1, it.reviewList.reviews.size)
            assertEquals(tbReview.reviewSeq!!, it.reviewList.reviews[0].reviewSeq)
            assertEquals(2, it.photoReviewList.photoReviewCount)
            assertEquals(2, it.photoReviewList.photoReviewImages.size)
            assertEquals(tbReviewAttachFile1.attachSeq!!, it.photoReviewList.photoReviewImages[0].attachSeq)
            assertEquals(tbReviewAttachFile2.attachSeq!!, it.photoReviewList.photoReviewImages[1].attachSeq)
        }
    }

    @Test
    fun `구매후기 전체 조회 - basicProdInfo에 데이터가 없으면 캐시 적용 없이 빈 객체가 리턴돼야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 0
            this.photoCount = 0
        })

        tbReviewProdInfoInheritRepository.save(getTbReviewProdInfoInherit.apply {
            totalReviewCount = 3
        })

        productService.getAllReviews(0, prodNo, 10, userAgentType).also {
            assertEquals(0, it.legacyReviewCount)
            assertEquals(null, it.dealId)
            assertEquals(null, it.optionId)
            assertEquals(0, it.reviewList.reviewCount)
            assertEquals(0, it.reviewList.photoReviewCount)
            assertEquals(0, it.reviewList.reviews.size)
            assertEquals(0, it.photoReviewList.photoReviewCount)
            assertEquals(0, it.photoReviewList.photoReviewImages.size)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 없는 상품 조회`() {
        val prodNo = 11.toBigInteger()

        try {
            productService.getProductReviews(0, prodNo,
                                             Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                             1, 10, userAgentType
            )
        } catch (e: ReviewExceptionAbstract) {
            ReviewUtil.exceptionEquals(ResponseCode.NOT_FOUND_PRODUCT, e)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 해당 상품의 리뷰가 없음`() {
        val prodNo = 11.toBigInteger()

        tbReviewRepository.save(getTbReview)

        productService.getProductReviews(0, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(0, it.reviewCount)
            assertEquals(0, it.reviews.size)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(1, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(10, it.pagination.limit)
            assertEquals(0, it.pagination.totalCount)
            assertEquals(0, it.pagination.totalPage)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 신규 후기가 있고 없음에 따라 content 또는 review_content를 보여줘야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbReviewRepository.save(getTbReview.apply {
            reviewContent = "이전 리뷰입니다. 이제 없어져요."
            content = null
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        productService.getProductReviews(0, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals("이전 리뷰입니다. 이제 없어져요.", it.reviews[0].reviewContent)
        }

        tbReviewRepository.save(getTbReview.apply {
            content = "신규 리뷰입니다. 이제 이거써요."
        })

        productService.getProductReviews(1345895, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals("신규 리뷰입니다. 이제 이거써요.", it.reviews[0].reviewContent)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 본인 리뷰 조회는 isMine이 true여야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbReviewRepository.save(getTbReview)

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
        })

        productService.getProductReviews(0, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(1, it.reviewCount)
            assertEquals(1, it.reviews.size)
            assertEquals(false, it.reviews[0].isMine)
        }

        productService.getProductReviews(1345895, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(1, it.reviewCount)
            assertEquals(1, it.reviews.size)
            assertEquals(true, it.reviews[0].isMine)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 리뷰 노출, 미노출 상품에 따라 결과가 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 111.toBigInteger()

        tbReviewRepository.save(getTbReview).also {
            tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
            })
        }
        tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo2
        }).also {
            tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
            this.photoCount = 0
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 1
            this.photoCount = 1
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            reviewDisp = ReviewExposeFlag.UnExpose
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        productService.getProductReviews(0, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(1, it.reviews.size)
            assertEquals(1, it.reviewCount)
            assertEquals(false, it.reviews[0].isMine)
            assertEquals("", it.reviews[0].reviewContent)
            assertEquals(0, it.photoReviewCount)
        }

        productService.getProductReviews(0, prodNo2,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(1, it.reviews.size)
            assertEquals(1, it.reviewCount)
            assertEquals(false, it.reviews[0].isMine)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.reviews[0].reviewContent)
            assertEquals(1, it.photoReviewCount)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 리뷰 리스트는 해당 상품 번호로 기본 정렬 순서에 따라야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val prodNo2 = 111.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            for (i in (0..14)) {
                add(getTbReview.also {
                    tbReviewRepository.save(it)
                })
            }

            for (i in (0..3)) {
                add(getTbReview.also {
                    it.prodNo = prodNo2
                    tbReviewRepository.save(it)
                })
            }
        }

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo2
        })

        tbReviewRepository.save(
                tbReviewRepository.findByReviewSeq(tbReviews[4].reviewSeq!!)!!.apply {
                    score = 130F
                }
        )

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 15
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo2
            this.totalReviewCount = 4
        })

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(15, it.reviewCount)
            assertEquals(10, it.reviews.size)
            assertEquals(tbReviews[4].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[14].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(2, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(10, it.pagination.limit)
            assertEquals(15, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         2, 10,
                                         userAgentType).also {
            assertEquals(15, it.reviewCount)
            assertEquals(5, it.reviews.size)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[3].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(2, it.pagination.blockEnd)
            assertEquals(2, it.pagination.page)
            assertEquals(10, it.pagination.limit)
            assertEquals(15, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }

        productService.getProductReviews(73742548, prodNo2,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(4, it.reviewCount)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 신상체험단 배지는 노출되고 인플루언서 정보는 노출되면 안된다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = tbReviewRepository.saveAll(listOf(
                getTbReview,
                getTbReview.apply {
                    experienceGroupYn = YnFlag.Const.Y
                    experienceGroupType = ExperienceGroupType.Constants.BRANDNEW_ITEM
                }
        ))

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            totalReviewCount = 2
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        productService.getProductReviews(1345895, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 10,
                                         userAgentType).also {
            assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[0].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(1, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(10, it.pagination.limit)
            assertEquals(2, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 리뷰 리스트는 해당 상품 번호로 정렬 방식에 따라 바뀌어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        val tbReviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.score = 130F
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 4
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })
        }

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 6
        })

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(6, it.reviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(3, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(2, it.pagination.limit)
            assertEquals(6, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.RECENTLY, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(6, it.reviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[4].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(3, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(2, it.pagination.limit)
            assertEquals(6, it.pagination.totalCount)
            assertEquals(3, it.pagination.totalPage)
        }

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.RECENTLY, Review20ViewScoreType.SCORE4,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(2, it.reviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[4].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[2].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(1, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(2, it.pagination.limit)
            assertEquals(2, it.pagination.totalCount)
            assertEquals(1, it.pagination.totalPage)
        }

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.SCORE5,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(3, it.reviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(2, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(2, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }

        // 신고한 리뷰는 조회되지 않는다
        tbReviewReportRepository.save(DefaultObjectCreator.getTbReviewReport.apply {
            reviewSeq = tbReviews[1].reviewSeq!!
            reportMId = 73742548
        })

        productService.getProductReviews(73742548, prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.SCORE5,
                                         1, 2,
                                         WmpUserAgentType.APP.name).also {
            assertEquals(3, it.reviewCount)
            assertEquals(1, it.reportedReviewCount)
            assertEquals(2, it.reviews.size)
            assertEquals(tbReviews[1].reviewSeq!!, it.reviews[0].reviewSeq)
            assertEquals(tbReviews[5].reviewSeq!!, it.reviews[1].reviewSeq)
            assertEquals(1, it.pagination.blockStart)
            assertEquals(2, it.pagination.blockEnd)
            assertEquals(1, it.pagination.page)
            assertEquals(2, it.pagination.limit)
            assertEquals(3, it.pagination.totalCount)
            assertEquals(2, it.pagination.totalPage)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 탈퇴한 유저의 이름과 프로필은 가려져야 한다`() {
        val tbViewBasicMemberInfo = tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW
        })
        val tbReview = tbReviewRepository.save(getTbReview.apply {
            reviewMId = tbViewBasicMemberInfo.mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.totalReviewCount = 1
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
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 2000L
            userStatus = UserStatus.NORMAL
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        productService.getProductReviews(2000L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(1, it.reviews[0].reviewImages.size)
            assertEquals("*****", it.reviews[0].userName)
            assertEquals("", it.reviews[0].profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.reviews[0].reviewContent)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW_DONE
        })

        productService.getProductReviews(2000L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(1, it.reviews[0].reviewImages.size)
            assertEquals("*****", it.reviews[0].userName)
            assertEquals("", it.reviews[0].profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.reviews[0].reviewContent)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.NORMAL
        })

        productService.getProductReviews(2000L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(1, it.reviews[0].reviewImages.size)
            assertEquals("테스터", it.reviews[0].userName)
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), it.reviews[0].profileImageUri)
            assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", it.reviews[0].reviewContent)
        }
    }

    @Test
    fun `구매후기 리스트 조회 - 유저 랭킹은 현재 가장 마지막 랭킹날짜를 기준으로 보여져야 한다`() {
        val mId = 1234L

        val tbReview = tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = mId
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = tbReview.prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            prodNo = tbReview.prodNo
            orderOptNo = tbReview.orderOptNo!!
            orderMId = mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            this.totalReviewCount = 1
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

        productService.getProductReviews(0L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals(null, it.reviews[0].badge.userRanking)
        }

        tbUserRankingDailyRepository.save(getTbUserRankingDaily.apply {
            this.mId = mId
            this.ranking = 3
            this.rankingDate = now.plusDays(-1)
        })

        productService.getProductReviews(0L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals("top3", it.reviews[0].badge.userRanking)
        }

        tbUserRankingRepository.save(getTbUserRanking.apply {
            rankingDate = now
        })

        productService.getProductReviews(0L, tbReview.prodNo,
                                         Review20SortType.BEST, Review20ViewScoreType.TOTAL,
                                         1, 2,
                                         userAgentType).also {
            assertEquals("top1", it.reviews[0].badge.userRanking)
        }
    }

    @Test
    fun `구매후기 사진 전체 조회(offset) - 별점만 등록 상품은 0건이 조회되어야 한다`() {
        val prodNo = 2222.toBigInteger()

        getTbReview.also {
            it.prodNo = prodNo
            tbReviewRepository.save(it)
        }.also {
            tbUserRepository.save(getTbUser.apply {
                mId = it.reviewMId
            })
        }.let { tbReview ->
            getTbReviewAttachFile.also {
                it.reviewSeq = tbReview.reviewSeq!!
                tbReviewAttachFileRepository.save(it)
            }
        }
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        productService.getPhotoReviewsByOffset(1111, prodNo, 1, 10).also {
            assertEquals(0, it.photoReviewImages.size)
        }
    }

    @Test
    fun `구매후기 사진 전체 조회(lastSeq) - 별점만 등록 상품은 0건이 조회되어야 한다`() {
        val prodNo = 2222.toBigInteger()

        getTbReview.also {
            it.prodNo = prodNo
            tbReviewRepository.save(it)
        }.also {
            tbUserRepository.save(getTbUser.apply {
                mId = it.reviewMId
            })
        }.let { tbReview ->
            getTbReviewAttachFile.also {
                it.reviewSeq = tbReview.reviewSeq!!
                tbReviewAttachFileRepository.save(it)
            }
        }
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
        })

        productService.getPhotoReviewsByLastAttachSeq(1111, prodNo, 1.toBigInteger(), 10).also {
            assertEquals(0, it.photoReviewImages.size)
        }
    }

    @Test
    fun `구매후기 사진 전체 조회(lastSeq) - 가장 최근이거나 없는 attach_seq는 0건이 조회되어야 한다`() {
        val prodNo = 10001875.toBigInteger()
        val mId = 1345895L

        val tbReviewAttachFiles = mutableListOf<TbReviewAttachFile>().apply {
            getTbReview.also {
                tbReviewRepository.save(it)
            }.also { tbReview ->
                add(getTbReviewAttachFile.also {
                    it.reviewSeq = tbReview.reviewSeq!!
                    tbReviewAttachFileRepository.save(it)
                })
                add(getTbReviewAttachFile.also {
                    it.reviewSeq = tbReview.reviewSeq!!
                    tbReviewAttachFileRepository.save(it)
                })
            }
        }

        tbUserRepository.save(getTbUser.apply {
            this.mId = mId
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            photoCount = 2
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })

        // 가장 최근 시퀀스
        productService.getPhotoReviewsByLastAttachSeq(1111, prodNo,
                                                      tbReviewAttachFiles[1].attachSeq!!, 10).also {
            assertEquals(2, it.photoReviewCount)
            assertEquals(0, it.photoReviewImages.size)
        }

        // 없는 시퀀스
        productService.getPhotoReviewsByLastAttachSeq(1111, prodNo,
                                                      tbReviewAttachFiles[1].attachSeq!! + 1.toBigInteger(),
                                                      10).also {
            assertEquals(2, it.photoReviewCount)
            assertEquals(0, it.photoReviewImages.size)
        }

        productService.getPhotoReviewsByLastAttachSeq(1111, prodNo, tbReviewAttachFiles[0].attachSeq!!, 10).also {
            assertEquals(2, it.photoReviewCount)
            assertEquals(1, it.photoReviewImages.size)
            assertEquals(tbReviewAttachFiles[0].reviewSeq, it.photoReviewImages[0].reviewSeq)
            assertEquals(tbReviewAttachFiles[1].attachSeq!!, it.photoReviewImages[0].attachSeq)
            assertEquals(1345895, it.photoReviewImages[0].mId)
        }
    }

    @Test
    fun `구매후기 사진 전체 조회(offset) - 탈퇴한 유저의 이름과 프로필은 가려져야 한다`() {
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
        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = tbReview.prodNo
            photoCount = 1
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = tbReview.prodNo
        })

        productService.getPhotoReviewsByOffset(2000L, tbReview.prodNo, 1, 2).also {
            assertEquals(1, it.photoReviewImages.size)
            assertEquals("*****", it.photoReviewImages[0].userName)
            assertEquals("", it.photoReviewImages[0].profileImageUri)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.WITHDRAW_DONE
        })

        productService.getPhotoReviewsByOffset(2000L, tbReview.prodNo,
                                               1, 2).also {
            assertEquals(1, it.photoReviewImages.size)
            assertEquals("*****", it.photoReviewImages[0].userName)
            assertEquals("", it.photoReviewImages[0].profileImageUri)
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            userStatus = UserStatus.NORMAL
        })

        productService.getPhotoReviewsByOffset(2000L, tbReview.prodNo,
                                               1, 2).also {
            assertEquals(1, it.photoReviewImages.size)
            assertEquals("유일호", it.photoReviewImages[0].userName)
            assertEquals(getRoutedProfileImageUrl("test.jpg", 1), it.photoReviewImages[0].profileImageUri)
        }
    }

    @Test
    fun `구매후기 등록 - 신규 리뷰 컬럼에 리뷰 내용이 쌓여야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReview(73742548, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            imageAttachSeqList = listOf()
        })

        tbReviewRepository.findAll()[0].also {
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
        }
    }

    @Test
    fun `구매후기 등록 - 내용이 900자를 넘으면 900자로 잘려서 DB에 삽입되어야 한다`() {
        val prodNo = 100017825.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(
                getTbViewOrderShippingInfo.copy(
                        orderNo = 190393.toBigInteger(),
                        prodNo = 100017825.toBigInteger(),
                        prodNm = "[TEST]출고일미정 상품4",
                        optNo = 3472981.toBigInteger(),
                        sopt1Title = "옵션1",
                        sopt1Val = "1234567890".repeat(10),
                        sopt2Title = "",
                        sopt2Val = "1234567890".repeat(50),
                        topt1Title = "",
                        topt1Val = "",
                        topt2Title = "",
                        topt2Val = "",
                        optSelUseYn = YnFlag.Const.Y,
                        optTxtUseYn = YnFlag.Const.N,
                        orderOptNo = 64528.toBigInteger(),
                        shippingCode = "D4",
                        orderMId = 73742548,
                        companyId = "newCompany",
                        companyName = "신생회사",
                        orderDt = "2020-01-01 00:00:00".toDate(),
                        unreceivedReplyYn = null,
                        subscribeOrderYn = YnFlag.Const.N,
                        purchaseListDispYn = YnFlag.Const.Y,
                        orderOptQty = 1,
                        claimOptQty = 0,
                        claimInProgressYn = YnFlag.Const.N,
                        regDt = "2020-01-02 01:01:01".toDate(),
                        chgDt = "2020-01-02 01:01:01".toDate()
                )
        )
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReview(73742548, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            imageAttachSeqList = listOf()
        })

        tbReviewRepository.findAll()[0].also {
            assertEquals("""${"1234567890".repeat(10)}, ${"1234567890".repeat(50)}""", it.optTitle)
            assertEquals("1379 content", it.content)
        }
    }

    @Test
    fun `구매후기 등록 - 신규 리뷰 등록 후 TbReviewProdInfo insert 되어야 한다`() {
        val prodNo = 100017825.toBigInteger()
        val imageAttachSeqList = mutableListOf<BigInteger>()

        listOf(
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile
        ).let {
            tbReviewAttachFileRepository.saveAll(it)
        }.forEach {
            imageAttachSeqList.add(it.attachSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReview(73742548, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            this.imageAttachSeqList = imageAttachSeqList
        })

        tbReviewRepository.findAll()[0].also {
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(6, it.photoCount, "photoCount")
            assertEquals(10, it.totalPoint, "totalPoint")
            assertEquals(5, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(5, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
    }

    @Test
    fun `구매후기 등록 - 신규 리뷰 등록 후 TbReviewProdInfo update 되어야 한다`() {
        val prodNo = 100017825.toBigInteger()

        val preRegReview = tbReviewRepository.save(getTbReview.apply {
            this.prodNo = prodNo
        })

        listOf(
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                },
                getTbReviewAttachFile.apply {
                    reviewSeq = preRegReview.reviewSeq!!
                }
        ).also {
            tbReviewAttachFileRepository.saveAll(it)

            tbReviewRepository.save(preRegReview.apply {
                this.attachCount = it.count()
            })

            tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
                this.prodNo = prodNo
                this.totalReviewCount = 1
                this.photoCount = it.count()
            })
        }

        val imageAttachSeqList = mutableListOf<BigInteger>()

        listOf(
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile
        ).let {
            tbReviewAttachFileRepository.saveAll(it)
        }.forEach {
            imageAttachSeqList.add(it.attachSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReview(73742548, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            this.imageAttachSeqList = imageAttachSeqList
        })

        tbReviewRepository.findAll()[1].also {
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(2, it.totalReviewCount, "totalReviewCount")
            assertEquals(12, it.photoCount, "photoCount")
            assertEquals(15, it.totalPoint, "totalPoint")
            assertEquals(8, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(7, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
    }

    private fun setOrderTypeTestData(orderTypeValue: String?) {
        val orderedProdNo = 100017825.toBigInteger()
        val userMid = 73742548L

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            prodNo = orderedProdNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            prodNo = orderedProdNo
            orderType = orderTypeValue
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = userMid
        })

        productService.postReview(userMid, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            imageAttachSeqList = listOf()
        })
    }

    @Test
    fun `구매후기 등록 - tb_view_order_shipping_info의 order_type이 잘못된 값이면 tb_review의 review_channel은 null이어야 한다`() {
        setOrderTypeTestData("unknown")

        tbReviewRepository.findAll().also {
            assertEquals(1, it.size)
            assertEquals("unknown", it[0].reviewChannel)
        }
    }

    @Test
    fun `구매후기 등록 - tb_view_order_shipping_info의 order_type이 null이면 tb_review의 review_channel은 null이어야 한다`() {
        setOrderTypeTestData(null)

        tbReviewRepository.findAll().also {
            assertEquals(1, it.size)
            assertEquals(ReviewChannel.Constants.WMP, it[0].reviewChannel)
        }
    }

    @Test
    fun `구매후기 등록 - tb_view_order_shipping_info의 order_type이 WST이면 tb_review의 review_channel은 W_STYLE이어야 한다`() {
        setOrderTypeTestData(OrderType.Constants.WST)

        tbReviewRepository.findAll().also {
            assertEquals(1, it.size)
            assertEquals(ReviewChannel.Constants.W_STYLE, it[0].reviewChannel)
        }
    }

    @Test
    fun `구매후기 등록 - tb_view_order_shipping_info의 order_type이 NORMAL이면 tb_review의 review_channel은 WMP이어야 한다`() {
        setOrderTypeTestData(OrderType.Constants.NORMAL)

        tbReviewRepository.findAll().also {
            assertEquals(1, it.size)
            assertEquals(ReviewChannel.Constants.WMP, it[0].reviewChannel)
        }
    }

    @Test
    fun `v2_1 - postReviewSurvey - 구매후기 등록 (기존 기능 확인, 서베이 없음) - OK`() {
        val prodNo = 100017825.toBigInteger()
        val imageAttachSeqList = mutableListOf<BigInteger>()

        listOf(
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile,
                getTbReviewAttachFile
        ).let {
            tbReviewAttachFileRepository.saveAll(it)
        }.forEach {
            imageAttachSeqList.add(it.attachSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReviewSurvey(73742548, "MW", 64528.toBigInteger(), getReviewRequestSurveyAnswer.copy(
                imageAttachSeqList = imageAttachSeqList,
                surveyAnswers = null
        ))

        tbReviewRepository.findAll()[0].also {
            assertEquals("", it.reviewContent)
            assertEquals("1379 content", it.content)
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(6, it.photoCount, "photoCount")
            assertEquals(10, it.totalPoint, "totalPoint")
            assertEquals(5, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(5, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
        tbReviewChannelProdInfoRepository.findByProdNoAndReviewChannel(prodNo, ReviewChannel.Constants.WMP)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(6, it.photoCount, "photoCount")
            assertEquals(10, it.totalPoint, "totalPoint")
            assertEquals(5, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(5, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
    }

    @Test
    fun `v2_1 - postReviewSurvey - 구매후기 등록 불가 - 질문은 있지만, isExposeReview == false 일때`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val dcateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        surveyTestData.setTbSurveyQuestionProductRating().also {
            surveyTestData.setTbSurveyQuestionCategoryMapping(dcateCd, it.questionSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
            this.dcateCd = dcateCd
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        try {
            // when
            // surveyAnswers is not empty
            productService.postReviewSurvey(73742548, "MW", 64528.toBigInteger(), getReviewRequestSurveyAnswer.copy(
                    content = "",
                    imageAttachSeqList = listOf()
            ))

            fail("ReviewCanNotWritableProductException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewCanNotWritableProductException::class.java, e::class.java)
        }

        try {
            // when
            // surveyAnswers is not null, but empty
            productService.postReviewSurvey(73742548, "MW", 64528.toBigInteger(), getReviewRequestSurveyAnswer.copy(
                    content = "",
                    imageAttachSeqList = listOf(),
                    surveyAnswers = listOf()
            ))

            fail("ReviewSurveyAnswerRequiredException 이 발생해야 한다.")
        } catch (e: Exception) {
            // then
            assertEquals(ReviewSurveyAnswerRequiredException::class.java, e::class.java)
        }
    }

    @Test
    fun `v2_1 - postReviewSurvey - 구매후기 등록 가능 - 질문은 있지만 isExposeReview == false 일때`() {
        // given
        val prodNo = 100017825.toBigInteger()
        val dcateCd = 4104849L

        surveyTestData.cleanUp()
        surveyTestData.setTbViewCategory()

        surveyTestData.setTbSurveyQuestionProductRating().also {
            surveyTestData.setTbSurveyQuestionCategoryMapping(dcateCd, it.questionSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            this.reviewDisp = ReviewExposeFlag.UnExpose
            this.dcateCd = dcateCd
        })
        tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
        })

        val mId: Long = 73742548
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            this.mId = mId
        })

        // when
        productService.postReviewSurvey(mId, "MW", 64528.toBigInteger(), getReviewRequestSurveyAnswer.copy(
                satisfaction = 2,
                content = "",
                imageAttachSeqList = listOf(),
                surveyAnswers = null
        ))

        tbReviewRepository.findByReviewMIdAndDelYn(mId, "N").also {
            assertEquals(1, it.count())
            assertEquals(64528.toBigInteger(), it[0].orderOptNo)
            assertEquals(2, it[0].orderSatisfaction)
        }

        tbReviewProdInfoRepository.findByProdNo(prodNo)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(0, it.photoCount, "photoCount")
            assertEquals(4, it.totalPoint, "totalPoint")
            assertEquals(2, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(2, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
        tbReviewChannelProdInfoRepository.findByProdNoAndReviewChannel(prodNo, ReviewChannel.Constants.WMP)?.let {
            assertEquals(prodNo, it.prodNo, "prodNo")
            assertEquals(1, it.totalReviewCount, "totalReviewCount")
            assertEquals(0, it.photoCount, "photoCount")
            assertEquals(4, it.totalPoint, "totalPoint")
            assertEquals(2, it.orderTotalPoint, "orderTotalPoint")
            assertEquals(2, it.shipTotalPoint, "shipTotalPoint")
            assertEquals(YnFlag.Const.N, it.delYn, "delYn")
        }
    }

    @Test
    fun `구매후기 등록시 부모상품 포함하여 tbReviewProdInfo가 저장 되어야한다`() {
        val prodNo = 100017825.toBigInteger()
        val parentProdNo = 1000.toBigInteger()

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
        })
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = parentProdNo
        })
        val tbViewOrderShippingInfo = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
            this.prodNo = prodNo
        })
        val tbViewOrderShippingInfo2 = tbViewOrderShippingInfoRepository.save(getTbViewOrderShippingInfo.apply {
            unreceivedReplyYn = null
            this.prodNo = parentProdNo
            this.orderOptNo = 123.toBigInteger()
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 73742548
        })

        productService.postReview(73742548, "MW", 64528.toBigInteger(), getReviewRequest.apply {
            imageAttachSeqList = listOf()
        }).apply {
            tbReviewRepository.findAll()[0].also {
                assertEquals("", it.reviewContent)
                assertEquals("1379 content", it.content)
            }
            tbReviewProdInfoRepository.findAll()[0].also {
                assertEquals(1, it.totalReviewCount)
                assertEquals(0, it.vodCount)
                assertEquals(10, it.totalPoint)
                assertEquals(0, it.photoCount)
            }
        }

        // 부모상품 리뷰 추가
        tbReviewRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()
        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = 73742548
            this.prodNo = parentProdNo
            this.attachCount = 3
            this.attachVodCount = 5
            this.totalSatisfaction = 5
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        productService.postReview(73742548, "MW", tbViewOrderShippingInfo.orderOptNo, getReviewRequest.apply {
            imageAttachSeqList = listOf()
        }).apply {
            tbReviewProdInfoRepository.findAll()[0].also {
                //부모상품 매핑 정보
                assertEquals(2, it.totalReviewCount)
                assertEquals(5, it.vodCount)
                assertEquals(15, it.totalPoint)
                assertEquals(3, it.photoCount)

                // 원상품 정보
                assertEquals(1, it.originTotalReviewCount)
                assertEquals(0, it.originVodCount)
                assertEquals(5, it.originOrderTotalPoint)
                assertEquals(0, it.originPhotoCount)
            }
        }

        // 상품-부모상품 관계가 아래와 같을 때
        // A-1,  A-2
        // 1, 2번이 CUD가 될시 원상품 A도 수정이되어야 한다.
        tbReviewRepository.deleteAllInBatch()
        tbReviewProdInfoRepository.deleteAllInBatch()

        tbReviewRepository.save(getTbReview.apply {
            this.reviewMId = 73742548
            this.prodNo = parentProdNo
            this.attachCount = 3
            this.attachVodCount = 5
            this.totalSatisfaction = 5
        })
        tbProdParentMappingRepository.save(DefaultObjectCreator.getTbProdParentMapping.apply {
            this.prodNo = prodNo
            this.parentProdNo = parentProdNo
        })
        productService.postReview(73742548, "MW", tbViewOrderShippingInfo.orderOptNo, getReviewRequest.apply {
            imageAttachSeqList = listOf()
        }).apply {
            tbReviewProdInfoRepository.findAll()[0].also {
                //부모상품 매핑 정보
                assertEquals(2, it.totalReviewCount)
                assertEquals(5, it.vodCount)
                assertEquals(15, it.totalPoint)
                assertEquals(3, it.photoCount)

                // 원상품 정보
                assertEquals(1, it.originTotalReviewCount)
                assertEquals(0, it.originVodCount)
                assertEquals(5, it.originOrderTotalPoint)
                assertEquals(0, it.originPhotoCount)
            }
        }.apply {
            // 부모 상품 리뷰 증가!
            productService.postReview(73742548, "MW", tbViewOrderShippingInfo2.orderOptNo, ReviewRequest(
                    satisfaction = 4,
                    content = "1379 content",
                    imageAttachSeqList = listOf()
            ))
        }.apply {
            tbReviewProdInfoRepository.findByProdNo(prodNo).also {
                //부모상품 매핑 정보
                assertEquals(3, it!!.totalReviewCount)
                assertEquals(5, it!!.vodCount)
                assertEquals(23, it!!.totalPoint)
                assertEquals(3, it!!.photoCount)

                // 원상품 정보
                assertEquals(1, it!!.originTotalReviewCount)
                assertEquals(0, it!!.originVodCount)
                assertEquals(5, it!!.originOrderTotalPoint)
                assertEquals(0, it!!.originPhotoCount)
            }
        }
    }

    @Test
    fun `구매후기 리스트 조회 - best리뷰 조회시 origin_review_count컬럼도 조회되어야 한다`() {
        val prodNo = 10001875.toBigInteger()

        tbReviewRepository.save(getTbReview).also {
            tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = it.reviewSeq!!
            })
        }

        tbReviewProdInfoRepository.save(getTbReviewProdInfo.apply {
            this.prodNo = prodNo
            this.totalReviewCount = 1
            this.photoCount = 0
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = prodNo
            reviewDisp = ReviewExposeFlag.UnExpose
        })

        tbUserRepository.save(getTbUser.apply {
            mId = 1345895
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1345895
        })

        productService.getBestReviews(0, prodNo, userAgentType = userAgentType).also {
            assertEquals(1, it.reviewList.reviewCount)
            assertEquals(1, it.reviewList.originReviewCount)
        }
    }

    @Test
    fun `postReview_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트123456789"
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productService.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트12345678",
                        listOf()
                ),
                preTrimmedContent
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 1.2F)
    }

    @Test
    fun `postReview_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productService.postReview(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewRequest(
                        5,
                        "테스트12345678",
                        listOf()
                )
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 1.1F)
    }

    @Test
    fun `postReviewSurvey_증복제거된후기로 점수가 계산되어야 한다`() {
        // given
        val preTrimmedContent = "테스트123456789"
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productService.postReviewSurvey(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewSurveyRequest(
                        5,
                        "테스트12345678",
                        listOf(),
                        null
                ),
                preTrimmedContent
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 1.2F)
    }

    @Test
    fun `postReviewSurvey_증복제거된후기를 파라미터로 안넘겨주면 원본후기로 점수가 계산되어야 한다`() {
        // given
        val memberInfo = givenMember(100)
        givenProd(100.toBigInteger())
        val orderInfo = givenOrder(memberInfo.mId, 100.toBigInteger())

        // when
        productService.postReviewSurvey(
                memberInfo.mId,
                "APP",
                orderInfo.orderOptNo,
                ReviewSurveyRequest(
                        5,
                        "테스트12345678",
                        listOf(),
                        null
                )
        )

        // then
        val tbReview = tbReviewRepository.findByOrderOptNo(orderInfo.orderOptNo)!!
        assert(tbReview.score == 1.1F)
    }
}
