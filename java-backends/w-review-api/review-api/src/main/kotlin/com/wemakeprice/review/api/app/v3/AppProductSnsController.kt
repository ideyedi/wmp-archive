package com.wemakeprice.review.api.app.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.v3.ReviewSnsService
import com.wemakeprice.review.common.constants.API_VERSION_3_0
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
@Api(tags = ["리뷰3.0 - (APP) 상품 도메인 API"], description = "상품에 속하는 리뷰 데이터들을 관리")
class AppProductSnsController(
        private val productSnsService: ProductSnsService,
        private val reviewSnsService: ReviewSnsService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_3_0 특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_3_0/{orderOptionNo}/writable")
    fun getWritableProductOptionSns(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                                    @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                                    mId: Long,

                                    @PathVariable
                                    @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                                    orderOptionNo: BigInteger
    ) = Response(
            data = reviewSnsService.getWritableProductOptionSns(isApp, mId, orderOptionNo)
    )

    @ApiOperation(value = "$API_VERSION_3_0 특정 상품의 구매후기 작성")
    @PostMapping("/$API_VERSION_3_0/{orderOptionNo}/review")
    fun postReviewSns(@RequestHeader(name = WmpHeaderKey.MID, required = true)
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
                    data = productSnsService.postReviewSns(
                            mId,
                            userAgentType,
                            orderOptionNo,
                            reviewRequest,
                            validatorUtil.validateAndTrimContent(reviewRequest.content)
                    )
            )
}
