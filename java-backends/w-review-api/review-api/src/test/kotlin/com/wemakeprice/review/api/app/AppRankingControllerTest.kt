package com.wemakeprice.review.api.app

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.abstracts.*
import com.wemakeprice.review.api.ranking.RankingService
import com.wemakeprice.review.constants.UserStatus
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRankingDailyRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.toDate
import com.wemakeprice.review.lib.toEpochSecond
import com.wemakeprice.review.lib.toEpochSecondAtStartOfDay
import com.wemakeprice.review.lib.toLocalDate
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate
import java.util.*

class AppRankingControllerTest : ReviewControllerTestAbstract() {

    @Autowired
    lateinit var tbUserRepository: TbUserRepository

    @Autowired
    lateinit var tbUserRankingDailyRepository: TbUserRankingDailyRepository

    @Autowired
    lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @SpyBean
    @Autowired
    lateinit var rankingService: RankingService

    private val prefix = "/app/ranking"

    @Before
    override fun setUp() {
        super.setUp()
        cleanUp()
    }

    @After
    fun tearDown() {
        cleanUp()
    }

    fun cleanUp() {
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbUserRepository.deleteAllInBatch()
        tbUserRankingDailyRepository.deleteAllInBatch()
    }

    val defaultTbViewBasicMemberInfo = DefaultObjectCreator.getTbViewBasicMemberInfo.copy(
            mId = 73742548,
            userId = "morpheus",
            userName = "유일호",
            userStatus = UserStatus.NORMAL,
            email = "",
            regDt = Date(),
            chgDt = Date()
    )

    val defaultTbUser = DefaultObjectCreator.getTbUser.copy(
            mId = 73742548,
            profileImageUri = "test",
            nickname = "morpheus",
            reviewScore = 92.0f,
            feedbackScore = 0.0f,
            totalScore = 92.0f,
            reviewCount = 11,
            helpfulCount = 3,
            exposeNameYn = YnFlag.Const.N,
            chgDt = Date()
    )

    val defaultTbUserRankingDaily = DefaultObjectCreator.getTbUserRankingDaily.copy(
            mId = 73742548,
            ranking = 1
    )

    // 사용자별 랭킹 정보 배치가 완료된 것으로 간주
    fun mockAsConsiderBatchCompletedForAppRanking(rankingDate: LocalDate) {
        whenever(
                rankingService.determineRankingDate()
        ).then {
            rankingDate
        }
    }

    // 랭킹 일자 범위 검사 실패하지 않도록 설정
    fun mockAsBypassInvalidateForAppRanking(rankingDate: LocalDate) {
        whenever(
                rankingService.mayNeedInvalidate(rankingDate)
        ).then {
            false
        }
    }

