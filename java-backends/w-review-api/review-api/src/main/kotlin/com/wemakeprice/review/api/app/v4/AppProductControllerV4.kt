package com.wemakeprice.review.api.app.v4

import com.wemakeprice.green.web.client.header.UserAgentType
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.v4.ProductServiceV4
import com.wemakeprice.review.api.review.v4.ReviewServiceV4
import com.wemakeprice.review.api.review.v4.dto.ReviewRequestV4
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
@RequestMapping("/app/product")
@Api(tags = ["리뷰4.0 - (APP) 상품 도메인 API"], description = "상품에 속하는 리뷰 데이터들을 관리")
class AppProductControllerV4(
        private val reviewServiceV4: ReviewServiceV4,
        private val productServiceV4: ProductServiceV4,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = true

    @ApiOperation(value = "$API_VERSION_4_0 특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_4_0/{orderOptionNo}/writable")
    fun getWritableProductOption(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                                 @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                                 mId: Long,

                                 @PathVariable
                                 @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                                 orderOptionNo: BigInteger
    ) = Response(
            data = reviewServiceV4.getWritableProductOption(isApp, mId, orderOptionNo)
    )

    @ApiOperation(value = "$API_VERSION_4_0 특정 상품의 구매후기 작성")
    @PostMapping("/$API_VERSION_4_0/{orderOptionNo}/review")
    fun postReview(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                   @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                   mId: Long,

                   @PathVariable
                   @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                   orderOptionNo: BigInteger,

                   @RequestBody
                   @ApiParam(name = "reviewRequest", value = "필요 파라미터", required = true)
                   reviewRequest: ReviewRequestV4
    ): Response<DefaultResponse> =
            Response(
                    data = productServiceV4.postReview(
                            mId,
                            UserAgentType.APP.toString(),
                            orderOptionNo,
                            reviewRequest,
                            validatorUtil.validateAndTrimContent(reviewRequest.content)
                    )
            )
}