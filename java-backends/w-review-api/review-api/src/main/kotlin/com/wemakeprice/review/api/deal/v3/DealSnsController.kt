package com.wemakeprice.review.api.deal.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.dto.ProdReviewSummaryInfo
import com.wemakeprice.review.api.product.v3.dto.AllReviewSnsInfo
import com.wemakeprice.review.api.product.v3.dto.MainReviewInfoSns
import com.wemakeprice.review.api.review.v3.dto.ProductReviewSnsList
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.common.enums.ReviewSnsSortType
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/deal")
@Api(tags = ["리뷰3.0 - 딜 도메인 API"], description = "딜에 속하는 리뷰 데이터들을 관리")
class DealSnsController(
        private val dealSnsService: DealSnsService
) {
    private val isIncludeParentProd = true

    @ApiOperation(value = "$API_VERSION_3_0 딜의 베스트5 리뷰 조회")
    @GetMapping("/$API_VERSION_3_0/{dealNo}/review/info/best")
    fun getBestReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                          @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                          userAgentType: String,

                          @PathVariable
                          @ApiParam(name = "dealNo", value = "딜번호", required = true)
                          dealNo: BigInteger
    ): Response<MainReviewInfoSns> =
            Response(
                    data = dealSnsService.getBestReviewsSns(mId,
                                                            dealNo,
                                                            userAgentType,
                                                            isIncludeParentProd)
            )

    @ApiOperation(value = "$API_VERSION_3_0 딜 리뷰 전체 보기")
    @GetMapping("/$API_VERSION_3_0/{dealNo}/review/info")
    fun getAllReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                         @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                         mId: Long,

                         @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                         @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                         userAgentType: String,

                         @PathVariable
                         @ApiParam(name = "dealNo", value = "딜번호", required = true)
                         dealNo: BigInteger,

                         @RequestParam(required = false, defaultValue = "10")
                         @ApiParam(name = "limit",
                                   value = "리턴 개수",
                                   allowableValues = "range[10, 40]",
                                   required = false)
                         limit: Long
    ): Response<AllReviewSnsInfo<ReviewResponseSns>> =
            Response(
                    data = dealSnsService.getAllReviewsSns(mId,
                                                           dealNo,
                                                           limit,
                                                           userAgentType,
                                                           isIncludeParentProd)
            )

    @ApiOperation(value = "$API_VERSION_3_0 특정 딜의 리뷰 읽어오기 (리스팅)")
    @GetMapping("/$API_VERSION_3_0/{dealNo}/review")
    fun getProductReviewsSns(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                             @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                             mId: Long,

                             @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                             @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                             userAgentType: String,

                             @PathVariable
                             @ApiParam(name = "dealNo", value = "딜 번호", required = true)
                             dealNo: BigInteger,

                             @RequestParam(required = false)
                             @ApiParam(name = "bestReviewSeqs",
                                       value = "제외 reviewSeq 리스트",
                                       required = false)
                             bestReviewSeqs: List<BigInteger>?,

                             @RequestParam(required = false, defaultValue = "BEST_PLUS_RECENTLY")
                             @ApiParam(name = "sortType",
                                       value = "정렬 타입 (베스트+최신순: BEST_PLUS_RECENTLY | 최신순: RECENTLY | 평점높은순: HIGHER_SATISFACTION | 평점낮은순: LOWER_SATISFACTION)",
                                       required = false)
                             sortType: ReviewSnsSortType,

                             @RequestParam(required = false, defaultValue = "1")
                             @ApiParam(name = "page",
                                       value = "페이지",
                                       required = false, defaultValue = "1")
                             page: Long,

                             @RequestParam(required = false, defaultValue = "10")
                             @ApiParam(name = "limit",
                                       value = "리턴 개수",
                                       allowableValues = "range[5, 40]",
                                       required = false)
                             limit: Long,

                             @RequestParam(required = false, defaultValue = "false")
                             @ApiParam(name = "photoReviewOnly",
                                       value = "포토 리뷰만",
                                       required = false)
                             photoReviewOnly: Boolean
    ): Response<ProductReviewSnsList<ReviewResponseSns>> =
            Response(
                    data = dealSnsService.getDealReviewsSns(mId,
                                                            dealNo,
                                                            sortType,
                                                            page,
                                                            limit,
                                                            userAgentType,
                                                            photoReviewOnly,
                                                            bestReviewSeqs,
                                                            isIncludeParentProd
                    )
            )

    @ApiOperation(value = "$API_VERSION_3_0 딜 상품 리뷰의 요약 정보")
    @GetMapping("/$API_VERSION_3_0/{dealNo}/product/summary/info")
    fun getProdReviewSummaryInfo(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                                 @ApiParam(name = WmpHeaderKey.MID,
                                           value = "유저 mId",
                                           required = false,
                                           defaultValue = "0")
                                 mId: Long,

                                 @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE,
                                                required = false,
                                                defaultValue = "")
                                 @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE,
                                           value = "PC, APP, MWEB",
                                           defaultValue = "")
                                 userAgentType: String,

                                 @PathVariable
                                 @ApiParam(name = "dealNo", value = "딜번호", required = true)
                                 dealNo: BigInteger
    ): Response<List<ProdReviewSummaryInfo>> =
            Response(
                    data = dealSnsService.getProdReviewSummaryInfo(dealNo)
            )
}