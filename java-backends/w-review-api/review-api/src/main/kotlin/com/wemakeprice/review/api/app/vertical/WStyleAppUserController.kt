package com.wemakeprice.review.api.app.vertical

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.UserProfilesRequest
import com.wemakeprice.review.api.user.vertical.VerticalUserService
import com.wemakeprice.review.common.constants.API_CHANNEL_WSTYLE
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.enums.ReviewChannel
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/app/$API_CHANNEL_WSTYLE/user")
@Api(tags = ["리뷰2.0 - (WSTYLE APP) 유저 도메인 API"], description = "유저 정보를 관리")
class WStyleAppUserController(
        private val userService: VerticalUserService
) {
    private val isApp = true
    private val reviewChannel = ReviewChannel.W_STYLE

    @ApiOperation(value = "나의 작성가능 후기", notes = "작성가능 후기")
    @GetMapping("/product/writable", produces = ["application/json"])
    fun getUserWritableProductList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "lastOrderOptionNo", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 오더 번호", required = false, defaultValue = "-1")
            lastOrderOptionNo: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ) =
            Response(
                    data = userService.getUserWritableProductListByLastOrderOptionNo(
                            headerMId, lastOrderOptionNo, limit, reviewChannel
                    )
            )

    @ApiOperation(value = "나의 작성한 후기", notes = "작성한 후기")
    @GetMapping("/review", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
            headerMId: Long,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ) =
            Response(
                    data = userService.getUserReviewListByLastReviewSeq(
                            headerMId, lastReviewSeq, limit, reviewChannel)
            )

    @ApiOperation(value = "유저 Profile 정보", notes = "유저 Profile 정보")
    @PostMapping("/profiles", produces = ["application/json"])
    fun getUserProfiles(
            @RequestBody
            @ApiParam(name = "mIdList", value = "mIdList", required = true)
            userProfilesRequest: UserProfilesRequest
    ) =
            Response(
                    data = userProfilesRequest.midList.let { userService.getTbUsers(it) }
            )
}