    @Test
    fun `사용자 랭킹이 1건 담긴 명예의 전당 정보를 가져와야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(listOf(defaultTbViewBasicMemberInfo.copy()))

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .param("limit", "100"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 1)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 1)
                .checkData("userRanking.pagination.totalPage", 1)
                .checkData("timestamp", 1581346800)
    }

    @Test
    fun `로그인한 상태에서 명예의 전당 정보를 가져올 때 자신의 랭킹은 isMine이 true가 되어야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(listOf(defaultTbViewBasicMemberInfo))

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .header(WmpHeaderKey.MID, "73742548")
                            .param("limit", "100"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 1)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", true)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 1)
                .checkData("userRanking.pagination.totalPage", 1)
                .checkData("timestamp", 1581346800)
    }

    @Test
    fun `지정된 사용자 랭킹 개수만큼의 데이터가 포함된 명예의 전당 정보를 가져와야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(
                listOf(
                        defaultTbViewBasicMemberInfo.copy(mId = 73742548),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742549),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742550),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742551),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742552),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742553),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742554),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742555),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742556),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742557)
                )
        )

        tbUserRepository.saveAll(
                listOf(
                        defaultTbUser.copy(mId = 73742548),
                        defaultTbUser.copy(mId = 73742549),
                        defaultTbUser.copy(mId = 73742550),
                        defaultTbUser.copy(mId = 73742551),
                        defaultTbUser.copy(mId = 73742552),
                        defaultTbUser.copy(mId = 73742553),
                        defaultTbUser.copy(mId = 73742554),
                        defaultTbUser.copy(mId = 73742555),
                        defaultTbUser.copy(mId = 73742556),
                        defaultTbUser.copy(mId = 73742557)
                )
        )

        tbUserRankingDailyRepository.saveAll(
                listOf(
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742548, ranking = 1),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742549, ranking = 2),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742550, ranking = 3),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742551, ranking = 4),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742552, ranking = 5),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742553, ranking = 6),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742554, ranking = 7),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742555, ranking = 8),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742556, ranking = 9),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742557, ranking = 10)
                )
        )

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .param("limit", "5"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 5)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 2)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 5)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 2)
                .checkData("timestamp", 1581346800)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .param("limit", "10"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 10)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 10)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 1)
                .checkData("timestamp", 1581346800)

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .param("limit", "100"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 10)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 1)
                .checkData("timestamp", 1581346800)
    }

    @Test
    fun `배치 처리된 사용자 랭킹 정보가 없다면 빈 랭킹 목록을 가져와야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        mvc.perform(MockMvcRequestBuilders.get("$prefix/info")
                            .param("limit", "100"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .checkData("reviewRankingMessage", "리뷰어 랭킹")
                .checkData("topReviewerMessage", "명예의 전당 리뷰어 TOP3")
                .checkData("writtenMessage", "후기 : ")
                .checkData("helpfulMessage", "도움 : ")
                .checkData("reviewRanking.text", "리뷰어 랭킹 올리는 방법")
                .checkContainsString("reviewRanking.content",
                                     "랭킹은 양질의 리뷰와 신뢰도 높은 리뷰를 작성하면 평가 및 활동량에 따라 랭킹이 올라갑니다.")
                .checkData("bars.length()", 2)
                .checkData("userRanking.items.length()", 0)
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 0)
                .checkData("userRanking.pagination.totalPage", 0)
                .checkData("timestamp", LocalDate.now().plusDays(-1).toEpochSecondAtStartOfDay().toInt())
    }

    @Test
    fun `사용자 랭킹 목록을 가져올 때 기본 매개변수가 있을 경우 적용되어야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(listOf(defaultTbViewBasicMemberInfo.copy()))

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "1")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .checkData("userRanking.items.length()", 1)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 1)
                .checkData("userRanking.pagination.totalPage", 1)
    }

    @Test
    fun `로그인한 상태에서 사용자 랭킹 목록을 가져올 때 자신의 랭킹인 경우 isMine이 true가 되어야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(listOf(defaultTbViewBasicMemberInfo))

        tbUserRepository.saveAll(listOf(defaultTbUser.copy()))

        tbUserRankingDailyRepository.saveAll(listOf(defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate)))

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .header(WmpHeaderKey.MID, "73742548")
                            .param("page", "1")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .checkData("userRanking.items.length()", 1)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", true)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 1)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 100)
                .checkData("userRanking.pagination.totalCount", 1)
                .checkData("userRanking.pagination.totalPage", 1)
    }

    @Test
    fun `사용자 랭킹 목록은 페이징 처리가 되어야 한다`() {
        val targetRankingDate = "2020-02-11".toDate()

        tbViewBasicMemberInfoRepository.saveAll(
                listOf(
                        defaultTbViewBasicMemberInfo.copy(mId = 73742548),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742549),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742550),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742551),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742552),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742553),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742554),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742555),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742556),
                        defaultTbViewBasicMemberInfo.copy(mId = 73742557)
                )
        )

        tbUserRepository.saveAll(
                listOf(
                        defaultTbUser.copy(mId = 73742548),
                        defaultTbUser.copy(mId = 73742549),
                        defaultTbUser.copy(mId = 73742550),
                        defaultTbUser.copy(mId = 73742551),
                        defaultTbUser.copy(mId = 73742552),
                        defaultTbUser.copy(mId = 73742553),
                        defaultTbUser.copy(mId = 73742554),
                        defaultTbUser.copy(mId = 73742555),
                        defaultTbUser.copy(mId = 73742556),
                        defaultTbUser.copy(mId = 73742557)
                )
        )

        tbUserRankingDailyRepository.saveAll(
                listOf(
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742548, ranking = 1),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742549, ranking = 2),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742550, ranking = 3),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742551, ranking = 4),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742552, ranking = 5),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742553, ranking = 6),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742554, ranking = 7),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742555, ranking = 8),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742556, ranking = 9),
                        defaultTbUserRankingDaily.copy(rankingDate = targetRankingDate, mId = 73742557, ranking = 10)
                )
        )

        mockAsConsiderBatchCompletedForAppRanking(targetRankingDate.toLocalDate())

        mockAsBypassInvalidateForAppRanking(targetRankingDate.toLocalDate())

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "1")
                            .param("limit", "3")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .checkData("userRanking.items.length()", 3)
                .checkData("userRanking.items[0].userRanking", 1)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NDg=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top1_big.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 4)
                .checkData("userRanking.pagination.page", 1)
                .checkData("userRanking.pagination.limit", 3)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 4)

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "2")
                            .param("limit", "3")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .checkData("userRanking.items.length()", 3)
                .checkData("userRanking.items[0].userRanking", 4)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NTE=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top4.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 4)
                .checkData("userRanking.pagination.page", 2)
                .checkData("userRanking.pagination.limit", 3)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 4)

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "3")
                            .param("limit", "3")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .doesNotExist("rankingImageUris")
                .checkData("userRanking.items.length()", 3)
                .checkData("userRanking.items[0].userRanking", 7)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NTQ=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top7.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 4)
                .checkData("userRanking.pagination.page", 3)
                .checkData("userRanking.pagination.limit", 3)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 4)

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "4")
                            .param("limit", "3")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .doesNotExist("reviewRanking")
                .doesNotExist("rankingImageUris")
                .checkData("userRanking.items.length()", 1)
                .checkData("userRanking.items[0].userRanking", 10)
                .checkData("userRanking.items[0].profileImageUri", "test")
                .checkData("userRanking.items[0].userName", "morpheus")
                .checkData("userRanking.items[0].reviewCount", 11)
                .checkData("userRanking.items[0].helpfulCount", 3)
                .checkData("userRanking.items[0].mId", "NzM3NDI1NTc=")
                .checkData("userRanking.items[0].isMine", false)
                .checkData("userRanking.items[0].isWithdraw", false)
                .checkData("userRanking.items[0].badge.userRanking",
                           "http://internal.example.com/images/resources_v2/mobile/app/review/reviewer_type2_top10.png")
                .checkData("userRanking.pagination.blockStart", 1)
                .checkData("userRanking.pagination.blockEnd", 4)
                .checkData("userRanking.pagination.page", 4)
                .checkData("userRanking.pagination.limit", 3)
                .checkData("userRanking.pagination.totalCount", 10)
                .checkData("userRanking.pagination.totalPage", 4)

        mvc.perform(MockMvcRequestBuilders.get(prefix)
                            .param("page", "5")
                            .param("limit", "3")
                            .param("timestamp", targetRankingDate.toEpochSecond().toString()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .checkError(ResponseCode.NOT_VALID_RANGE)
    }

}
