package com.wemakeprice.review.api.admin.topic.v4.feed

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.green.util.WmpMultipartFileUtils
import com.wemakeprice.review.api.admin.common.AdminCommonValidationCheck
import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.topic.v4.feed.dto.*
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.core.exception.ReviewNotFoundEmployeeException
import com.wemakeprice.review.core.exception.ReviewNotFoundReviewException
import com.wemakeprice.review.core.exception.v4.*
import com.wemakeprice.review.dao.wmp_public.repository.EmployeeRepository
import com.wemakeprice.review.dao.wmp_review.entity.TbCategoryRecommendReview
import com.wemakeprice.review.dao.wmp_review.entity.TbRecommendReview
import com.wemakeprice.review.dao.wmp_review.mapper.ReviewSlaveAdminTopicFeedMapper
import com.wemakeprice.review.dao.wmp_review.repository.TbCategoryRecommendReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbCategoryRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbRecommendReviewRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbReviewRepository
import com.wemakeprice.review.enums.YnFlag
import com.wemakeprice.review.lib.DF_GENERAL_DATETIME_PATTERN
import com.wemakeprice.review.lib.toDate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.servlet.http.HttpServletRequest


@Service
class AdminTopicFeedService(
        private val reviewSlaveAdminTopicFeedMapper: ReviewSlaveAdminTopicFeedMapper,
        private val adminCommonValidationCheck: AdminCommonValidationCheck,
        private val tbRecommendReviewRepository: TbRecommendReviewRepository,
        private val tbReviewRepository: TbReviewRepository,
        private val employeeRepository: EmployeeRepository,
        private val tbCategoryRecommendReviewRepository: TbCategoryRecommendReviewRepository,
        private val tbCategoryRepository: TbCategoryRepository
) {

    private val logger = LoggerFactory.getLogger(AdminTopicFeedService::class.java)

    fun getReviewTopicFeedInfoList(reviewTopicTeedParam: ReviewTopicTeedParam): List<ReviewTopicFeedDto> {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewTopicTeedParam.dispStartDt,
                                                                reviewTopicTeedParam.dispEndDt)
        reviewTopicTeedParam.topicName?.let { adminCommonValidationCheck.checkEmoji(it) }
        return reviewSlaveAdminTopicFeedMapper.selectReviewTopicFeedInfoList(reviewTopicTeedParam)
    }

    fun getReviewTopicFeedInfoDetail(recommendSeq: BigInteger): ReviewTopicFeedDto {
        return ReviewTopicFeedDto(tbRecommendReviewRepository.findByRecommendSeq(recommendSeq)
                                  ?: throw ReviewRecommendReviewInfoNotExistException())
    }

    @Transactional
    fun saveReviewTopicFeedInfo(reviewTopicFeedModifyDto: ReviewTopicFeedModifyDto): ResultMessageAdmin {
        checkTopicFeedModifyValidation(reviewTopicFeedModifyDto, false, 0.toBigInteger())
        val employee = employeeRepository.findByEmpNo(reviewTopicFeedModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        val resultMessageAdmin = ResultMessageAdmin()

        try {
            TbRecommendReview(
                    recommendSeq = null,
                    reviewSeq = reviewTopicFeedModifyDto.reviewSeq,
                    priority = reviewTopicFeedModifyDto.priority,
                    dispStartDt =
                    "${reviewTopicFeedModifyDto.dispStartDt}:00".toDate(),
                    dispEndDt =
                    "${reviewTopicFeedModifyDto.dispEndDt}:59".toDate(),
                    useYn = reviewTopicFeedModifyDto.useYn,
                    regEmpNo = reviewTopicFeedModifyDto.empNo,
                    regEmpNm = employee.empNm,
                    chgEmpNo = reviewTopicFeedModifyDto.empNo,
                    chgEmpNm = employee.empNm,
                    regDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate(),
                    chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                            .toDate()
            ).also {
                tbRecommendReviewRepository.save(it)
                resultMessageAdmin.apply {
                    message = "토픽 피드 추천 정보 저장이 정상적으로 완료되었습니다."
                }
            }
        } catch (e: Exception) {
            logger.error("saveReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(reviewTopicFeedModifyDto)}")
            logger.error(e.message, e)
            throw ReviewTopicFeedModifyFailException()
        }

        return resultMessageAdmin
    }

    @Transactional
    fun updateReviewTopicFeedInfo(reviewTopicFeedModifyDto: ReviewTopicFeedModifyDto,
                                  recommendSeq: BigInteger
    ): ResultMessageAdmin {
        checkTopicFeedModifyValidation(reviewTopicFeedModifyDto, true, recommendSeq)
        val employee = employeeRepository.findByEmpNo(reviewTopicFeedModifyDto.empNo)
                       ?: throw ReviewNotFoundEmployeeException()
        val resultMessageAdmin = ResultMessageAdmin()

        try {
            val tbRecommendReviewByRecommendSeq =
                    tbRecommendReviewRepository.findByRecommendSeq(recommendSeq)
                    ?: throw ReviewRecommendReviewInfoNotExistException()

            tbRecommendReviewByRecommendSeq.apply {
                this.reviewSeq = reviewTopicFeedModifyDto.reviewSeq
                this.priority = reviewTopicFeedModifyDto.priority
                this.dispStartDt =
                        "${reviewTopicFeedModifyDto.dispStartDt}:00".toDate()
                this.dispEndDt =
                        "${reviewTopicFeedModifyDto.dispEndDt}:59".toDate()
                this.useYn = reviewTopicFeedModifyDto.useYn
                this.chgEmpNo = reviewTopicFeedModifyDto.empNo
                this.chgEmpNm = employee.empNm
                this.chgDt = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DF_GENERAL_DATETIME_PATTERN))
                        .toDate()
            }.run {
                tbRecommendReviewRepository.save(this)
                resultMessageAdmin.apply {
                    message = "토픽 피드 추천 정보 변경이 정상적으로 완료되었습니다."
                }
            }

        } catch (e: ReviewRecommendReviewInfoNotExistException) {
            logger.error("updateReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(reviewTopicFeedModifyDto)}")
            logger.error(e.message, e)
            throw ReviewRecommendReviewInfoNotExistException()
        } catch (e: Exception) {
            logger.error("updateReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(reviewTopicFeedModifyDto)}")
            logger.error(e.message, e)
            throw ReviewTopicFeedModifyFailException(ResponseCode.PUT_TOPIC_FEED_FAIL_EXCEPTION)
        }

        return resultMessageAdmin
    }

    fun bulkSaveReviewTopicFeedInfo(request: HttpServletRequest): ReviewTopicUploadResult {
        val csvList = readCSVFIle(request)
        bulkSaveCSVFileData(csvList)

        return ReviewTopicUploadResult(uploadDataResultCount = csvList.count())
    }

    private fun checkTopicFeedModifyValidation(reviewTopicFeedModifyDto: ReviewTopicFeedModifyDto,
                                               isUpdate: Boolean,
                                               recommendSeq: BigInteger
    ) {
        adminCommonValidationCheck.checkDispStartDtAndDispEndDt(reviewTopicFeedModifyDto.dispStartDt,
                                                                reviewTopicFeedModifyDto.dispEndDt)
        tbReviewRepository.findByReviewSeq(reviewTopicFeedModifyDto.reviewSeq)
        ?: throw ReviewNotFoundReviewException()
        val tbRecommendReview =
                tbRecommendReviewRepository.findByReviewSeq(reviewTopicFeedModifyDto.reviewSeq)

        if (tbRecommendReview != null) {
            if (!isUpdate) {
                throw ReviewAdminValidationException(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED)
            }
            if (isUpdate && tbRecommendReview.recommendSeq != recommendSeq) {
                throw ReviewAdminValidationException(ResponseCode.NOT_DUPLICATE_REVIEW_SEQ_BY_TOPIC_FEED)
            }
        }
    }

    private fun readCSVFIle(request: HttpServletRequest): List<ReviewTopicFeedUploadDto> {
        val csvList = mutableListOf<ReviewTopicFeedUploadDto>()
        var br: BufferedReader? = null

        try {
            WmpMultipartFileUtils.getResourceFromRequest(request, "file").let { fileResources ->
                br = BufferedReader(InputStreamReader(fileResources[0].inputStream, "UTF-8"))
                val readLineList = br?.readLines()?.toMutableList() ?: throw ReviewCSVReadRowFailException()
                if (readLineList.size >= 501) {
                    throw ReviewCSVLimitReadFailException()
                }
                if (readLineList.size <= 1) {
                    throw ReviewCSVReadRowFailException()
                }
                // 첫줄은 컬럼명
                readLineList.removeAt(0)

                readLineList?.forEach {
                    val lineList: List<String> = it.split(",")
                    checkCSVColumnCount(lineList)
                    checkCSVRowData(lineList)
                    csvList.add(ReviewTopicFeedUploadDto(lineList.get(0).toLong(), lineList.get(1).toBigInteger()))
                }
            }
        } catch (e: ReviewCSVReadRowFailException) {
            logger.error("bulkSaveReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(csvList)}")
            logger.error(e.message, e)
            throw ReviewCSVReadRowFailException()
        } catch (e: ReviewCSVReadColnumFailException) {
            logger.error("bulkSaveReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(csvList)}")
            logger.error(e.message, e)
            throw ReviewCSVReadColnumFailException()
        } catch (e: ReviewCSVLimitReadFailException) {
            logger.error("bulkSaveReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(csvList)}")
            logger.error(e.message, e)
            throw ReviewCSVLimitReadFailException()
        } catch (e: Exception) {
            logger.error(e.message, e)
            throw ReviewCSVReadFailException()
        } finally {
            try {
                br?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

        return csvList
    }

    @Transactional
    fun bulkSaveCSVFileData(csvList: List<ReviewTopicFeedUploadDto>) {
        val maxGenerationNo = tbCategoryRecommendReviewRepository.findByMaxGenerationNo()
        val saveGenerationNo = if (maxGenerationNo == null) 1L else maxGenerationNo + 1L
        val categoryRecommendReviewList = mutableListOf<TbCategoryRecommendReview>()
        val localDateTime = LocalDateTime.now().toDate()

        try {
            csvList.forEach {
                val categoryRecommendReview =
                        TbCategoryRecommendReview(generationNo = saveGenerationNo,
                                                  gcateCd = it.gCateCd,
                                                  reviewSeq = it.reviewSeq,
                                                  regDt = localDateTime)
                categoryRecommendReviewList.add(categoryRecommendReview)
            }
            tbCategoryRecommendReviewRepository.saveAll(categoryRecommendReviewList)
        } catch (e: Exception) {
            logger.error("bulkSaveReviewTopicFeedInfo = ${ObjectMapper().writeValueAsString(csvList)}")
            logger.error(e.message, e)
            throw ReviewCategoryFeedCSVFileModifyFailException()
        }

        deleteCategoryRecommendReviewByPastGenerationNo(saveGenerationNo)
    }


    fun deleteCategoryRecommendReviewByPastGenerationNo(maxGenerationNo: Long) {
        var deleteList = mutableListOf<TbCategoryRecommendReview>()
        // 과거 차수 삭제
        if (maxGenerationNo <= 2) {
            return
        }
        try {
            val targetGenerationNo = maxGenerationNo - 2
            deleteList =
                    tbCategoryRecommendReviewRepository.findByGenerationNoLessThanEqual(targetGenerationNo)
                        
            if (deleteList.size != 0) {
                tbCategoryRecommendReviewRepository.deleteInBatch(deleteList)
            }
        } catch (e: Exception) {
            logger.error("deleteCategoryRecommendReviewByPastGenerationNo = ${
                ObjectMapper().writeValueAsString(deleteList)
            }")
            logger.error(e.message, e)
            throw ReviewCategoryFeedModifyFailException()
        }

    }

    private fun checkCSVColumnCount(param: List<String>) {
        if (param.count() != 2) {
            throw ReviewCSVReadColnumFailException()
        }
    }

    private fun checkCSVRowData(lineList: List<String>) {
        try {
            val findByDcateCdList = tbCategoryRepository.findByGcateCdAndUseYn(lineList.get(0).toLong(), YnFlag.Const.Y)
            if (findByDcateCdList.size <= 0) {
                throw ReviewCSVReadRowFailException()
            }
            tbReviewRepository.findByReviewSeq(lineList.get(1).toBigInteger())
            ?: throw ReviewCSVReadRowFailException()
        } catch (e: Exception) {
            logger.error("checkCSVRowData = ${ObjectMapper().writeValueAsString(lineList)}")
            throw ReviewCSVReadRowFailException()
        }
    }
}