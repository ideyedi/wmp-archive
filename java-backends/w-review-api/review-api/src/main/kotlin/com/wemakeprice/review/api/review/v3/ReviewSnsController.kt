package com.wemakeprice.review.api.review.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.attachfile.VodService
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.dto.ModifyReviewInfoSns
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.lib.ValidatorUtil
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.math.BigInteger
import javax.servlet.http.HttpServletRequest

@RestController
@RequestMapping("")
@Api(tags = ["리뷰3.0 - 리뷰 도메인 API"], description = "리뷰 데이터를 관리")
class ReviewSnsController(
        private val reviewSnsService: ReviewSnsService,
        private val vodService: VodService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = false

    @ApiOperation(value = "$API_VERSION_3_0 단일 리뷰 정보")
    @GetMapping("/$API_VERSION_3_0/{reviewSeq}/detail")
    fun getReviewDetailSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                           @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                           mId: Long,

                           @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                           @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                           userAgentType: String,

                           @PathVariable
                           @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                           reviewSeq: BigInteger
    ) = Response(
            data = reviewSnsService.getReviewDetailSns(mId, reviewSeq, isApp, userAgentType)
    )

    @ApiOperation(value = "$API_VERSION_3_0 구매후기 수정창에 필요한 데이터")
    @GetMapping("/$API_VERSION_3_0/{reviewSeq}/modify/info")
    fun getReviewModifySns(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                           @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                           mId: Long,

                           @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                           @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                           userAgentType: String,

                           @PathVariable
                           @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                           reviewSeq: BigInteger
    ): Response<ModifyReviewInfoSns> = Response(
            data = reviewSnsService.getReviewModifySns(mId, reviewSeq, isApp, userAgentType)
    )

    @ApiOperation(value = "$API_VERSION_3_0 구매후기 수정")
    @PutMapping("/$API_VERSION_3_0/{reviewSeq}/modify")
    fun putReviewSns(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                     @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                     mId: Long,

                     @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                     @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                     userAgentType: String,

                     @PathVariable
                     @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                     reviewSeq: BigInteger,

                     @RequestBody
                     @ApiParam(name = "reviewSurveyRequest", value = "등록 파라미터", required = true)
                     reviewRequest: ReviewRequest
    ): Response<ReviewModifyResponse> = Response(
            data = reviewSnsService.putReviewSns(mId,
                                                 reviewSeq,
                                                 userAgentType,
                                                 reviewRequest,
                                                 isApp,
                                                 validatorUtil.validateAndTrimContent(reviewRequest.content))
    )

    @ApiOperation(value = "$API_VERSION_3_0 구매후기 동영상 업로드")
    @PostMapping("/$API_VERSION_3_0/vod")
    fun vodUpload(
            request: HttpServletRequest,

            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            mId: Long,

            @RequestPart(name = "file")
            @ApiParam(value = "첨부 파일", required = true)
            file: MultipartFile,

            @RequestParam
            @ApiParam(value = "동영상 재생시간 (seconds)", required = true)
            duration: Int,

            @RequestPart(name = "thumb")
            @ApiParam(value = "이미지 파일", required = true)
            thumb: MultipartFile
    ) =
            Response(
                    data = vodService.upload(mId, request, duration)
            )

    @ApiOperation(value = "$API_VERSION_3_0 구매후기 신고 해제")
    @PutMapping("/$API_VERSION_3_0/{reviewSeq}/report/cancel")
    fun putReviewReportCancel(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                              @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                              mId: Long,

                              @PathVariable
                              @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                              reviewSeq: BigInteger
    ) =
            Response(
                    data = reviewSnsService.putReviewReportCancel(mId, reviewSeq, isApp)
            )
}
