package com.wemakeprice.review.api.app

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.ProductService
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.dto.ReviewSurveyRequest
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.lib.ValidatorUtil
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app/product")
@Api(tags = ["리뷰2.0 - (APP) 상품 도메인 API"], description = "상품에 속하는 리뷰 데이터들을 관리")
class AppProductController(
        private val productService: ProductService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = true
    private val isIncludeParentProd = true

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/{orderOptionNo}/writable")
    fun getWritableProductOption(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                                 @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                                 mId: Long,

                                 @PathVariable
                                 @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                                 orderOptionNo: BigInteger
    ) =
            Response(
                    data = productService.getWritableProductOption(isApp, mId, orderOptionNo)
            )

    @ApiOperation(value = "특정 상품의 포토 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{productNo}/review/photo")
    fun getPhotoReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @PathVariable
                        @ApiParam(name = "productNo", value = "상품번호", required = true)
                        productNo: BigInteger,

                        @RequestParam(required = false, defaultValue = "-1")
                        @ApiParam(name = "lastAttachSeq",
                                  value = "리스트로 보여줄 경우 마지막 이미지 키 (처음부터면 -1)",
                                  required = false, defaultValue = "-1")
                        lastAttachSeq: BigInteger,

                        @RequestParam(required = false, defaultValue = "10")
                        @ApiParam(name = "limit",
                                  value = "리턴 개수",
                                  required = false)
                        limit: Long
    ) = Response(
            data = productService.getPhotoReviewsByLastAttachSeq(mId,
                                                                 productNo,
                                                                 lastAttachSeq,
                                                                 limit,
                                                                 isIncludeParentProd)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "특정 상품의 구매후기 작성")
    @PostMapping("/{orderOptionNo}/review")
    fun postReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                   @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                   mId: Long,

                   @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                   @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                   userAgentType: String,

                   @PathVariable
                   @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                   orderOptionNo: BigInteger,

                   @RequestBody
                   @ApiParam(name = "reviewRequest", value = "필요 파라미터", required = true)
                   reviewRequest: ReviewRequest
    ): Response<DefaultResponse> =
            Response(
                    data = productService.postReview(
                            mId,
                            userAgentType,
                            orderOptionNo,
                            reviewRequest,
                            validatorUtil.validateAndTrimContent(reviewRequest.content)
                    )
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_2_1/{orderOptionNo}/writable")
    fun getWritableProductOptionSurvey(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                                       @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                                       mId: Long,

                                       @PathVariable
                                       @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                                       orderOptionNo: BigInteger
    ) = Response(
            data = productService.getWritableProductOptionV2(isApp, mId, orderOptionNo)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 특정 상품의 구매후기 작성")
    @PostMapping("/$API_VERSION_2_1/{orderOptionNo}/review")
    fun postReviewSurvey(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                         @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                         mId: Long,

                         @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                         @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                         userAgentType: String,

                         @PathVariable
                         @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                         orderOptionNo: BigInteger,

                         @RequestBody
                         @ApiParam(name = "reviewSurveyRequest", value = "필요 파라미터", required = true)
                         reviewSurveyRequest: ReviewSurveyRequest
    ): Response<DefaultResponse> =
            Response(
                    data = productService.postReviewSurvey(
                            mId,
                            userAgentType,
                            orderOptionNo,
                            reviewSurveyRequest,
                            validatorUtil.validateAndTrimContent(reviewSurveyRequest.content)
                    )
            )
}
