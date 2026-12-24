package com.wemakeprice.review.api.app.v4

import com.wemakeprice.green.web.client.header.UserAgentType
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.v3.dto.ReviewModifyResponse
import com.wemakeprice.review.api.review.v4.ReviewServiceV4
import com.wemakeprice.review.api.review.v4.dto.ModifyReviewInfoV4
import com.wemakeprice.review.api.review.v4.dto.OgTagRequest
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
import com.wemakeprice.review.common.OgTagService
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.lib.ValidatorUtil
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app")
@Api(tags = ["리뷰4.0 - (APP) 리뷰 도메인 API"], description = "리뷰 데이터를 관리")
class AppReviewControllerV4(
        private val reviewServiceV4: ReviewServiceV4,
        private val ogTagService: OgTagService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_4_0 단일 리뷰 정보")
    @GetMapping("/$API_VERSION_4_0/{reviewSeq}/detail")
    fun getReviewDetail(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                        reviewSeq: BigInteger,

                        @RequestParam
                        @ApiParam(name = "limit", value = "댓글 제한 갯수", required = false, defaultValue = "20")
                        limit: Int
    ) = Response(
            data = reviewServiceV4.getReviewDetail(mId, reviewSeq, isApp, limit)
    )

    @ApiOperation(value = "$API_VERSION_4_0 일반 게시글 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_4_0/writable")
    fun getWritableGeneral(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                           @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                           mId: Long
    ) = Response(
            data = reviewServiceV4.getWritableGeneralV4(isApp, mId)
    )

    @ApiOperation(value = "$API_VERSION_4_0 일반 게시글 작성")
    @PostMapping("/$API_VERSION_4_0")
    fun postGeneral(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                    @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                    mId: Long,

                    @RequestBody
                    @ApiParam(name = "reviewRequest", value = "필요 파라미터", required = true)
                    reviewRequest: ReviewRequestV4
    ): Response<DefaultResponse> =
            Response(
                    data = reviewServiceV4.postGeneral(
                            mId,
                            UserAgentType.APP.toString(),
                            reviewRequest,
                            validatorUtil.validateAndTrimContent(reviewRequest.content)
                    )
            )

    @ApiOperation(value = "$API_VERSION_4_0 구매후기및 일반글 수정창에 필요한 데이터")
    @GetMapping("/$API_VERSION_4_0/{reviewSeq}/modify/info")
    fun getReviewModifyInfo(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                            mId: Long,

                            @PathVariable
                            @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                            reviewSeq: BigInteger
    ): Response<ModifyReviewInfoV4> = Response(
            data = reviewServiceV4.getModifyInfo(mId, reviewSeq, isApp, UserAgentType.APP.toString())
    )

    @ApiOperation(value = "$API_VERSION_4_0 구매후기및 일반글 수정")
    @PutMapping("/$API_VERSION_4_0/{reviewSeq}")
    fun putReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                  @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                  mId: Long,

                  @PathVariable
                  @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                  reviewSeq: BigInteger,

                  @RequestBody
                  @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
                  reviewRequest: ReviewRequestV4
    ): Response<ReviewModifyResponse> = Response(
            data = reviewServiceV4.putReview(mId,
                                             reviewSeq,
                                             UserAgentType.APP.toString(),
                                             reviewRequest,
                                             isApp,
                                             validatorUtil.validateAndTrimContent(reviewRequest.content))
    )

    @ApiOperation(value = "$API_VERSION_4_0 구매후기및 일반글 삭제")
    @DeleteMapping("/$API_VERSION_4_0/{reviewSeq}")
    fun deleteReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                     @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                     mId: Long,

                     @PathVariable
                     @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                     reviewSeq: BigInteger
    ) =
            Response(
                    data = reviewServiceV4.deleteReview(mId, reviewSeq)
            )


    @ApiOperation(value = "$API_VERSION_4_0 OgTag 정보 가져오기 (작성및 수정중 주기적으로 호출되는 api)")
    @PostMapping("/$API_VERSION_4_0/ogTag")
    fun getOgTagMetaInfo(@RequestBody
                         @ApiParam(name = "ogTagUri", value = "ogTagUri", required = true)
                         ogTagRequest: OgTagRequest
    ) =
            Response(
                    data = ogTagService.getOgTagInfo(ogTagRequest.url)
            )

    @ApiOperation(value = "$API_VERSION_4_0 게시물 신고 해제")
    @PutMapping("/$API_VERSION_4_0/{reviewSeq}/report/cancel")
    fun putReviewReportCancel(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                              @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                              mId: Long,

                              @PathVariable
                              @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                              reviewSeq: BigInteger
    ) =
        Response(
            data = reviewServiceV4.putReviewReportCancelWrap(mId, reviewSeq, isApp)
        )
}