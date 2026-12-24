package com.wemakeprice.review.api.admin.topic.v4.feed

import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.topic.v4.feed.dto.*
import com.wemakeprice.review.api.error.ErrorStatus
import com.wemakeprice.review.api.util.WmpUriUtils
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.Response
import io.swagger.annotations.*
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import springfox.documentation.swagger2.annotations.EnableSwagger2
import java.math.BigInteger
import javax.servlet.http.HttpServletRequest

@RestController
@EnableSwagger2
@RequestMapping("admin")
@EnableAutoConfiguration
@Api(tags = ["어드민 API - 토픽피드"], description = "어드민 > 토픽 피드 API")
@ApiResponses(value = [
    ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus::class),
    ApiResponse(code = 404, message = "Not Found"),
    ApiResponse(code = 500, message = "Failure")
])
class AdminTopicFeedController(
        private val adminTopicFeedService: AdminTopicFeedService
) {

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/topic/feeds"],
                    produces = ["application/json"])
    @ApiOperation(value = "토픽 피드 목록", notes = "토픽 피드 목록 정보 반환")
    fun getReviewTopicFeedInfoList(
            @RequestParam(name = "dispStartDt", required = true)
            @ApiParam(value = "전시 시작일(yyyy-MM-dd)")
            dispStartDt: String,

            @RequestParam(name = "dispEndDt", required = true)
            @ApiParam(value = "전시 종료일(yyyy-MM-dd)")
            dispEndDt: String,

            @RequestParam(name = "searchType", required = false)
            @ApiParam(value = "검색조건")
            searchType: TopicFeedSearchEnumType? = null,

            @RequestParam(name = "searchContent", required = false)
            @ApiParam(value = "검색내용")
            searchContent: String? = null,

            @RequestParam(name = "useYn", required = false)
            @ApiParam(value = "사용여부(y/n)")
            useYn: String? = null
    ): Response<List<ReviewTopicFeedDto>> {
        return Response(adminTopicFeedService.getReviewTopicFeedInfoList(ReviewTopicTeedParam(
                dispStartDt,
                dispEndDt,
                searchType,
                searchContent,
                useYn
        )))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/topic/feeds/{recommendSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "토픽 피드 상세보기", notes = "토픽 피드 상세 정보 반환")
    fun getReviewTopicFeedInfoDetail(
            @PathVariable
            @ApiParam(name = "recommendSeq", value = "팔로우 추천 SEQ", required = true)
            recommendSeq: BigInteger
    ): Response<ReviewTopicFeedDto> {
        return Response(adminTopicFeedService.getReviewTopicFeedInfoDetail(
                recommendSeq))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.POST],
                    path = ["/topic/feed"],
                    produces = ["application/json"])
    @ApiOperation(value = "토픽 피드 정보 저장", notes = "토픽 피드 정보 저장")
    fun saveReviewTopicFeedInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String,

            @RequestBody
            reviewTopicFeedModifyParam: ReviewTopicFeedModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminTopicFeedService.saveReviewTopicFeedInfo(ReviewTopicFeedModifyDto(
                reviewSeq = reviewTopicFeedModifyParam.reviewSeq,
                priority = reviewTopicFeedModifyParam.priority,
                dispStartDt = reviewTopicFeedModifyParam.dispStartDt,
                dispEndDt = reviewTopicFeedModifyParam.dispEndDt,
                useYn = reviewTopicFeedModifyParam.useYn,
                empNo = WmpUriUtils.decode(empNo))))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.PUT],
                    path = ["/topic/feed/{recommendSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "토픽 피드 정보 수정", notes = "토픽 피드 정보 수정")
    fun updateReviewTopicFeedInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String,

            @PathVariable
            @ApiParam(name = "recommendSeq", value = "토픽 피드 SEQ", required = true)
            recommendSeq: BigInteger,

            @RequestBody
            reviewTopicFeedModifyParam: ReviewTopicFeedModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminTopicFeedService.updateReviewTopicFeedInfo(ReviewTopicFeedModifyDto(
                reviewSeq = reviewTopicFeedModifyParam.reviewSeq,
                priority = reviewTopicFeedModifyParam.priority,
                dispStartDt = reviewTopicFeedModifyParam.dispStartDt,
                dispEndDt = reviewTopicFeedModifyParam.dispEndDt,
                useYn = reviewTopicFeedModifyParam.useYn,
                empNo = WmpUriUtils.decode(empNo)), recommendSeq))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.POST],
                    path = ["/topic/feed/upload"],
                    produces = ["application/json"])
    @ApiOperation(value = "토픽 피드 CSV 파일 내용 저장", notes = "토픽 피드 CSV 파일 내용 저장")
    fun bulkSaveReviewTopicFeedInfo(
            request: HttpServletRequest,

            @ApiParam(value = "CSV 파일") file: MultipartFile
    ): Response<ReviewTopicUploadResult> {
        return Response(adminTopicFeedService.bulkSaveReviewTopicFeedInfo(request))
    }
}