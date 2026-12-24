package com.wemakeprice.review.api.app.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.ReviewSnsService
import com.wemakeprice.review.api.review.v3.dto.ModifyReviewInfoSns
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.lib.ValidatorUtil
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app")
@Api(tags = ["리뷰3.0 - (APP) 리뷰 도메인 API"], description = "리뷰 데이터를 관리")
class AppReviewSnsController(
        private val reviewSnsService: ReviewSnsService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = true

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
                     @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
                     reviewRequest: ReviewRequest
    ): Response<ReviewModifyResponse> = Response(
            data = reviewSnsService.putReviewSns(mId,
                                                 reviewSeq,
                                                 userAgentType,
                                                 reviewRequest,
                                                 isApp,
                                                 validatorUtil.validateAndTrimContent(reviewRequest.content))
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
