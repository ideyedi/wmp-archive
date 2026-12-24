package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewReport
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicProdInfo
import com.wemakeprice.review.common.ReviewDtoConverter
import com.wemakeprice.review.common.ReviewUtil.getRoutedProfileImageUrl
import com.wemakeprice.review.common.ReviewUtil.getRoutedReviewImageUrl
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.common.enums.WmpUserAgentType
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit4.SpringRunner
import java.math.BigInteger
import java.time.LocalDate
import kotlin.test.assertEquals

@RunWith(SpringRunner::class)
@SpringBootTest
class TbReviewRepositoryTest {
    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbViewBasicProdInfoRepository: TbViewBasicProdInfoRepository

    @Autowired
    private lateinit var reviewDtoConverter: ReviewDtoConverter

    private val reviewerMId = 11936338L
    private val reviewProdNo = 10001875.toBigInteger()
    private var userAgentCd = WmpUserAgentType.PC.code

    private val getTbReview
        get() = DefaultObjectCreator.getTbReview.apply {
            reviewMId = 11936338
        }

    private val getTbReviewAttachFile
        get() = DefaultObjectCreator.getTbReviewAttachFile.apply {
            attachSeq = 1.toBigInteger()
            reviewSeq = 1.toBigInteger()
            attachUrl = "https://internal.example.com/review/origin_url.jpg"
            attachSize = 1000
            attachWidth = 500
            attachHeight = 500
            thumbPcUrl = "https://internal.example.com/review/pc_url.jpg"
            thumbPcSize = 800
            thumbPcWidth = 450
            thumbPcHeight = 450
            thumbMobileUrl = "https://internal.example.com/review/thumb_url.jpg"
            thumbMobileSize = 600
            thumbMobileWidth = 200
            thumbMobileHeight = 200
            delYn = YnFlag.Const.N
            regDate = "2019-11-19 18:52:30".toDate()
            modifyDate = "2019-11-19 18:52:30".toDate()
        }

    private val getTbUserRankingDaily
        get() = DefaultObjectCreator.getTbUserRankingDaily.apply {
            mId = 11936338
        }

    @Before
    fun setUp() {
        tbReviewRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
    }

    @Test
    fun `데이터가 없으면 빈 배열이 리턴되어야 한다`() {
        assertEquals(0,
                     tbReviewRepository.searchByProdNo(0.toBigInteger(),
                                                       Review20SortType.BEST,
                                                       Review20ViewScoreType.TOTAL,
                                                       0,
                                                       10).count())
    }

