package com.wemakeprice.review.api.admin.topic.v4.channel

import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicDto
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicModifyDto
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicModifyParam
import com.wemakeprice.review.api.admin.topic.v4.channel.dto.ReviewChannelTopicParam
import com.wemakeprice.review.api.error.ErrorStatus
import com.wemakeprice.review.api.util.WmpUriUtils
import com.wemakeprice.review.constants.AdminHeaderKey
import com.wemakeprice.review.core.Response
import io.swagger.annotations.*
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.web.bind.annotation.*
import springfox.documentation.swagger2.annotations.EnableSwagger2
import java.math.BigInteger


@RestController
@EnableSwagger2
@RequestMapping("admin")
@EnableAutoConfiguration
@Api(tags = ["어드민 API - 채널 토픽"], description = "어드민 > 채널 토픽 API")
@ApiResponses(value = [
    ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus::class),
    ApiResponse(code = 404, message = "Not Found"),
    ApiResponse(code = 500, message = "Failure")
])
class AdminChannelTopicController(
        private val adminChannelTopicService: AdminChannelTopicService
) {
    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/channel/topics"],
                    produces = ["application/json"])
    @ApiOperation(value = "채널 토픽 목록 조회", notes = "채널토픽 목록 조회 정보 반환")
    fun getReviewChannelTopicInfoList(
            @RequestParam(name = "topicName", required = false)
            @ApiParam(value = "토픽명")
            topicName: String? = null,

            @RequestParam(name = "dispStartDt", required = true)
            @ApiParam(value = "전시 시작일(yyyy-MM-dd)")
            dispStartDt: String,

            @RequestParam(name = "dispEndDt", required = true)
            @ApiParam(value = "전시 종료일(yyyy-MM-dd)")
            dispEndDt: String,

            @RequestParam(name = "useYn", required = false)
            @ApiParam(value = "사용여부(y/n)")
            useYn: String? = null
    ): Response<List<ReviewChannelTopicDto>> {
        return Response(adminChannelTopicService.getReviewChannelTopicInfoList(ReviewChannelTopicParam(
                topicName,
                dispStartDt,
                dispEndDt,
                useYn)))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/channel/topics/{topicSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "채널 토픽 상세보기", notes = "채널토픽 상세 정보 반환")
    fun getReviewChannelTopicInfoDetail(
            @PathVariable
            @ApiParam(name = "topicSeq", value = "토픽 SEQ", required = true)
            topicSeq: BigInteger
    ): Response<ReviewChannelTopicDto> {
        return Response(adminChannelTopicService.getReviewChannelTopicInfoDetail(topicSeq));
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(
            method = [RequestMethod.POST],
            path = ["/channel/topic"],
            produces = ["application/json"]
    )
    @ApiOperation(value = "채널 토픽 정보 저장", notes = "채널 토픽 정보 저장")
    fun saveReviewChannelTopicInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String?,

            @RequestBody
            reviewChannelTopicModifyParam: ReviewChannelTopicModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminChannelTopicService.saveReviewChannelTopicInfo(ReviewChannelTopicModifyDto(
                reviewChannelTopicModifyParam.topicName,
                reviewChannelTopicModifyParam.priority,
                reviewChannelTopicModifyParam.dispStartDt,
                reviewChannelTopicModifyParam.dispEndDt,
                reviewChannelTopicModifyParam.useYn,
                WmpUriUtils.decode(empNo))))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(
            method = [RequestMethod.PUT],
            path = ["/channel/topic/{topicSeq}"],
            produces = ["application/json"]
    )
    @ApiOperation(value = "채널 토픽 정보 수정", notes = "채널 토픽 정보 수정")
    fun updateReviewChannelTopicInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String,

            @PathVariable
            @ApiParam(name = "topicSeq", value = "토픽 SEQ", required = true)
            topicSeq: BigInteger,

            @RequestBody
            reviewChannelTopicModifyParam: ReviewChannelTopicModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminChannelTopicService.updateReviewChannelTopicInfo(ReviewChannelTopicModifyDto(
                reviewChannelTopicModifyParam.topicName,
                reviewChannelTopicModifyParam.priority,
                reviewChannelTopicModifyParam.dispStartDt,
                reviewChannelTopicModifyParam.dispEndDt,
                reviewChannelTopicModifyParam.useYn,
                WmpUriUtils.decode(empNo)), topicSeq))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/channel/topic/names"],
                    produces = ["application/json"])
    @ApiOperation(value = "채널 토픽 이름 목록 조회", notes = "채널토픽 이름 목록 정보 반환")
    fun getReviewChannelTopicInfoByTopicNameList(
    ): Response<List<String>> {
        return Response(adminChannelTopicService.getReviewChannelTopicInfoByTopicNameList())
    }
}