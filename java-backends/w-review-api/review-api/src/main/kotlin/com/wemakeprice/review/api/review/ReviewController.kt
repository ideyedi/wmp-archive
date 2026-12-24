package com.wemakeprice.review.api.review

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.attachfile.ImageService
import com.wemakeprice.review.api.review.dto.*
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.core.exception.ReviewRequireLoginException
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
@Api(tags = ["리뷰2.0 - 리뷰 도메인 API"], description = "리뷰 데이터를 관리")
class ReviewController(
        private val reviewService: ReviewService,
        private val imageService: ImageService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = false
    private val isIncludeParentProd = true

    @ApiOperation(value = "단일 리뷰 정보")
    @GetMapping("/{reviewSeq}/detail")
    fun getReviewDetail(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                        reviewSeq: BigInteger
    ): Response<ReviewDetail> =
            Response(
                    data = reviewService.getReviewDetail(mId, reviewSeq, isApp, userAgentType)
            )

    @ApiOperation(value = "특정 구매후기에 등록된 이미지들")
    @GetMapping("/{reviewSeq}/photo")
    fun getReviewPhoto(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                       @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                       mId: Long?,

                       @PathVariable
                       @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                       reviewSeq: BigInteger
    ) = Response(
            data = reviewService.getReviewPhoto(mId, reviewSeq)
    )

    @ApiOperation(value = "구매후기 수정창에 필요한 데이터")
    @GetMapping("/{reviewSeq}/modify/info")
    fun getReviewModify(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                        reviewSeq: BigInteger
    ): Response<ModifyReviewInfo> =
            Response(
                    data = reviewService.getReviewModify(mId, reviewSeq, isApp, userAgentType)
            )

    @ApiOperation(value = "구매후기 신고")
    @PostMapping("/{reviewSeq}/report")
    fun postReviewReport(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                         @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                         mId: Long,

                         @PathVariable
                         @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                         reviewSeq: BigInteger,

                         @RequestBody
                         @ApiParam(name = "reportRequest", value = "신고 파라미터", required = true)
                         reportRequest: ReportRequest
    ) =
            Response(
                    data = reviewService.postReviewReport(mId, reviewSeq, reportRequest)
            )

    @ApiOperation(value = "구매후기 수정")
    @PutMapping("/{reviewSeq}/modify")
    fun putReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                  @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                  mId: Long,

                  @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                  @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                  userAgentType: String,

                  @PathVariable
                  @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                  reviewSeq: BigInteger,

                  @RequestBody
                  @ApiParam(name = "reviewRequest", value = "신고 파라미터", required = true)
                  reviewRequest: ReviewRequest
    ): Response<DefaultResponse> =
            Response(
                    data = reviewService.putReview(mId,
                                                   reviewSeq,
                                                   userAgentType,
                                                   reviewRequest,
                                                   validatorUtil.validateAndTrimContent(reviewRequest.content))
            )

    @ApiOperation(value = "구매후기 도움이 돼요")
    @PutMapping("/{reviewSeq}/helpful")
    fun putReviewHelpful(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                         @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                         mId: Long,

                         @PathVariable
                         @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                         reviewSeq: BigInteger
    ) =
            Response(
                    data = reviewService.putReviewHelpful(mId, reviewSeq)
            )

    @ApiOperation(value = "구매후기 도움이 안돼요")
    @PutMapping("/{reviewSeq}/unhelpful")
    fun putReviewUnHelpful(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                           @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                           mId: Long,

                           @PathVariable
                           @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                           reviewSeq: BigInteger
    ) =
            Response(
                    data = reviewService.putReviewUnHelpful(mId, reviewSeq)
            )

    @ApiOperation(value = "구매후기 삭제")
    @DeleteMapping("/{reviewSeq}/delete")
    fun deleteReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                     @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                     mId: Long?,

                     @PathVariable
                     @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                     reviewSeq: BigInteger
    ): Response<DefaultResponse> {
        if (mId == null) {
            throw ReviewRequireLoginException()
        }

        return Response(
                data = reviewService.deleteReview(mId, reviewSeq)
        )
    }

    @ApiOperation(value = "구매후기 이미지 업로드")
    @PostMapping("/image")
    fun imageUpload(
            request: HttpServletRequest,
            @RequestHeader(name = WmpHeaderKey.MID, required = true)
            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
            mId: Long,

            @RequestPart(name = "file")
            @ApiParam(value = "이미지 파일") file: MultipartFile
    ) =
            Response(
                    data = imageService.reviewImageUpload20(mId, request)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 단일 리뷰 정보 (마이페이지>구매후기>단건 상세보기)")
    @GetMapping("/$API_VERSION_2_1/{reviewSeq}/detail")
    fun getReviewDetailSurvey(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                              @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                              mId: Long,

                              @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                              @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                              userAgentType: String,

                              @PathVariable
                              @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                              reviewSeq: BigInteger
    ) = Response(
            data = reviewService.getReviewDetailV2(mId, reviewSeq, isApp, userAgentType)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 구매후기 수정창에 필요한 데이터")
    @GetMapping("/$API_VERSION_2_1/{reviewSeq}/modify/info")
    fun getReviewModifySurvey(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                              @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                              mId: Long,

                              @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                              @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                              userAgentType: String,

                              @PathVariable
                              @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                              reviewSeq: BigInteger
    ): Response<ModifyReviewInfo> = Response(
            data = reviewService.getReviewModifyV2(mId, reviewSeq, isApp, userAgentType)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 구매후기 수정")
    @PutMapping("/$API_VERSION_2_1/{reviewSeq}/modify")
    fun putReviewSurvey(@RequestHeader(name = WmpHeaderKey.MID, required = true)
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
                        reviewSurveyRequest: ReviewSurveyRequest
    ): Response<DefaultResponse> = Response(
            data = reviewService.putReviewSurvey(mId,
                                                 reviewSeq,
                                                 userAgentType,
                                                 reviewSurveyRequest,
                                                 validatorUtil.validateAndTrimContent(reviewSurveyRequest.content))
    )
}