    @Test
    fun `삭제된 이미지는 노출되어선 안된다`() {
        mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.score = 10.5F
                tbReviewRepository.save(it)
            }.also {
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.delYn = YnFlag.Const.Y
                    attachFile.attachUrl = "https://internal.example.com/review/old.jpg"
                })
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.attachWidth = 250
                    attachFile.attachHeight = 300
                    attachFile.regDate = "2019-11-20 18:52:30".toDate()
                })
            })
        }

        listOf(11936338L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(1, reviewResponses.count())
                    assertEquals(1, reviewResponses[0].reviewImages.count())
                }
    }

    @Test
    fun `리뷰만 있고 아무것도 없을 때 - 리뷰 데이터를 제외한 랭킹 등 모든 것이 null 로 리턴되어야 한다`() {
        getTbReview.also {
            tbReviewRepository.save(it)

            listOf(11936338L).forEach {
                tbUserRepository.save(getTbUser.apply {
                    mId = it
                    exposeNameYn = YnFlag.Const.N
                    nickname = "유저입니다"
                })
                tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                    mId = it
                })
            }

            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                this.prodNo = reviewProdNo
            })
        }.also {
            tbReviewRepository.searchByProdNo(reviewProdNo,
                                              Review20SortType.BEST,
                                              Review20ViewScoreType.TOTAL,
                                              0,
                                              10)
                    .let {
                        reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                    }
                    .also { reviewResponses ->
                        assertEquals(1, reviewResponses.count())
                        assertEquals(it.reviewSeq, reviewResponses[0].reviewSeq)
                        assertEquals("유저입니다", reviewResponses[0].userName)
                        assertEquals(false, reviewResponses[0].isBlind)
                        assertEquals(true, reviewResponses[0].isMine)
                        assertEquals(false, reviewResponses[0].isHelpful)
                        assertEquals(false, reviewResponses[0].isUnhelpful)
                        assertEquals(false, reviewResponses[0].isWithdraw)
                        assertEquals(getRoutedProfileImageUrl("test.jpg", 1), reviewResponses[0].profileImageUri)
                        assertEquals(3, reviewResponses[0].satisfaction)
                        assertEquals("2019-11-19 18:52:30".toDate(), reviewResponses[0].reviewDate)
                        assertEquals(null, reviewResponses[0].badge.userRanking)
                        assertEquals(null, reviewResponses[0].badge.sortedBadge)
                        assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", reviewResponses[0].reviewContent)
                        assertEquals(1, reviewResponses[0].helpfulCount)
                        assertEquals(0, reviewResponses[0].reviewImages.count())
                    }
        }
    }

    @Test
    fun `리뷰 점수 정렬, 체험단 배지 테스트 - 베스트순일 경우 점수 desc 정렬, 체험단 여부에 따른 배지 노출이 있어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.score = 1F
                it.experienceGroupYn = YnFlag.Const.Y
                it.reviewUserName = "꼴등유저"
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.score = 10F
                it.experienceGroupYn = YnFlag.Const.N
                it.reviewUserName = "일등유저"
                it.orderSatisfaction = 2
                it.reviewMId = 1111
                tbReviewRepository.save(it)
            })
            add(getTbReview.also {
                it.score = 4F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            }.also {
                tbReviewReportRepository.save(getTbReviewReport.also { report ->
                    report.reviewSeq = it.reviewSeq!!
                    report.reportMId = it.reviewMId
                    report.delYn = YnFlag.Const.Y
                })
                tbReviewReportRepository.save(getTbReviewReport.also { report ->
                    report.reviewSeq = it.reviewSeq!!
                    report.reportMId = it.reviewMId
                    report.delYn = YnFlag.Const.N
                })
            })
        }

        listOf(11936338L, 1111L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
                exposeNameYn = YnFlag.Const.N
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())
                    assertEquals(reviews[1].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals("테스터", reviewResponses[0].userName)
                    assertEquals(false, reviewResponses[0].isBlind)
                    assertEquals(false, reviewResponses[0].isMine)
                    assertEquals(false, reviewResponses[0].isHelpful)
                    assertEquals(false, reviewResponses[0].isUnhelpful)
                    assertEquals(false, reviewResponses[0].isWithdraw)
                    assertEquals(getRoutedProfileImageUrl("test.jpg", 1), reviewResponses[0].profileImageUri)
                    assertEquals(2, reviewResponses[0].satisfaction)
                    assertEquals("2019-11-19 18:52:30".toDate(), reviewResponses[0].reviewDate)
                    assertEquals(null, reviewResponses[0].badge.userRanking)
                    assertEquals(null, reviewResponses[0].badge.sortedBadge)
                    assertEquals(0, reviewResponses[0].reviewImages.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals("테스터", reviewResponses[2].userName)
                    assertEquals(false, reviewResponses[2].isBlind)
                    assertEquals(true, reviewResponses[2].isMine)
                    assertEquals(false, reviewResponses[2].isHelpful)
                    assertEquals(false, reviewResponses[2].isUnhelpful)
                    assertEquals(false, reviewResponses[2].isWithdraw)
                    assertEquals(getRoutedProfileImageUrl("test.jpg", 3), reviewResponses[2].profileImageUri)
                    assertEquals(1, reviewResponses[2].satisfaction)
                    assertEquals("2019-11-19 18:52:30".toDate(), reviewResponses[2].reviewDate)
                    assertEquals(null, reviewResponses[2].badge.userRanking)
                    assertEquals(0, reviewResponses[2].reviewImages.count())
                }
    }

    @Test
    fun `리뷰 이미지 불러오기 및 정렬 테스트 - 베스트순|최신순 desc, 이미지 asc 정렬이 되어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            add(getTbReview.also {
                it.score = 10.5F
                tbReviewRepository.save(it)
            }.also {
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.sortNo = 1
                    attachFile.attachUrl = "https://internal.example.com/review/old.jpg"
                })
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.sortNo = 2
                    attachFile.attachUrl = "https://internal.example.com/review/origin_url.jpg"
                    attachFile.attachWidth = 250
                    attachFile.attachHeight = 300
                })
            })

            add(getTbReview.also {
                tbReviewRepository.save(it)
            }.also {
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.sortNo = 1
                    attachFile.attachUrl = "https://internal.example.com/review/latest.jpg"
                })
            })
        }

        listOf(11936338L).forEach {
            tbUserRepository.save(getTbUser.apply {
                exposeNameYn = YnFlag.Const.N
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(2, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals("테스터", reviewResponses[0].userName)
                    assertEquals(false, reviewResponses[0].isBlind)
                    assertEquals(true, reviewResponses[0].isMine)
                    assertEquals(false, reviewResponses[0].isHelpful)
                    assertEquals(false, reviewResponses[0].isUnhelpful)
                    assertEquals(false, reviewResponses[0].isWithdraw)
                    assertEquals(getRoutedProfileImageUrl("test.jpg", 1), reviewResponses[0].profileImageUri)
                    assertEquals(3, reviewResponses[0].satisfaction)
                    assertEquals("2019-11-19 18:52:30".toDate(), reviewResponses[0].reviewDate)
                    assertEquals(null, reviewResponses[0].badge.userRanking)
                    assertEquals(null, reviewResponses[0].badge.sortedBadge)
                    assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", reviewResponses[0].reviewContent)
                    assertEquals(1, reviewResponses[0].helpfulCount)
                    assertEquals(2, reviewResponses[0].reviewImages.count())
                    assertEquals(getRoutedReviewImageUrl("old.jpg", 1), reviewResponses[0].reviewImages[0].uri)
                    assertEquals(500, reviewResponses[0].reviewImages[0].width)
                    assertEquals(500, reviewResponses[0].reviewImages[0].height)
                    assertEquals(getRoutedReviewImageUrl("origin_url.jpg", 2), reviewResponses[0].reviewImages[1].uri)
                    assertEquals(250, reviewResponses[0].reviewImages[1].width)
                    assertEquals(300, reviewResponses[0].reviewImages[1].height)

                    assertEquals(reviews[1].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals("테스터", reviewResponses[1].userName)
                    assertEquals(false, reviewResponses[1].isBlind)
                    assertEquals(true, reviewResponses[1].isMine)
                    assertEquals(false, reviewResponses[1].isHelpful)
                    assertEquals(false, reviewResponses[1].isUnhelpful)
                    assertEquals(false, reviewResponses[1].isWithdraw)
                    assertEquals(getRoutedProfileImageUrl("test.jpg", 2), reviewResponses[1].profileImageUri)
                    assertEquals(3, reviewResponses[1].satisfaction)
                    assertEquals("2019-11-19 18:52:30".toDate(), reviewResponses[1].reviewDate)
                    assertEquals(null, reviewResponses[1].badge.userRanking)
                    assertEquals(null, reviewResponses[1].badge.sortedBadge)
                    assertEquals("당신이 떠나시던 그 날은 그렇게 비가 왔어요", reviewResponses[1].reviewContent)
                    assertEquals(1, reviewResponses[1].helpfulCount)
                    assertEquals(1, reviewResponses[1].reviewImages.count())
                    assertEquals(getRoutedReviewImageUrl("latest.jpg", 1),
                                 reviewResponses[1].reviewImages[0].uri)
                    assertEquals(500, reviewResponses[1].reviewImages[0].width)
                    assertEquals(500, reviewResponses[1].reviewImages[0].height)
                }
    }

    @Test
    fun `리뷰 이미지 불러오기 및 정렬 테스트 - 이미지 정렬이 되어야 한다`() {
        val reviews = mutableListOf<TbReview>().also {
            it.add(tbReviewRepository.save(getTbReview.apply {
                score = 10.5F
            }))
            it.add(tbReviewRepository.save(getTbReview))
        }

        tbUserRepository.save(getTbUser)
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = reviewerMId
        })

        val reviewAttachSeqs = mutableListOf<BigInteger>().also {
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[0].reviewSeq!!
                sortNo = 2
            }).attachSeq!!)
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[0].reviewSeq!!
                sortNo = 1
            }).attachSeq!!)
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[0].reviewSeq!!
                sortNo = 3
            }).attachSeq!!)
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[1].reviewSeq!!
                sortNo = 3
            }).attachSeq!!)
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[1].reviewSeq!!
                sortNo = 1
            }).attachSeq!!)
            it.add(tbReviewAttachFileRepository.save(getTbReviewAttachFile.apply {
                reviewSeq = reviews[1].reviewSeq!!
                sortNo = 2
            }).attachSeq!!)
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(2, reviewResponses.size)
                    assertEquals(3, reviewResponses[0].reviewImages.size)
                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviewAttachSeqs[1], reviewResponses[0].reviewImages[0].attachSeq)
                    assertEquals(reviewAttachSeqs[0], reviewResponses[0].reviewImages[1].attachSeq)
                    assertEquals(reviewAttachSeqs[2], reviewResponses[0].reviewImages[2].attachSeq)
                    assertEquals(3, reviewResponses[1].reviewImages.size)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviewAttachSeqs[4], reviewResponses[1].reviewImages[0].attachSeq)
                    assertEquals(reviewAttachSeqs[5], reviewResponses[1].reviewImages[1].attachSeq)
                    assertEquals(reviewAttachSeqs[3], reviewResponses[1].reviewImages[2].attachSeq)
                }
    }

    @Test
    fun `배지, 내 리뷰 테스트 - 리뷰어 mid와 검색하는 mid가 같으면 isMine 값이 true, 랭킹 배지는 등수에 따라 노출, 순서가 필요한 배지는 순서가 보장되어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.also { user ->
                    user.exposeNameYn = YnFlag.Const.N
                })
            }.also {
                tbUserRankingDailyRepository.save(getTbUserRankingDaily.also { userRanking ->
                    userRanking.ranking = 1
                })
                tbUserRankingDailyRepository.save(getTbUserRankingDaily.also { userRanking ->
                    userRanking.ranking = 3
                    userRanking.rankingDate = LocalDate.now().minusDays(1).toDate()
                })
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.also { user ->
                    user.mId = it.reviewMId
                    user.exposeNameYn = YnFlag.Const.Y
                })
            }.also {
                tbUserRankingDailyRepository.save(getTbUserRankingDaily.also { userRanking ->
                    userRanking.mId = it.reviewMId
                    userRanking.ranking = 4
                })
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.also { user ->
                    user.mId = it.reviewMId
                    user.exposeNameYn = YnFlag.Const.N
                })
            }.also {
                tbUserRankingDailyRepository.save(getTbUserRankingDaily.also { userRanking ->
                    userRanking.mId = it.reviewMId
                    userRanking.ranking = 55
                })
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            }.also {
                tbUserRepository.save(getTbUser.also { user ->
                    user.mId = it.reviewMId
                    user.exposeNameYn = YnFlag.Const.Y
                })
            }.also {
                tbUserRankingDailyRepository.save(getTbUserRankingDaily.also { userRanking ->
                    userRanking.mId = it.reviewMId
                    userRanking.ranking = 1008
                })
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            })
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11936338
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 111111
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 1111111
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 111112
        })

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(5, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(true, reviewResponses[0].isMine)
                    assertEquals("top1", reviewResponses[0].badge.userRanking)
                    assertEquals(null, reviewResponses[0].badge.sortedBadge)

                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(false, reviewResponses[1].isMine)
                    assertEquals("top100", reviewResponses[1].badge.userRanking)

                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals(false, reviewResponses[2].isMine)
                    assertEquals("top4", reviewResponses[2].badge.userRanking)
                    assertEquals(false, reviewResponses[2].badge.hasRealName)

                    assertEquals(reviews[3].reviewSeq, reviewResponses[3].reviewSeq)
                    assertEquals(false, reviewResponses[3].isMine)
                    assertEquals(null, reviewResponses[3].badge.userRanking)
                    assertEquals(false, reviewResponses[3].badge.hasRealName)

                    assertEquals(reviews[4].reviewSeq, reviewResponses[4].reviewSeq)
                    assertEquals(true, reviewResponses[4].isMine)
                    assertEquals("top1", reviewResponses[4].badge.userRanking)
                }
    }

    @Test
    fun `sortType 에 따라 베스트순, 최신순이 바뀌어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                tbReviewRepository.save(it)
            })
        }

        listOf(11936338L, 111111L, 1111111L, 111112L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        // 베스트순 정렬
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(5, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[3].reviewSeq)
                    assertEquals(reviews[4].reviewSeq, reviewResponses[4].reviewSeq)
                }

        // 최신순 정렬
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(5, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[3].reviewSeq)
                    assertEquals(reviews[0].reviewSeq, reviewResponses[4].reviewSeq)
                }
    }

    @Test
    fun `viewScoreType 에 따라 검색 결과가 바뀌어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                it.regDate = "2019-11-15 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                it.regDate = "2019-11-18 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
        }

        listOf(11936338L, 111111L, 1111111L, 111112L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        // total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(5, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[3].reviewSeq)
                    assertEquals(reviews[4].reviewSeq, reviewResponses[4].reviewSeq)
                }

        // 1점 - 베스트순 정렬
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.SCORE1,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[4].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // 1점 - 최신순 정렬
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.SCORE1,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[0].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // 4점 - 없음
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.SCORE4,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(0, reviewResponses.count())
                }

        // 5점
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.SCORE5,
                                          0,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(1, reviewResponses.count())

                    assertEquals(reviews[3].reviewSeq, reviewResponses[0].reviewSeq)
                }
    }

    @Test
    fun `limit 에 따라 검색 결과가 바뀌어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 2
                tbReviewRepository.save(it)
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 5
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
        }

        listOf(11936338L, 111111L, 1111111L, 111112L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        // 10 - best - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          10)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(5, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[3].reviewSeq)
                    assertEquals(reviews[4].reviewSeq, reviewResponses[4].reviewSeq)
                }

        // 3 - best - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // 3 - recently - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // 3 - recently - score1
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.SCORE1,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[0].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // 3 - recently - score1
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.SCORE5,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(1, reviewResponses.count())

                    assertEquals(reviews[3].reviewSeq, reviewResponses[0].reviewSeq)
                }
    }

    @Test
    fun `offset 에 따라 검색 결과가 바뀌어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 3
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.orderSatisfaction = 1
                tbReviewRepository.save(it)
            })
        }

        listOf(11936338L, 111111L, 1111111L, 111112L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }

        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        // review[0].reviewSeq - 2 - best - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          2,
                                          2)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(2, reviewResponses.count())

                    assertEquals(reviews[1].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[1].reviewSeq)
                }

        // review[0].reviewSeq - 3 - best - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // review[3].reviewSeq - 3 - recently - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[3].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[2].reviewSeq)
                }

        // review[3].reviewSeq - 3 - recently - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.TOTAL,
                                          2,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(2, reviewResponses.count())

                    assertEquals(reviews[1].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[0].reviewSeq, reviewResponses[1].reviewSeq)
                }

        // review[1].reviewSeq - 3 - recently - score1
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.RECENTLY,
                                          Review20ViewScoreType.SCORE1,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[4].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                }
    }

    @Test
    fun `attachfile 이 있을 때 올바른 개수가 리턴되어야 한다`() {
        val reviews = mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                it.totalSatisfaction = 1
                it.regDate = "2019-11-18 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                it.totalSatisfaction = 1
                it.regDate = "2019-11-25 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 2
                it.regDate = "2019-11-19 18:52:30".toDate()
                tbReviewRepository.save(it)
            }.also {
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.attachUrl = "https://internal.example.com/review/old.jpg"
                })
                tbReviewAttachFileRepository.save(getTbReviewAttachFile.also { attachFile ->
                    attachFile.reviewSeq = it.reviewSeq!!
                    attachFile.regDate = "2019-11-20 18:52:30".toDate()
                })
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 5
                it.regDate = "2019-11-21 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 1
                it.regDate = "2019-11-23 18:52:30".toDate()
                tbReviewRepository.save(it)
            })
        }

        listOf(11936338L, 111111L, 1111111L, 111112L).forEach {
            tbUserRepository.save(getTbUser.apply {
                mId = it
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it
            })
        }
        tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
            this.prodNo = reviewProdNo
        })

        // 3 - best - total
        tbReviewRepository.searchByProdNo(reviewProdNo,
                                          Review20SortType.BEST,
                                          Review20ViewScoreType.TOTAL,
                                          1,
                                          3)
                .let {
                    reviewDtoConverter.convertEntityToReviewDto(reviewerMId, it, userAgentCd)
                }
                .also { reviewResponses ->
                    assertEquals(3, reviewResponses.count())

                    assertEquals(reviews[0].reviewSeq, reviewResponses[0].reviewSeq)
                    assertEquals(reviews[2].reviewSeq, reviewResponses[1].reviewSeq)
                    assertEquals(reviews[1].reviewSeq, reviewResponses[2].reviewSeq)
                }
    }

    @Test
    fun `prodNo 가 없으면 빈 배열이 리턴되어야 한다`() {
        mutableListOf<TbReview>().apply {
            // 0번 리뷰
            add(getTbReview.also {
                it.score = 10.5F
                it.experienceGroupYn = YnFlag.Const.N
                it.totalSatisfaction = 1
                it.regDate = "2019-11-15 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 1번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111111
                it.score = 10.3F
                it.experienceGroupYn = YnFlag.Const.N
                it.totalSatisfaction = 1
                it.regDate = "2019-11-18 18:52:30".toDate()
                tbReviewRepository.save(it)
            })

            // 2번 리뷰
            add(getTbReview.also {
                it.reviewMId = 1111111
                it.score = 10.4F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 2
                tbReviewRepository.save(it)
            })

            // 3번 리뷰
            add(getTbReview.also {
                it.reviewMId = 111112
                it.score = 10.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 5
                tbReviewRepository.save(it)
            })

            // 4번 리뷰
            add(getTbReview.also {
                it.score = 9.0F
                it.experienceGroupYn = YnFlag.Const.Y
                it.totalSatisfaction = 1
                tbReviewRepository.save(it)
            })
        }
    }

    @Test
    fun `상품명, 옵션명은 양 끝이 trim 되어야 한다`() {
        tbReviewRepository.save(getTbReview.apply {
            prodNm = " 아이고 배야 내 배꼽 어디갔지  "
            optTitle = "  여기 내 배꼽 떨어져 있었네 "
        }).also {
            tbUserRepository.save(getTbUser.apply {
                mId = it.reviewMId
            })
            tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
                mId = it.reviewMId
            })
            tbViewBasicProdInfoRepository.save(getTbViewBasicProdInfo.apply {
                this.prodNo = it.prodNo
            })
        }.also { tbReview ->
            tbReviewRepository.searchByProdNo(tbReview.prodNo,
                                              Review20SortType.RECENTLY,
                                              Review20ViewScoreType.TOTAL,
                                              0,
                                              10)
                    .let {
                        reviewDtoConverter.convertEntityToReviewDto(tbReview.reviewMId, it, userAgentCd)
                    }
                    .also {
                        assertEquals("아이고 배야 내 배꼽 어디갔지", it[0].productName)
                        assertEquals("여기 내 배꼽 떨어져 있었네", it[0].optionName)
                    }
        }
    }
}