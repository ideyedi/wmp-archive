package com.wemakeprice.review.api.user.v4

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.doNothing
import com.wemakeprice.review.DefaultObjectCreator.getTbRecommendUser
import com.wemakeprice.review.DefaultObjectCreator.getTbReview
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewAttachFile
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewReport
import com.wemakeprice.review.DefaultObjectCreator.getTbTopic
import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbUserBan
import com.wemakeprice.review.DefaultObjectCreator.getTbUserFollow
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.api.review.v4.ReviewServiceV4
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.api.topic.v4.dto.FilterChipType
import com.wemakeprice.review.api.topic.v4.dto.TopicRequest
import com.wemakeprice.review.common.MessageService
import com.wemakeprice.review.config.RedisCacheConfig
import com.wemakeprice.review.dao.wmp_review.entity.TbReview
import com.wemakeprice.review.dao.wmp_review.entity.TbUser
import com.wemakeprice.review.dao.wmp_review.entity.TbUserFollow
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.lib.ReviewCryptoUtil
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.toDate
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.runner.RunWith
import org.mockito.AdditionalAnswers
import org.mockito.BDDMockito.given
import org.mockito.Mockito.mock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.test.context.junit4.SpringRunner
import org.springframework.test.util.ReflectionTestUtils
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail


@Category(TestV4::class)
@RunWith(SpringRunner::class)
@SpringBootTest
class UserFollowServiceTest {
    @Autowired
    private lateinit var userFollowService: UserFollowService

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbRecommendUserRepository: TbRecommendUserRepository

    @Autowired
    private lateinit var tbUserFollowRepository: TbUserFollowRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewAttachFileRepository: TbReviewAttachFileRepository

    @Autowired
    private lateinit var tbTopicRepository: TbTopicRepository

    @Autowired
    private lateinit var tbUserBanRepository: TbUserBanRepository

    @Autowired
    private lateinit var tbReviewReportRepository: TbReviewReportRepository

    @Autowired
    private lateinit var reviewServiceV4: ReviewServiceV4

    @Autowired
    private lateinit var redisCacheManager: RedisCacheManager

    @MockBean
    private lateinit var messageService: MessageService

    @Before
    fun setUp() {
        doNothing().`when`(messageService).sendMessageNewFeed(any())
        doNothing().`when`(messageService).sendMessageFollow(any())

        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbRecommendUserRepository.deleteAllInBatch()
        tbUserFollowRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewAttachFileRepository.deleteAllInBatch()
        tbTopicRepository.deleteAllInBatch()
        tbUserBanRepository.deleteAllInBatch()
        tbReviewReportRepository.deleteAllInBatch()

        redisCacheManager.getCache(RedisCacheConfig.COMMON_FIRST_REVIEW_SEQ_CACHE_KEY)?.clear()

        println(">>> END setUp()")
    }

    fun setBasicUserData(): List<TbUser> {
        val tbMembers = listOf(
                getTbViewBasicMemberInfo.apply {
                    mId = 1
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 2
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 3
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 4
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 5
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 6
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 7
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 8
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 9
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 10
                },
                getTbViewBasicMemberInfo.apply {
                    mId = 11
                }
        ).also {
            tbViewBasicMemberInfoRepository.saveAll(it)
        }

        return tbMembers.map {
            getTbUser.apply {
                mId = it.mId
            }
        }.let {
            tbUserRepository.saveAll(it)
        }.also {
            println(">>> END setBasicUserData()")
        }
    }

