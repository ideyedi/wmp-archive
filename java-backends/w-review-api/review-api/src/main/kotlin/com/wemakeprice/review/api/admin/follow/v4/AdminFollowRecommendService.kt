package com.wemakeprice.review.api.admin.follow.v4

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.api.admin.common.AdminCommonValidationCheck
import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendDto
import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendModifyDto
import com.wemakeprice.review.api.admin.follow.v4.dto.ReviewFollowRecommendParam
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewNotFoundEmployeeException
import com.wemakeprice.review.core.exception.ReviewNotFoundUserException
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import com.wemakeprice.review.core.exception.v4.ReviewFollowRecommendModifyFailException
import com.wemakeprice.review.core.exception.v4.ReviewRecommendUserInfoNotExistException
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendUser
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveFollowRecommendMapper
import com.wemakeprice.review.dao.wmp_review.repository.TbRecommendUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class AdminFollowRecommendService(
        private val reviewSlaveFollowRecommendMapper: ReviewSlaveFollowRecommendMapper,
        private val tbRecommendUserRepository: TbRecommendUserRepository,
        private val tbUserRepository: TbUserRepository,
        private val adminCommonValidationCheck: AdminCommonValidationCheck,
        private val employeeRepository: EmployeeRepository

) {
    private val logger = LoggerFactory.getLogger(AdminFollowRecommendService::class.java)

    fun getReviewFollowRecommendInfoList(reviewFollowRecommendParam: ReviewFollowRecommendParam): List<ReviewFollowRecommendDto> {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewFollowRecommendParam.dispStartDt,
                                                                reviewFollowRecommendParam.dispEndDt)
        return reviewSlaveFollowRecommendMapper.selectReviewFollowRecommendInfoList(reviewFollowRecommendParam)
    }

    fun getReviewFollowRecommendInfoDetail(recommendSeq: BigInteger): ReviewFollowRecommendDto {
        val tbRecommendUser =
                tbRecommendUserRepository.findByRecommendSeq(recommendSeq)
                ?: throw ReviewRecommendUserInfoNotExistException()
        if (tbRecommendUser.user == null) {
            throw ReviewNotFoundUserException()
        }

        return ReviewFollowRecommendDto(tbRecommendUser)
    }

    @Transactional
    fun saveReviewFollowRecommendInfo(reviewFollowRecommendModifyDto: ReviewFollowRecommendModifyDto): ResultMessageAdmin {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewFollowRecommendModifyDto.dispStartDt,
                                                                reviewFollowRecommendModifyDto.dispEndDt)
        val tbUser = tbUserRepository.findByMId(reviewFollowRecommendModifyDto.mId)
                     ?: throw ReviewNotFoundUserException()
        val employee = employeeRepository.findByEmpNo(reviewFollowRecommendModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        val resultMessageAdmin = ResultMessageAdmin()

        try {
            val tbRecommendUser =
                    tbRecommendUserRepository.findByUser(tbUser)
            if (tbRecommendUser != null) {
                throw ReviewAdminValidationException(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND)
            }

            TbRecommendUser(
                    recommendSeq = null,
                    user = tbUser,
                    priority = reviewFollowRecommendModifyDto.priority,
                    dispStartDt =
                    "${reviewFollowRecommendModifyDto.dispStartDt}:00".toDate(),
                    dispEndDt =
                    "${reviewFollowRecommendModifyDto.dispEndDt}:59".toDate(),
                    useYn = reviewFollowRecommendModifyDto.useYn,
                    regEmpNo = reviewFollowRecommendModifyDto.empNo,
                    regEmpNm = employee.empNm,
                    chgEmpNo = reviewFollowRecommendModifyDto.empNo,
                    chgEmpNm = employee.empNm,
                    regDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate(),
                    chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate()
            ).run {
                tbRecommendUserRepository.save(this)
                resultMessageAdmin.apply {
                    message = "팔로추 추천 정보 저장이 정상적으로 완료되었습니다."
                }
            }
        } catch (e: ReviewAdminValidationException) {
            logger.error("saveReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw e
        } catch (e: Exception) {
            logger.error("saveReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw ReviewFollowRecommendModifyFailException()
        }

        return resultMessageAdmin
    }

    @Transactional
    fun updateReviewFollowRecommendInfo(reviewFollowRecommendModifyDto: ReviewFollowRecommendModifyDto,
                                        recommendSeq: BigInteger
    ): ResultMessageAdmin {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewFollowRecommendModifyDto.dispStartDt,
                                                                reviewFollowRecommendModifyDto.dispEndDt)
        val tbUser = tbUserRepository.findByMId(reviewFollowRecommendModifyDto.mId)
                     ?: throw ReviewNotFoundUserException()
        val employee = employeeRepository.findByEmpNo(reviewFollowRecommendModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        val resultMessageAdmin = ResultMessageAdmin()

        try {
            val tbRecommendUser =
                    tbRecommendUserRepository.findByRecommendSeq(recommendSeq)
                    ?: throw ReviewRecommendUserInfoNotExistException()
            if (tbUser.mId != tbRecommendUser.user.mId) {
                throw ReviewAdminValidationException(ResponseCode.DUPLICATE_MID_BY_FOLLOW_RECOMMEND)
            }

            tbRecommendUser.apply {
                user = tbUser
                priority = reviewFollowRecommendModifyDto.priority
                dispStartDt =
                        "${reviewFollowRecommendModifyDto.dispStartDt}:00".toDate()
                dispEndDt =
                        "${reviewFollowRecommendModifyDto.dispEndDt}:59".toDate()
                useYn = reviewFollowRecommendModifyDto.useYn
                chgEmpNo = reviewFollowRecommendModifyDto.empNo
                chgEmpNm = employee.empNm
                chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                        .toDate()
            }.run {
                tbRecommendUserRepository.save(this)
                resultMessageAdmin.apply {
                    message = "팔로추 추천 정보 변경이 정상적으로 완료되었습니다."
                }
            }
        } catch (e: IllegalArgumentException) {
            logger.error("updateReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw ReviewAdminValidationException(ResponseCode.NOT_VALID_DATE)
        } catch (e: ReviewRecommendUserInfoNotExistException) {
            logger.error("updateReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw e
        } catch (e: ReviewAdminValidationException) {
            logger.error("updateReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw e
        } catch (e: Exception) {
            logger.error("updateReviewFollowRecommendInfo = ${
                ObjectMapper().writeValueAsString(reviewFollowRecommendModifyDto)
            }")
            logger.error(e.message, e)
            throw ReviewFollowRecommendModifyFailException(ResponseCode.PUT_FOLLOW_RECOMMEND_FAIL_EXCEPTION)
        }

        return resultMessageAdmin
    }
}