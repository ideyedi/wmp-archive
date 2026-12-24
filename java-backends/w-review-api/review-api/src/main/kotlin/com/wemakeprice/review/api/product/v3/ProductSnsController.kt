package com.wemakeprice.review.api.product.v3

import com.wemakeprice.green.header.WmpHeaders
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.v3.dto.MainReviewInfoSns
import com.wemakeprice.review.api.product.v3.dto.ReviewSearchFilterSns
import com.wemakeprice.review.api.review.dto.ReviewRequest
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
@RequestMapping("/product")
@Api(tags = ["리뷰3.0 - 상품 도메인 API"], description = "상품에 속하는 리뷰 데이터들을 관리")
class ProductSnsController(
        private val productSnsService: ProductSnsService,
        private val validatorUtil: ValidatorUtil
) {
    private val isApp = false
    private val isIncludeParentProd = true

    @ApiOperation(value = "$API_VERSION_3_0 상품의 베스트5 리뷰 조회")
    @GetMapping("/$API_VERSION_3_0/{productNo}/review/info/best")
    fun getBestReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                          @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                          userAgentType: String,

                          @PathVariable
                          @ApiParam(name = "productNo", value = "상품번호", required = true)
                          productNo: BigInteger
    ): Response<MainReviewInfoSns> =
            Response(
                    data = productSnsService.getBestReviewsSns(mId, productNo, userAgentType, isIncludeParentProd)
            )

    @ApiOperation(value = "$API_VERSION_3_0 상품 리뷰 전체 보기")
    @GetMapping("/$API_VERSION_3_0/{productNo}/review/info")
    fun getAllReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                         @ApiParam(name = WmpHeaderKey.MID,
                                   value = "유저 mId",
                                   required = false,
                                   defaultValue = "0")
                         mId: Long,

                         @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                         @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                         userAgentType: String,

                         @PathVariable
                         @ApiParam(name = "productNo", value = "상품번호", required = true)
                         productNo: BigInteger,

                         @RequestParam(required = false, defaultValue = "false")
                         @ApiParam(name = "isIncludeCatalog", value = "카탈로그 여부", required = false)
                         isIncludeCatalog: Boolean,

                         @RequestParam(required = false, defaultValue = "10")
                         @ApiParam(name = "limit", value = "리턴 개수", allowableValues = "range[5, 40]", required = false)
                         limit: Long
    ) = Response(
            data = productSnsService.getAllReviewsSns(mId, productNo, isIncludeCatalog, limit, userAgentType, isIncludeParentProd)
    )

    @ApiOperation(value = "$API_VERSION_3_0 특정 상품의 리뷰 읽어오기 (리스팅)")
    @PostMapping("/$API_VERSION_3_0/{productNo}/review/search")
    fun getProductReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                             @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                             mId: Long,

                             @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                             @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                             userAgentType: String,

                             @PathVariable
                             @ApiParam(name = "productNo", value = "상품번호", required = true)
                             productNo: BigInteger,

                             @RequestBody(required = true)
                             @ApiParam(name = "reviewSearchFilter", value = "구매후기 목록 검색 필터", required = true)
                             reviewSearchFilter: ReviewSearchFilterSns
    ) = Response(
            data = productSnsService.getProductReviewsSns(
                    mId,
                    productNo,
                    reviewSearchFilter.sortType,
                    reviewSearchFilter.photoReviewOnly,
                    reviewSearchFilter.page,
                    reviewSearchFilter.limit,
                    userAgentType,
                    reviewSearchFilter.bestReviewSeqs,
                    isIncludeParentProd
            )
    )

    @ApiOperation(value = "$API_VERSION_3_0 특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_3_0/{orderOptionNo}/writable")
    fun getWritableProductsSns(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                               @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                               mId: Long,

                               @PathVariable
                               @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                               orderOptionNo: BigInteger
    ) = Response(
            data = productSnsService.getWritableProductOptionSns(isApp, mId, orderOptionNo)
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
                      @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
                      reviewRequest: ReviewRequest
    ): Response<DefaultResponse> = Response(
            data = productSnsService.postReviewSns(mId,
                                                   WmpHeaders.getRequestHeader(WmpHeaderKey.USER_AGENT_TYPE),
                                                   orderOptionNo,
                                                   reviewRequest,
                                                   validatorUtil.validateAndTrimContent(reviewRequest.content))
    )
}
