package com.wemakeprice.review.api.admin

import com.wemakeprice.review.DefaultObjectCreator
import com.wemakeprice.review.DefaultObjectCreator.getReviewAdminModifyParam
import com.wemakeprice.review.DefaultObjectCreator.getTbReviewBlindRequest
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.api.exception.SpecNotAllowException
import com.wemakeprice.review.dao.wmp_review.repository.*
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class AdminServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var adminService: AdminService

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbReviewRepository: TbReviewRepository

    @Autowired
    private lateinit var tbReviewBlindRequestRepository: TbReviewBlindRequestRepository

    private val getTbViewBasicMemberInfo
        get() = DefaultObjectCreator.getTbViewBasicMemberInfo.apply {
            mId = 1345895
        }

    private val getTbReview
        get() = DefaultObjectCreator.getTbReview.apply {
            helpfulCount = 10
        }

    private val getSavedTbReviewBlind
        get() = getTbReview.also {
            tbReviewRepository.save(it)
        }.run {
            getTbReviewBlindRequest.also {
                it.reviewSeq = this.reviewSeq!!
                tbReviewBlindRequestRepository.save(it)
            }
        }

    @Before
    fun cleanUp() {
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
        tbReviewRepository.deleteAllInBatch()
        tbReviewBlindRequestRepository.deleteAllInBatch()
    }

    @Test
    fun `modifyReviewDetail - not valid (blindSeq, reviewSeq)`() {
        try {
            adminService.modifyReviewDetail(getReviewAdminModifyParam)
        } catch (e: Exception) {
            assertEquals(SpecNotAllowException::class.java, e::class.java)
            assertEquals("처리할 내용이 없습니다.", e.message)
        }
    }

    @Test
    fun `modifyReviewDetail - blind approve`() {
        val tbReviewBlind = getSavedTbReviewBlind
        val reviewAdminModifyParam = getReviewAdminModifyParam.apply {
            blindSeq = tbReviewBlind.blindSeq!!.toLong()
            blindRequestApprovalYn = YnFlag.Const.Y
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        adminService.modifyReviewDetail(reviewAdminModifyParam).also {
            assertEquals("success", it.result)
            assertEquals("블라인드 요청 승인/반려 처리가 정상적으로 완료되었습니다.", it.message)
        }

        tbReviewBlindRequestRepository.findByBlindSeq(tbReviewBlind.blindSeq!!)!!.also {
            assertEquals(YnFlag.Const.Y, it.approvalYn)
        }
        tbReviewRepository.findByReviewSeq(tbReviewBlind.reviewSeq)!!.also {
            assertEquals(YnFlag.Const.Y, it.exposureYn)
            assertEquals(YnFlag.Const.N, it.delYn)
            assertEquals(YnFlag.Const.Y, it.blindYn)
            assertEquals(0F, tbUserRepository.findByMId(it.reviewMId)!!.totalScore)
            assertEquals(0F, it.score)
        }
    }

    @Test
    fun `modifyReviewDetail - blind disapprove`() {
        val tbReviewBlind = getSavedTbReviewBlind
        val reviewAdminModifyParam = getReviewAdminModifyParam.apply {
            blindSeq = tbReviewBlind.blindSeq!!.toLong()
            blindRequestApprovalYn = YnFlag.Const.N
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        adminService.modifyReviewDetail(reviewAdminModifyParam).also {
            assertEquals("success", it.result)
            assertEquals("블라인드 요청 승인/반려 처리가 정상적으로 완료되었습니다.", it.message)
        }

        tbReviewBlindRequestRepository.findByBlindSeq(tbReviewBlind.blindSeq!!)!!.also {
            assertEquals(YnFlag.Const.N, it.approvalYn)
        }
        tbReviewRepository.findByReviewSeq(tbReviewBlind.reviewSeq)!!.also {
            assertEquals(YnFlag.Const.Y, it.exposureYn)
            assertEquals(YnFlag.Const.N, it.delYn)
            assertEquals(YnFlag.Const.N, it.blindYn)
            assertEquals(1.8F, tbUserRepository.findByMId(it.reviewMId)!!.totalScore)
            assertEquals(1.8F, it.score)
        }
    }

    @Test
    fun `modifyReviewDetail - view status 1(노출)`() {
        val reviewAdminModifyParam = getReviewAdminModifyParam.apply {
            tbReviewRepository.save(getTbReview).also {
                this.reviewSeq = it.reviewSeq!!.toLong()
            }
            this.viewStatusCd = 1
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        adminService.modifyReviewDetail(reviewAdminModifyParam).also {
            assertEquals("success", it.result)
            assertEquals("전시상태 변경 처리가 정상적으로 완료되었습니다.", it.message)
        }

        tbReviewRepository.findByReviewSeq(reviewAdminModifyParam.reviewSeq.toBigInteger())!!.also {
            assertEquals(YnFlag.Const.Y, it.exposureYn)
            assertEquals(YnFlag.Const.N, it.delYn)
            assertEquals(YnFlag.Const.N, it.blindYn)
            assertEquals(1.8F, tbUserRepository.findByMId(it.reviewMId)!!.totalScore)
            assertEquals(1.8F, it.score)
        }
    }

    @Test
    fun `modifyReviewDetail - view status 2(블라인드)`() {
        val reviewAdminModifyParam = getReviewAdminModifyParam.apply {
            tbReviewRepository.save(getTbReview).also {
                this.reviewSeq = it.reviewSeq!!.toLong()
            }
            this.viewStatusCd = 2
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        adminService.modifyReviewDetail(reviewAdminModifyParam).also {
            assertEquals("success", it.result)
            assertEquals("전시상태 변경 처리가 정상적으로 완료되었습니다.", it.message)
        }

        tbReviewRepository.findByReviewSeq(reviewAdminModifyParam.reviewSeq.toBigInteger())!!.also {
            assertEquals(YnFlag.Const.Y, it.exposureYn)
            assertEquals(YnFlag.Const.N, it.delYn)
            assertEquals(YnFlag.Const.Y, it.blindYn)
            assertEquals(0F, tbUserRepository.findByMId(it.reviewMId)!!.totalScore)
            assertEquals(0F, it.score)
        }
    }

    @Test
    fun `modifyReviewDetail - view status 3(노출중지)`() {
        val reviewAdminModifyParam = getReviewAdminModifyParam.apply {
            tbReviewRepository.save(getTbReview).also {
                this.reviewSeq = it.reviewSeq!!.toLong()
            }
            this.viewStatusCd = 3
        }

        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo)

        adminService.modifyReviewDetail(reviewAdminModifyParam).also {
            assertEquals("success", it.result)
            assertEquals("전시상태 변경 처리가 정상적으로 완료되었습니다.", it.message)
        }

        tbReviewRepository.findByReviewSeq(reviewAdminModifyParam.reviewSeq.toBigInteger())!!.also {
            assertEquals(YnFlag.Const.N, it.exposureYn)
            assertEquals(YnFlag.Const.N, it.delYn)
            assertEquals(YnFlag.Const.N, it.blindYn)
            assertEquals(0F, tbUserRepository.findByMId(it.reviewMId)!!.totalScore)
            assertEquals(0F, it.score)
        }
    }
}