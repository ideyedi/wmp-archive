package com.wemakeprice.review.api.user.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.dto.ReportRequest
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.user.constant.UserConstant
import com.wemakeprice.review.api.user.constant.UserConstant.defaultWebReviewLimit
import com.wemakeprice.review.api.user.v3.dto.*
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import java.math.BigInteger
import java.time.LocalDate

@RestController
@RequestMapping("/user")
@Api(tags = ["리뷰3.0 - 유저 도메인 API"], description = "유저 정보를 관리")
class UserSnsController(
        private val userSnsService: UserSnsService
) {
    private val isApp = false

    @ApiOperation(value = "$API_VERSION_3_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_3_0/review/{mId}", produces = ["application/json"])
    fun getUserReviewSnsList(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "$defaultWebReviewLimit")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "$defaultWebReviewLimit")
            limit: Long
    ): Response<UserReviewSnsList> =
            Response(
                    data = userSnsService.getUserReviewSnsListByPage(mId, headerMId, page, limit)
            )

    @ApiOperation(value = "$API_VERSION_3_0 작성한 후기", notes = "작성한 후기")
    @GetMapping("/$API_VERSION_3_0/review", produces = ["application/json"])
    fun getUserReviewSnsList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "$defaultWebReviewLimit")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "$defaultWebReviewLimit")
            limit: Long
    ): Response<UserReviewSnsList> =
            Response(
                    data = userSnsService.getUserReviewSnsListByPage(headerMId, page, limit)
            )

    @ApiOperation(value = "$API_VERSION_3_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_3_0/profile/{mId}", produces = ["application/json"])
    fun getUserProfileSnsInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = false)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false)
            headerMId: Long?,

            @PathVariable("mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId (base64 encoded)", required = true)
            mId: String,

            @RequestParam(name = "reviewPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성한 리뷰 페이지", required = false, defaultValue = "1")
            reviewPage: Long,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "리턴 개수", required = false)
            limit: Long?
    ): Response<UserProfileSnsInfo> =
            Response(
                    data = userSnsService.getUserProfileSnsInfoByPage(isApp, mId, headerMId, reviewPage, limit)
            )

    @ApiOperation(value = "$API_VERSION_3_0 유저 프로필", notes = "유저 프로필")
    @GetMapping("/$API_VERSION_3_0/profile", produces = ["application/json"])
    fun getUserProfileSnsInfo(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "reviewPage", required = false, defaultValue = "1")
            @ApiParam(value = "작성한 리뷰 페이지", required = false, defaultValue = "1")
            reviewPage: Long,

            @RequestParam(name = "limit", required = false)
            @ApiParam(value = "리턴 개수", required = false)
            limit: Long?
    ): Response<UserProfileSnsInfo> =
            Response(
                    data = userSnsService.getUserProfileSnsInfoByPage(isApp, headerMId, reviewPage, limit)
            )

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
            headerMId: Long,

            @RequestBody
            @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
            userSnsRequest: UserSnsRequest
    ): Response<UserProfileSnsModifyResponse> =
            Response(
                    data = userSnsService.putUserProfileSns(isApp, headerMId, userSnsRequest)
            )

    @ApiOperation(value = "$API_VERSION_3_0 작성가능 후기", notes = "작성가능 후기")
    @GetMapping("/$API_VERSION_3_0/product/writable", produces = ["application/json"])
    fun getUserWritableProductList(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @RequestParam(name = "startDate",  required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @ApiParam(value = "검색 시작 날짜", required = false)
            startDate: LocalDate?,

            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @ApiParam(value = "검색 종료 날짜", required = false)
            endDate: LocalDate?,

            @RequestParam(name = "page", required = false, defaultValue = "1")
            @ApiParam(value = "페이지", required = false, defaultValue = "1")
            page: Long,

            @RequestParam(name = "limit", required = false, defaultValue = "${UserConstant.defaultWebWritableLimit}")
            @ApiParam(value = "리턴 개수", required = false, defaultValue = "${UserConstant.defaultWebWritableLimit}")
            limit: Long
    ): Response<UserWritableProductSnsInfo> =
            Response(
                    data = userSnsService.getUserSnsWritableProductListByPage(headerMId, startDate, endDate, page, limit)
            )

    @ApiOperation(value = "$API_VERSION_3_0 사용자 차단", notes = "사용자 차단")
    @PostMapping("/$API_VERSION_3_0/{mId}/ban")
    fun postUserBan(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId", required = true)
            mId: String
    ): Response<DefaultResponse> =
            Response(
                    data = userSnsService.postUserBan(mId, headerMId)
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

    @ApiOperation(value = "$API_VERSION_3_0 사용자 신고", notes = "사용자 신고")
    @PutMapping("/$API_VERSION_3_0/{mId}/report")
    fun putUserReport(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "피 신고 유저 mId", required = true)
            mId: String,

            @RequestBody
            @ApiParam(name = "reportRequest", value = "신고 파라미터", required = true)
            reportRequest: ReportRequest
    ) =
            Response(
                    data = userSnsService.putUserReport(headerMId, mId, reportRequest)
            )

    @ApiOperation(value = "$API_VERSION_3_0 사용자 신고 해제", notes = "사용자 신고 해제")
    @PutMapping("/$API_VERSION_3_0/{mId}/report/cancel")
    fun putUserReportCancel(
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            headerMId: Long?,

            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "피 신고 유저 mId", required = true)
            mId: String,

            @RequestParam(name = "reviewSeq", required = false)
            @ApiParam(name = "reviewSeq", value = "리뷰 Seq", required = false)
            reviewSeq: BigInteger?
    ) =
            Response(
                    data = userSnsService.putUserReportCancel(headerMId,
                                                              mId,
                                                              reviewSeq,
                                                              false) // TODO :: reviewSeq, isApp 수정 필요
            )
}