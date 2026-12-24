package com.wemakeprice.review.api.admin.follow.v4

import com.wemakeprice.review.api.admin.common.dto.ResultMessageAdmin
import com.wemakeprice.review.api.admin.follow.v4.dto.*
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
@Api(tags = ["어드민 API - 팔로우"], description = "어드민 > 팔로우 추천 API ")
@ApiResponses(value = [
    ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus::class),
    ApiResponse(code = 404, message = "Not Found"),
    ApiResponse(code = 500, message = "Failure")
])
class AdminFollowRecommendController(
        private val adminFollowRecommendService: AdminFollowRecommendService
) {

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/follow/recommendations"],
                    produces = ["application/json"])
    @ApiOperation(value = "팔로우 추천 목록", notes = "팔로우 추천 목록 조회 정보 반환")
    fun getReviewFollowRecommendInfoList(
            @RequestParam(name = "dispStartDt", required = true)
            @ApiParam(value = "전시 시작일(yyyy-MM-dd)")
            dispStartDt: String,

            @RequestParam(name = "dispEndDt", required = true)
            @ApiParam(value = "전시 종료일(yyyy-MM-dd)")
            dispEndDt: String,

            @RequestParam(name = "searchType", required = false)
            @ApiParam(value = "검색조건")
            searchType: FollowRecommendSearchEnumType? = null,

            @RequestParam(name = "searchContent", required = false)
            @ApiParam(value = "검색내용")
            searchContent: String? = null,

            @RequestParam(name = "useYn", required = false)
            @ApiParam(value = "사용여부(y/n)")
            useYn: String? = null
    ): Response<List<ReviewFollowRecommendDto>> {
        var reviewFollowRecommendParam = ReviewFollowRecommendParam(
                dispStartDt,
                dispEndDt,
                searchType,
                searchContent,
                useYn
        )
        return Response(adminFollowRecommendService.getReviewFollowRecommendInfoList(
                reviewFollowRecommendParam))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.GET],
                    path = ["/follow/recommendations/{recommendSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "팔로우 추천 상세보기", notes = "팔로우 추천 상세 정보 반환")
    fun getReviewFollowRecommendInfoDetail(
            @PathVariable
            @ApiParam(name = "recommendSeq", value = "팔로우 추천 SEQ", required = true)
            recommendSeq: BigInteger
    ): Response<ReviewFollowRecommendDto> {
        return Response(adminFollowRecommendService.getReviewFollowRecommendInfoDetail(recommendSeq))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.POST],
                    path = ["/follow/recommendation"],
                    produces = ["application/json"])
    @ApiOperation(value = "팔로우 추천 정보 저장", notes = "팔로우 추천 정보 저장")
    fun saveReviewFollowRecommendInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String,

            @RequestBody
            reviewFollowRecommendModifyParam: ReviewFollowRecommendModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminFollowRecommendService.saveReviewFollowRecommendInfo(ReviewFollowRecommendModifyDto(
                reviewFollowRecommendModifyParam.dispStartDt,
                reviewFollowRecommendModifyParam.dispEndDt,
                reviewFollowRecommendModifyParam.priority,
                reviewFollowRecommendModifyParam.useYn,
                mId = reviewFollowRecommendModifyParam.followMId,
                empNo = WmpUriUtils.decode(empNo)
        )))
    }

    @ApiResponses(value = [ApiResponse(code = 200,
                                       message = "Success")])
    @RequestMapping(method = [RequestMethod.PUT],
                    path = ["/follow/recommendation/{recommendSeq}"],
                    produces = ["application/json"])
    @ApiOperation(value = "팔로우 추천 정보 수정", notes = "팔로우 추천 정보 수정")
    fun updateReviewFollowRecommendInfo(
            @RequestHeader(name = AdminHeaderKey.ACCOUNT_ID, defaultValue = "")
            empNo: String,

            @PathVariable
            @ApiParam(name = "recommendSeq", value = "팔로우 추천 SEQ", required = true)
            recommendSeq: BigInteger,

            @RequestBody
            reviewFollowRecommendModifyParam: ReviewFollowRecommendModifyParam
    ): Response<ResultMessageAdmin> {
        return Response(adminFollowRecommendService.updateReviewFollowRecommendInfo(ReviewFollowRecommendModifyDto(
                reviewFollowRecommendModifyParam.dispStartDt,
                reviewFollowRecommendModifyParam.dispEndDt,
                reviewFollowRecommendModifyParam.priority,
                reviewFollowRecommendModifyParam.useYn,
                mId = reviewFollowRecommendModifyParam.followMId,
                empNo = WmpUriUtils.decode(empNo)), recommendSeq))
    }
}