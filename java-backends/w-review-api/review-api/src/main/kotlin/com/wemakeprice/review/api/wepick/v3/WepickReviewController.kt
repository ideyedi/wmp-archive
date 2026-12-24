package com.wemakeprice.review.api.wepick.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/app/wepick")
@Api(tags = ["리뷰3.0 - 위메프픽 도메인 API"], description = "위메프픽 한 줄 리뷰 데이터들을 관리")
class WepickReviewController(
        private val wepickReviewService: WepickReviewService
) {
    private val isApp = true
    private val isIncludeParentProd = true

    @ApiOperation(value = "$API_VERSION_3_0 상품 한 줄 리뷰 데이터")
    @GetMapping("/$API_VERSION_3_0/product/review/info")
    fun getProductReviewSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                            mId: Long,

                            @RequestParam(required = true)
                            @ApiParam(name = "productNo", value = "상품번호", required = true)
                            productNo: BigInteger,

                            @RequestParam(required = true)
                            @ApiParam(name = "reviewSeq", value = "리뷰 키", required = true)
                            reviewSeq: BigInteger
    ) = Response(
            data = wepickReviewService.getProductReviewSns(mId, productNo, reviewSeq, isApp, isIncludeParentProd)
    )

    @ApiOperation(value = "$API_VERSION_3_0 딜 한 줄 리뷰 데이터")
    @GetMapping("/$API_VERSION_3_0/deal/review/info")
    fun getDealReviewSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                         @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                         mId: Long,

                         @RequestParam
                         @ApiParam(name = "dealNo", value = "딜번호", required = true)
                         dealNo: BigInteger,

                         @RequestParam(required = true)
                         @ApiParam(name = "reviewSeq", value = "리뷰 키", required = true)
                         reviewSeq: BigInteger
    ) = Response(
            data = wepickReviewService.getDealReviewSns(mId, dealNo, reviewSeq, isApp, isIncludeParentProd)
    )
}