    @Test
    fun `추천사용자 + 나의 팔로잉 유저 - 첨부파일 있는 리뷰가 등록된 유저만 노출`() {
        // given
        val tbUsers: List<TbUser> = setBasicUserData()

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                },
                getTbRecommendUser.apply {
                    user = tbUsers[2]
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[3].mId
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[4].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        listOf(getTbReview.apply {
            reviewMId = tbRecommendUsers[0].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 0
        }, getTbReview.apply {
            reviewMId = tbRecommendUsers[1].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)
        }

        listOf(getTbReview.apply {
            reviewMId = tbUserFollowers[0].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 0
        }, getTbReview.apply {
            reviewMId = tbUserFollowers[1].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)
        }

        // then
        userFollowService.getChannelFollowings(tbUsers[0].mId, true).also {
            assertEquals(2, it.size)
            assertEquals(tbRecommendUsers[1].user.mId, it[0].mId)
            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mId)
            assertEquals(tbReviews[1].reviewSeq, it[0].feed?.reviewSeq)
            assertEquals(tbReviews[3].reviewSeq, it[1].feed?.reviewSeq)
        }
    }

    @Test
    fun `추천사용자 max 6개`() {
        // given
        val tbUsers = setBasicUserData()

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                    priority = 1
                },
                getTbRecommendUser.apply {
                    user = tbUsers[2]
                    priority = 2
                },
                getTbRecommendUser.apply {
                    user = tbUsers[3]
                    priority = 3
                },
                getTbRecommendUser.apply {
                    user = tbUsers[4]
                    priority = 4
                },
                getTbRecommendUser.apply {
                    user = tbUsers[5]
                    priority = 5
                },
                getTbRecommendUser.apply {
                    user = tbUsers[6]
                    priority = 6
                },
                getTbRecommendUser.apply {
                    user = tbUsers[7]
                    priority = 7
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[8].mId
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[9].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        tbRecommendUsers.forEach {
            getTbReview.apply {
                reviewMId = it.user.mId
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        tbUserFollowers.forEach {
            getTbReview.apply {
                reviewMId = it.mIdFollow
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        // then
        userFollowService.getChannelFollowings(tbUsers[0].mId, true).also {
            assertEquals(8, it.size)
            assertEquals(tbRecommendUsers[0].user.mId, it[0].mId)
            assertEquals(tbRecommendUsers[1].user.mId, it[1].mId)
            assertEquals(tbRecommendUsers[2].user.mId, it[2].mId)
            assertEquals(tbRecommendUsers[3].user.mId, it[3].mId)
            assertEquals(tbRecommendUsers[4].user.mId, it[4].mId)
            assertEquals(tbRecommendUsers[5].user.mId, it[5].mId)
            assertEquals(tbUserFollowers[1].mIdFollow, it[6].mId)
            assertEquals(tbUserFollowers[0].mIdFollow, it[7].mId)
        }
    }

    @Test
    fun `추천사용자 같은 구좌 여러개면 랜덤 1개 노출 + 중복 제거`() {
        // given
        val tbUsers = setBasicUserData()

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                    priority = 2
                },
                getTbRecommendUser.apply {
                    user = tbUsers[2]
                    priority = 1
                },
                getTbRecommendUser.apply {
                    user = tbUsers[3]
                    priority = 2
                },
                getTbRecommendUser.apply {
                    user = tbUsers[4]
                    priority = 1
                },
                getTbRecommendUser.apply {
                    user = tbUsers[5]
                    priority = 1
                },
                getTbRecommendUser.apply {
                    user = tbUsers[6]
                    priority = 3
                },
                getTbRecommendUser.apply {
                    user = tbUsers[7]
                    priority = 4
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[2].mId
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[3].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        tbRecommendUsers.forEach {
            getTbReview.apply {
                reviewMId = it.user.mId
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        tbUserFollowers.forEach {
            getTbReview.apply {
                reviewMId = it.mIdFollow
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        // then
        userFollowService.getChannelFollowings(tbUsers[0].mId, true).also {
            assertEquals(6, it.size)
            assertTrue(listOf(tbRecommendUsers[1].user.mId,
                              tbRecommendUsers[3].user.mId,
                              tbRecommendUsers[4].user.mId).contains(it[0].mId))
            assertTrue(listOf(tbRecommendUsers[0].user.mId, tbRecommendUsers[2].user.mId).contains(it[1].mId))
            assertEquals(tbRecommendUsers[5].user.mId, it[2].mId)
            assertEquals(tbUserFollowers[1].mIdFollow, it[4].mId)
            assertEquals(tbUserFollowers[0].mIdFollow, it[5].mId)
        }
    }

    @Test
    fun `추천사용자 목록 - 이미 내가 팔로우하는 사용자는 비노출`() {
        // given
        val tbUsers = setBasicUserData()

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                    priority = 1
                },
                getTbRecommendUser.apply {
                    user = tbUsers[3]
                    priority = 2
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[2].mId
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[3].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        tbRecommendUsers.forEach {
            getTbReview.apply {
                reviewMId = it.user.mId
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        tbUserFollowers.forEach {
            getTbReview.apply {
                reviewMId = it.mIdFollow
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        // then
        userFollowService.getChannelFollowings(tbUsers[0].mId, true).also {
            assertEquals(3, it.size)
            assertEquals(tbRecommendUsers[0].user.mId, it[0].mId)
            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mId)
            assertEquals(tbUserFollowers[0].mIdFollow, it[2].mId)
        }
    }

    @Test
    fun `팔로잉 목록 - 최신글 안읽은 사용자 우선 정렬`() {
        // given
        val tbUsers = setBasicUserData()

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[2].mId
                    latestRead = 1
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[3].mId
                    latestRead = 0
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        tbRecommendUsers.forEach {
            getTbReview.apply {
                reviewMId = it.user.mId
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        tbUserFollowers.forEach {
            getTbReview.apply {
                reviewMId = it.mIdFollow
                regDate = LocalDateTime.now().toDate()
                attachVodCount = 1
            }.also {
                tbReviewRepository.save(it)
                tbReviews.add(it)
            }
        }

        // then
        userFollowService.getChannelFollowings(tbUsers[0].mId, true).also {
            assertEquals(3, it.size)
            assertEquals(tbRecommendUsers[0].user.mId, it[0].mId)
            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mId)
            assertEquals(true, it[1].hasNew)
            assertEquals(tbUserFollowers[0].mIdFollow, it[2].mId)
            assertEquals(false, it[2].hasNew)
        }
    }

    @Test
    fun `팔로우 읽음 처리`() {
        val tbUsers = setBasicUserData()

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[2].mId
                    latestRead = 0
                },
                getTbUserFollow.apply {
                    mId = tbUsers[0].mId
                    mIdFollow = tbUsers[3].mId
                    latestRead = 1
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        tbUserFollowRepository.findAll().also {
            assertEquals(tbUserFollowers[0].mIdFollow, it[0].mIdFollow)
            assertEquals(0, it[0].latestRead)

            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mIdFollow)
            assertEquals(1, it[1].latestRead)
        }

        userFollowService.putLatestRead(tbUserFollowers[0].mId, ReviewCryptoUtil.encrypt(tbUserFollowers[0].mIdFollow))
                .also {
                    assertTrue(it.isSuccess)
                }
        userFollowService.putLatestRead(tbUserFollowers[1].mId, ReviewCryptoUtil.encrypt(tbUserFollowers[1].mIdFollow))
                .also {
                    assertTrue(it.isSuccess)
                }

        // user_follow 에 없는 사용자는 응답에 false (에러 처리는 하지 않는다)
        userFollowService.putLatestRead(tbUsers[1].mId, ReviewCryptoUtil.encrypt(tbUserFollowers[1].mIdFollow))
                .also {
                    assertFalse(it.isSuccess)
                }

        tbUserFollowRepository.findAll().also {
            assertEquals(tbUserFollowers[0].mIdFollow, it[0].mIdFollow)
            assertEquals(1, it[0].latestRead)

            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mIdFollow)
            assertEquals(1, it[1].latestRead)
        }
    }

    @Test
    fun `리뷰 등록시 새글 읽지 않음 저장`() {
        // given
        val tbMemberInfo = tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply { mId = 10L },
                getTbViewBasicMemberInfo.apply { mId = 20L }
        ))

        val tbUser = tbMemberInfo.map {
            getTbUser.apply {
                mId = it.mId
            }
        }.also { tbUserRepository.saveAll(it) }

        val topic = tbTopicRepository.save(getTbTopic)

        // 특정 사용자의 팔로잉으로 등록
        val tbUserFollow = tbUserFollowRepository.save(getTbUserFollow.apply {
            mIdFollow = tbUser[0].mId
            latestRead = 1
        })

        tbUserFollowRepository.findByMIdAndMIdFollow(tbUserFollow.mId, tbUser[0].mId).also {
            assertEquals(1, it!!.latestRead)
        }

        // when
        // 팔로워가 있는 사용자가 리뷰 작성
        val tbReviewAttachFile =
                tbReviewAttachFileRepository.saveAll(listOf(getTbReviewAttachFile, getTbReviewAttachFile))
        reviewServiceV4.postGeneral(tbUser[0].mId, "APP",
                                    ReviewRequestV4(5,
                                                    "테스트",
                                                    listOf(tbReviewAttachFile[0].attachSeq!!),
                                                    listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC))))
        // 팔로워가 없는 사용자가 리뷰 작성
        reviewServiceV4.postGeneral(tbUser[1].mId, "APP",
                                    ReviewRequestV4(5,
                                                    "테스트",
                                                    listOf(tbReviewAttachFile[1].attachSeq!!),
                                                    listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC))))

        // then
        tbReviewRepository.findAll().also {
            assertEquals(2, it.size)
            assertEquals(tbUser[0].mId, it[0].reviewMId)
            assertEquals(tbUser[1].mId, it[1].reviewMId)
        }
        tbUserFollowRepository.findById(TbUserFollow.Companion.CompositeId(tbUserFollow.mId, tbUser[0].mId)).also {
            assertEquals(0, it.get().latestRead)
        }
        tbUserFollowRepository.findById(TbUserFollow.Companion.CompositeId(tbUserFollow.mId, tbUser[1].mId)).also {
            assertFalse(it.isPresent)
        }
    }

    @Test
    fun `리뷰 등록시 새글 읽지 않음 저장 - Exception 발생시 읽음처리도 같이 롤백`() {
        tbReviewAttachFileRepository = mock(TbReviewAttachFileRepository::class.java,
                                            AdditionalAnswers.delegatesTo<TbReviewAttachFileRepository>(
                                                    tbReviewAttachFileRepository))

        // given
        val tbMemberInfo = tbViewBasicMemberInfoRepository.saveAll(listOf(
                getTbViewBasicMemberInfo.apply { mId = 10L },
                getTbViewBasicMemberInfo.apply { mId = 20L }
        ))

        val tbUser = tbMemberInfo.map {
            getTbUser.apply {
                mId = it.mId
            }
        }.also { tbUserRepository.saveAll(it) }

        val topic = tbTopicRepository.save(getTbTopic)

        // 특정 사용자의 팔로잉으로 등록
        val tbUserFollow = tbUserFollowRepository.saveAll(listOf(
                getTbUserFollow.apply {
                    mIdFollow = tbUser[0].mId
                    latestRead = 1
                },
                getTbUserFollow.apply {
                    mIdFollow = tbUser[1].mId
                    latestRead = 1
                }))

        tbUserFollowRepository.findAll().also {
            assertEquals(1, it[0].latestRead)
            assertEquals(1, it[1].latestRead)
        }

        val tbReviewAttachFile = tbReviewAttachFileRepository.saveAll(listOf(getTbReviewAttachFile))

        // spy repository
        val tbReviewAttachFileRepositoryMock: TbReviewAttachFileRepository =
                mock(TbReviewAttachFileRepository::class.java,
                     AdditionalAnswers.delegatesTo<TbReviewAttachFileRepository>(tbReviewAttachFileRepository))
        ReflectionTestUtils.setField(reviewServiceV4, "tbReviewAttachFileRepository", tbReviewAttachFileRepositoryMock)
        given(tbReviewAttachFileRepository.findByAttachSeq(tbReviewAttachFile[0].attachSeq!!)).willReturn(null)

        // then
        try {
            reviewServiceV4.postGeneral(tbUser[0].mId, "APP",
                                        ReviewRequestV4(5,
                                                        "테스트",
                                                        listOf(tbReviewAttachFile[0].attachSeq!!),
                                                        listOf(TopicRequest(topic.topicSeq!!, FilterChipType.TOPIC))))

            fail("Exception 이 발생해야 한다.")
        } catch (e: Exception) {
            tbUserFollowRepository.findById(TbUserFollow.Companion.CompositeId(tbUserFollow[1].mId, tbUser[1].mId))
                    .also {
                        assertEquals(1, it.get().latestRead)
                    }
        }
    }

    @Test
    fun `추천사용자 + 나의 팔로잉 유저 - 내가 차단한 사용자 제외`() {
        // given
        val tbUsers: List<TbUser> = setBasicUserData()

        val me = tbUsers[0].mId

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                },
                getTbRecommendUser.apply {
                    user = tbUsers[2]
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
            tbUserBanRepository.save(getTbUserBan.apply {
                bannedMId = it[0].user.mId
                banMId = me
            })
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = me
                    mIdFollow = tbUsers[3].mId
                },
                getTbUserFollow.apply {
                    mId = me
                    mIdFollow = tbUsers[4].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
            tbUserBanRepository.save(getTbUserBan.apply {
                bannedMId = it[0].mIdFollow
                banMId = me
            })
        }

        val tbReviews = mutableListOf<TbReview>()
        listOf(getTbReview.apply {
            reviewMId = tbRecommendUsers[0].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbRecommendUsers[1].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)
        }

        listOf(getTbReview.apply {
            reviewMId = tbUserFollowers[0].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbUserFollowers[1].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)
        }

        // then
        userFollowService.getChannelFollowings(me, true).also {
            assertEquals(2, it.size)
            assertEquals(tbRecommendUsers[1].user.mId, it[0].mId)
            assertEquals(tbReviews[1].reviewSeq, it[0].feed?.reviewSeq)
            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mId)
            assertEquals(tbReviews[3].reviewSeq, it[1].feed?.reviewSeq)
        }
    }

    @Test
    fun `추천사용자 + 나의 팔로잉 유저 - 내가 신고한 리뷰 제외`() {
        // given
        val tbUsers: List<TbUser> = setBasicUserData()

        val me = tbUsers[0].mId

        val tbRecommendUsers = listOf(
                getTbRecommendUser.apply {
                    user = tbUsers[1]
                },
                getTbRecommendUser.apply {
                    user = tbUsers[2]
                }
        ).also {
            tbRecommendUserRepository.saveAll(it)
        }

        val tbUserFollowers = listOf(
                getTbUserFollow.apply {
                    mId = me
                    mIdFollow = tbUsers[3].mId
                },
                getTbUserFollow.apply {
                    mId = me
                    mIdFollow = tbUsers[4].mId
                }
        ).also {
            tbUserFollowRepository.saveAll(it)
        }

        val tbReviews = mutableListOf<TbReview>()
        listOf(getTbReview.apply {
            reviewMId = tbRecommendUsers[0].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbRecommendUsers[1].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbRecommendUsers[1].user.mId
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)

            tbReviewReportRepository.save(getTbReviewReport.apply {
                reviewSeq = it[0].reviewSeq!!
                reportMId = me
            })
            tbReviewReportRepository.save(getTbReviewReport.apply {
                reviewSeq = it[2].reviewSeq!!
                reportMId = me
            })
        }

        listOf(getTbReview.apply {
            reviewMId = tbUserFollowers[0].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbUserFollowers[1].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }, getTbReview.apply {
            reviewMId = tbUserFollowers[1].mIdFollow
            regDate = LocalDateTime.now().toDate()
            attachVodCount = 1
        }).also {
            tbReviewRepository.saveAll(it)
            tbReviews.addAll(it)

            tbReviewReportRepository.save(getTbReviewReport.apply {
                reviewSeq = it[0].reviewSeq!!
                reportMId = me
            })
            tbReviewReportRepository.save(getTbReviewReport.apply {
                reviewSeq = it[2].reviewSeq!!
                reportMId = me
            })
        }

        // then
        userFollowService.getChannelFollowings(me, true).also {
            assertEquals(2, it.size)
            assertEquals(tbRecommendUsers[1].user.mId, it[0].mId)
            assertEquals(tbReviews[1].reviewSeq, it[0].feed?.reviewSeq)
            assertEquals(tbUserFollowers[1].mIdFollow, it[1].mId)
            assertEquals(tbReviews[4].reviewSeq, it[1].feed?.reviewSeq)
        }
    }
}