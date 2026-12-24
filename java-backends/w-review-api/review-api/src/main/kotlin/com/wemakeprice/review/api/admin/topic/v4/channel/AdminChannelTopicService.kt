package com.wemakeprice.review.api.admin.topic.v4.channel

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.api.admin.common.AdminCommonValidationCheck
import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicDto
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicModifyDto
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicParam
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewNotFoundEmployeeException
import com.wemakeprice.review.core.exception.v4.ReviewAdminValidationException
import com.wemakeprice.review.core.exception.v4.ReviewTopicChannelModifyFailException
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbTopic
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveAdminTopicMapper
import com.wemakeprice.review.dao.wmp_review.repository.TbTopicRepository
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

@Service
class AdminChannelTopicService(
        private val reviewSlaveAdminTopicMapper: ReviewSlaveAdminTopicMapper,
        private val tbTopicRepository: TbTopicRepository,
        private val adminCommonValidationCheck: AdminCommonValidationCheck,
        private val employeeRepository: EmployeeRepository
) {

    private val logger = LoggerFactory.getLogger(AdminChannelTopicService::class.java)

    fun getReviewChannelTopicInfoList(reviewChannelTopicParam: ReviewChannelTopicParam): List<ReviewChannelTopicDto> {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewChannelTopicParam.dispStartDt,
                                                                reviewChannelTopicParam.dispEndDt)
        reviewChannelTopicParam.topicName?.let { adminCommonValidationCheck.checkEmoji(it) }
        return reviewSlaveAdminTopicMapper.selectReviewChannelTopicList(reviewChannelTopicParam)
    }

    fun getReviewChannelTopicInfoDetail(topicSeq: BigInteger): ReviewChannelTopicDto {
        var tbTopic = tbTopicRepository.findByTopicSeq(topicSeq) ?: throw ReviewAdminValidationException(
                ResponseCode.NOT_FOUND_CHANNEL_TOPIC)
        return ReviewChannelTopicDto(tbTopic)
    }

    @Transactional
    fun saveReviewChannelTopicInfo(reviewChannelTopicModifyDto: ReviewChannelTopicModifyDto): ResultMessageAdmin {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewChannelTopicModifyDto.dispStartDt,
                                                                reviewChannelTopicModifyDto.dispEndDt)
        checkTopicName(reviewChannelTopicModifyDto.topicName, false, 0.toBigInteger())
        var employee = employeeRepository.findByEmpNo(reviewChannelTopicModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        var resultMessageAdmin = ResultMessageAdmin()

        try {
            TbTopic(
                    topicSeq = null,
                    topicName = reviewChannelTopicModifyDto.topicName,
                    priority = reviewChannelTopicModifyDto.priority,
                    dispStartDt =
                    "${reviewChannelTopicModifyDto.dispStartDt}:00".toDate(),
                    dispEndDt =
                    "${reviewChannelTopicModifyDto.dispEndDt}:59".toDate(),
                    useYn = reviewChannelTopicModifyDto.useYn,
                    regEmpNo = reviewChannelTopicModifyDto.empNo,
                    regEmpNm = employee.empNm,
                    chgEmpNo = reviewChannelTopicModifyDto.empNo,
                    chgEmpNm = employee.empNm,
                    regDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate(),
                    chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate()
            ).run {
                tbTopicRepository.save(this)
                resultMessageAdmin.apply {
                    message = "채널토픽 정보 저장이 정상적으로 완료되었습니다."
                }
            }
            return resultMessageAdmin
        } catch (e: Exception) {
            logger.error("saveReviewChannelTopicInfo = ${ObjectMapper().writeValueAsString(reviewChannelTopicModifyDto)}")
            logger.error(e.message, e)
            throw ReviewTopicChannelModifyFailException()
        }
    }

    @Transactional
    fun updateReviewChannelTopicInfo(reviewChannelTopicModifyDto: ReviewChannelTopicModifyDto,
                                     topicSeq: BigInteger
    ): ResultMessageAdmin {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewChannelTopicModifyDto.dispStartDt,
                                                                reviewChannelTopicModifyDto.dispEndDt)
        checkTopicName(reviewChannelTopicModifyDto.topicName, true, topicSeq)
        var employee = employeeRepository.findByEmpNo(reviewChannelTopicModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        var resultMessageAdmin = ResultMessageAdmin()

        try {
            var tbTopic =
                    tbTopicRepository.findByTopicSeq(topicSeq) ?: throw ReviewAdminValidationException(
                            ResponseCode.NOT_FOUND_CHANNEL_TOPIC)

            tbTopic.apply {
                topicName = reviewChannelTopicModifyDto.topicName
                priority = reviewChannelTopicModifyDto.priority
                dispStartDt =
                        "${reviewChannelTopicModifyDto.dispStartDt}:00".toDate()
                dispEndDt =
                        "${reviewChannelTopicModifyDto.dispEndDt}:59".toDate()
                useYn = reviewChannelTopicModifyDto.useYn
                chgEmpNo = reviewChannelTopicModifyDto.empNo
                chgEmpNm = employee.empNm
                chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                        .toDate()
            }.run {
                tbTopicRepository.save(this)
                resultMessageAdmin.apply {
                    message = "채널토픽 정보 변경이 정상적으로 완료되었습니다."
                }
            }
            return resultMessageAdmin
        } catch (e: ReviewAdminValidationException) {
            logger.error("updateReviewChannelTopicInfo = ${ObjectMapper().writeValueAsString(reviewChannelTopicModifyDto)}")
            logger.error(e.message, e)
            throw ReviewAdminValidationException(
                    ResponseCode.NOT_FOUND_CHANNEL_TOPIC)
        } catch (e: Exception) {
            logger.error("updateReviewChannelTopicInfo = ${ObjectMapper().writeValueAsString(reviewChannelTopicModifyDto)}")
            logger.error(e.message, e)
            throw ReviewTopicChannelModifyFailException(ResponseCode.PUT_TOPIC_CHANNEL_FAIL_EXCEPTION)
        }
    }

    fun checkTopicName(topicName: String, isUpdate: Boolean, topicSeq: BigInteger) {
        adminCommonValidationCheck.checkEmoji(topicName)
        if (topicName.length > 8) {
            throw ReviewAdminValidationException(ResponseCode.NOT_VALID_TOPIC_NAME_LENGTH)
        }
        if (topicName.contains(" ")) {
            throw ReviewAdminValidationException(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_BLANK)
        }
        if (isSpecialMessage(topicName)) {
            throw ReviewAdminValidationException(ResponseCode.NOT_INCLUDE_TOPIC_NAME_BY_SPECIAL_MESSAGE)
        }

        val tbTopic = tbTopicRepository.findByTopicName(topicName)
        if (!isUpdate) {
            if (tbTopic != null) {
                throw ReviewAdminValidationException(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC)
            }
        }

        if (isUpdate && tbTopic != null) {
            if (tbTopic.topicSeq != topicSeq) {
                throw ReviewAdminValidationException(ResponseCode.NOT_DUPLICATE_TOPIC_NAME_BY_TOPIC)
            }
        }
    }

    private fun isSpecialMessage(topicName: String): Boolean {
        val reg = Pattern.compile("[^a-zA-Z0-9ㄱ-힣]")
        val rexMatcher = reg.matcher(topicName)
        return rexMatcher.find()
    }

    fun getReviewChannelTopicInfoByTopicNameList(): List<String> {
        return reviewSlaveAdminTopicMapper.selectReviewChannelTopicNameList()
    }

}