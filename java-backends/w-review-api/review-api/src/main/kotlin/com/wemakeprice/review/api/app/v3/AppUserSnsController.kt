package com.wemakeprice.review.api.app.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.v3.UserSnsService
import com.wemakeprice.review.api.user.v3.dto.UserProfileAccessRequest
import com.wemakeprice.review.api.user.v3.dto.UserProfileSnsInfo
import com.wemakeprice.review.api.user.v3.dto.UserProfileSnsModifyResponse
import com.wemakeprice.review.api.user.v3.dto.UserSnsRequest
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.core.exception.ReviewRequireLoginException
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import java.math.BigInteger
import java.time.LocalDate

@RestController
@RequestMapping("/app/user")
@Api(tags = ["리뷰3.0 - (APP) 유저 도메인 API"], description = "유저 정보를 관리")
class AppUserSnsController(
    private val userSnsService: UserSnsService
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_3_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_3_0/review/{mId}", produces = ["application/json"])
    fun getUserReviewSnsList(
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
            data = userSnsService.getUserReviewSnsListByLastReviewSeq(headerMId, mId, lastReviewSeq, limit)
        )

    @ApiOperation(value = "$API_VERSION_3_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_3_0/review", produces = ["application/json"])
    fun getUserReviewSnsList(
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
            data = userSnsService.getUserReviewSnsListByLastReviewSeq(headerMId, lastReviewSeq, limit)
        )

    @ApiOperation(value = "$API_VERSION_3_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_3_0/profile/{mId}", produces = ["application/json"])
    fun getUserProfileSnsInfo(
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
            data = userSnsService.getUserProfileSnsInfoByLastSeq(isApp, mId, headerMId, lastReviewSeq, limit)
        )

    @ApiOperation(value = "$API_VERSION_3_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_3_0/profile", produces = ["application/json"])
    fun getUserProfileSnsInfo(
        @RequestHeader(name = WmpHeaderKey.MID, required = true)
        @ApiParam(name = WmpHeaderKey.MID, required = true, value = "유저 mId")
        headerMId: Long?,

        @RequestParam(name = "lastReviewSeq", required = false, defaultValue = "-1")
        @ApiParam(value = "마지막 리뷰 키", required = false, defaultValue = "-1")
        lastReviewSeq: Long,

        @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
        @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
        limit: Long
    ): Response<UserProfileSnsInfo> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
            data = userSnsService.getUserProfileSnsInfoByLastSeq(isApp, headerMId, lastReviewSeq, limit)
        )
    }

    @ApiOperation(value = "$API_VERSION_3_0 프로필 공개 여부 수정")
    @PutMapping("/$API_VERSION_3_0/profile/accessibility/modify")
    fun putUserProfileAccessibleYn(
        @RequestHeader(name = WmpHeaderKey.MID, required = true)
        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
        headerMId: Long,

        @RequestBody
        @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
        userProfileAccessRequest: UserProfileAccessRequest
    ): Response<DefaultResponse> =
        Response(
            data = userSnsService.updateUserProfileAccessibleYn(headerMId, userProfileAccessRequest)
        )

    @ApiOperation(value = "$API_VERSION_3_0 유저 정보 수정")
    @PutMapping("/$API_VERSION_3_0/profile/modify")
    fun putUserProfile(
        @RequestHeader(name = WmpHeaderKey.MID, required = true)
        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
        headerMId: Long?,

        @RequestBody
        @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
        userSnsRequest: UserSnsRequest
    ): Response<UserProfileSnsModifyResponse> {
        if (headerMId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
            data = userSnsService.putUserProfileSns(isApp, headerMId, userSnsRequest)
        )
    }

    @ApiOperation(value = "$API_VERSION_3_0 작성가능 후기", notes = "작성가능 후기")
    @GetMapping("/$API_VERSION_3_0/product/writable", produces = ["application/json"])
    fun getUserWritableProductList(
        @RequestHeader(name = WmpHeaderKey.MID, required = true)
        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
        headerMId: Long,

        @RequestParam(name = "lastOrderOptionNo", required = false, defaultValue = "-1")
        @ApiParam(value = "마지막 오더 번호", required = false, defaultValue = "-1")
        lastOrderOptionNo: Long,

        @RequestParam(name = "startDate",  required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @ApiParam(value = "검색 시작 날짜", required = false)
        startDate: LocalDate?,

        @RequestParam(name = "endDate", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @ApiParam(value = "검색 종료 날짜", required = false)
        endDate: LocalDate?,

        @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
        @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultAppReviewLimit}")
        limit: Long
    ) =
        Response(
            data = userSnsService.getUserSnsWritableProductListByLastOrderOptionNo(
                headerMId, startDate, endDate, lastOrderOptionNo, limit
            )
        )

    @ApiOperation(value = "$API_VERSION_3_0 사용자 차단 해제", notes = "사용자 차단 해제")
    @PutMapping("/$API_VERSION_3_0/{mId}/ban/cancel")
    fun putUserBanCancel(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "reviewSeq", required = false)
            @ApiParam(value = "리뷰 키", required = false)
            reviewSeq: BigInteger?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ): Response<ReviewModifyResponse> =
            Response(
                    data = userSnsService.putUserBanCancel(mId, headerMId, reviewSeq, isApp)
            )
}
