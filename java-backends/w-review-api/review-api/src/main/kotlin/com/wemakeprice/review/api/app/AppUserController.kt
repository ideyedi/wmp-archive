package com.wemakeprice.review.api.app

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.user.UserService
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.dto.UserProfileInfo
import com.wemakeprice.review.api.user.dto.UserProfileModifyResponse
import com.wemakeprice.review.api.user.dto.UserRequest
import com.wemakeprice.review.api.user.dto.UserValidResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.core.exception.ReviewRequireLoginException
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/app/user")
@Api(tags = ["리뷰2.0 - (APP) 유저 도메인 API"], description = "유저 정보를 관리")
class AppUserController(
        private val userService: UserService
) {
    private val isApp = true

    @ApiOperation(value = "유저 닉네임 유효성 검사")
    @GetMapping(value = ["/valid/{nickname}", "/valid"], produces = ["application/json"])
    fun getValidNickname(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @PathVariable(required = false)
            @ApiParam(name = "nickname", value = "유저 닉네임", defaultValue = "")
            nickname: String?
    ): Response<UserValidResponse> {
        userService.validNickname(headerMId, nickname)

        return Response(
                data = UserValidResponse()
        )
    }

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성가능 후기", notes = "작성가능 후기")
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
                            headerMId, lastOrderOptionNo, limit
                    )
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성한 후기", notes = "작성한 후기")
    @GetMapping("/review/{mId}", produces = ["application/json"])
    fun getUserReviewList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ) =
            Response(
                    data = userService.getUserReviewListByLastReviewSeq(headerMId, mId, lastReviewSeq, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "작성한 후기", notes = "작성한 후기")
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
                    data = userService.getUserReviewListByLastReviewSeq(headerMId, lastReviewSeq, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 프로필", notes = "유저 프로필")
    @GetMapping("/profile/{mId}", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "lastOrderOptionNo", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 오더 번호", required = false, defaultValue = "-1")
            lastOrderOptionNo: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ) =
            Response(
                    data = userService.getUserProfileInfoByLastSeq(mId, lastReviewSeq, lastOrderOptionNo, limit)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 프로필", notes = "유저 프로필")
    @GetMapping("/profile", produces = ["application/json"])
    fun getUserProfileInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
            headerMId: Long?,

            @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
            lastReviewSeq: Long,

            @RequestParam(name = "lastOrderOptionNo", required = false, defaultValue = "-1")
            @ApiParam(value = "마지막 오더 번호", required = false, defaultValue = "-1")
            lastOrderOptionNo: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
            limit: Long
    ): Response<UserProfileInfo> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userService.getUserProfileInfoByLastSeq(headerMId, lastReviewSeq, lastOrderOptionNo, limit)
        )
    }

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "유저 정보 수정")
    @PutMapping("/profile/modify")
    fun putUserProfile(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?,

            @RequestBody
            @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
            userRequest: UserRequest
    ): Response<UserProfileModifyResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = userService.putUserProfile(isApp, headerMId, userRequest)
        )
    }
}
