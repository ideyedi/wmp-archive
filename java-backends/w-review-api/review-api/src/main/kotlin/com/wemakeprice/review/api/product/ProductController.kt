package com.wemakeprice.review.api.product

import com.wemakeprice.green.header.WmpHeaders
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.dto.AllReviewInfo
import com.wemakeprice.review.api.product.dto.MainReviewInfo
import com.wemakeprice.review.api.product.dto.ReviewSearchFilter
import com.wemakeprice.review.api.review.dto.ProductReviewList
import com.wemakeprice.review.api.review.dto.ReviewRequest
import com.wemakeprice.review.api.review.dto.ReviewResponse
import com.wemakeprice.review.api.review.dto.ReviewSurveyRequest
import com.wemakeprice.review.common.constants.API_VERSION_2_1
import com.wemakeprice.review.common.dto.DefaultResponse
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/product")
@Api(tags = ["리뷰2.0 - 상품 도메인 API"], description = "상품에 속하는 리뷰 데이터들을 관리")
class ProductController(
        private val productService: ProductService
) {
    private val isApp = false
    private val isIncludeParentProd = true

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "상품의 베스트3 리뷰 조회")
    @GetMapping("/{productNo}/review/info/best")
    fun getBestReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                       @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                       mId: Long,

                       @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                       @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                       userAgentType: String,

                       @PathVariable
                       @ApiParam(name = "productNo", value = "상품번호", required = true)
                       productNo: BigInteger
    ): Response<MainReviewInfo> =
            Response(
                    data = productService.getBestReviews(mId, productNo, userAgentType, isIncludeParentProd)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "상품 리뷰 전체 보기")
    @GetMapping("/{productNo}/review/info")
    fun getAllReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                      @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                      mId: Long,

                      @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                      @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                      userAgentType: String,

                      @PathVariable
                      @ApiParam(name = "productNo", value = "상품번호", required = true)
                      productNo: BigInteger,

                      @RequestParam(required = false, defaultValue = "10")
                      @ApiParam(name = "limit", value = "리턴 개수", required = false)
                      limit: Long
    ): Response<AllReviewInfo<ReviewResponse>> =
            Response(
                    data = productService.getAllReviews(mId, productNo, limit, userAgentType, isIncludeParentProd)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 상품 리뷰 전체 보기")
    @GetMapping("/$API_VERSION_2_1/{productNo}/review/info")
    fun getAllReviewsNew(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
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

                         @RequestParam(required = false, defaultValue = "10")
                         @ApiParam(name = "limit", value = "리턴 개수", required = false)
                         limit: Long
    ) = Response(
            data = productService.getAllReviewsNew(mId, productNo, limit, userAgentType, isIncludeParentProd)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "특정 상품의 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{productNo}/review")
    fun getProductReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                          @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                          userAgentType: String,

                          @PathVariable
                          @ApiParam(name = "productNo", value = "상품번호", required = true)
                          productNo: BigInteger,

                          @RequestParam(required = false, defaultValue = "BEST")
                          @ApiParam(name = "sortType",
                                    value = "정렬 타입 (최신순: RECENTLY | 베스트순: BEST)",
                                    required = false)
                          sortType: Review20SortType,

                          @RequestParam(required = false, defaultValue = "TOTAL")
                          @ApiParam(name = "viewScoreType",
                                    value = "평점별 보기 (TOTAL | SCORE1 | SCORE2 | SCORE3 | SCORE4 | SCORE5)",
                                    required = false)
                          viewScoreType: Review20ViewScoreType,

                          @RequestParam(required = true, defaultValue = "1")
                          @ApiParam(name = "page",
                                    value = "페이지로 보여줄 경우 페이지 번호",
                                    required = true, defaultValue = "1")
                          page: Long,

                          @RequestParam(required = false, defaultValue = "10")
                          @ApiParam(name = "limit", value = "리턴 개수", required = false)
                          limit: Long
    ): Response<ProductReviewList<ReviewResponse>> =
            Response(
                    data = productService.getProductReviews(mId,
                                                            productNo,
                                                            sortType,
                                                            viewScoreType,
                                                            page,
                                                            limit,
                                                            userAgentType,
                                                            isIncludeParentProd)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 특정 상품의 리뷰 읽어오기 (리스팅)")
    @PostMapping("/$API_VERSION_2_1/{productNo}/review/search")
    fun getProductReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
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
                          reviewSearchFilter: ReviewSearchFilter
    ) = Response(
            data = productService.getProductReviews(
                    mId,
                    productNo,
                    reviewSearchFilter.sortType,
                    reviewSearchFilter.viewScoreType,
                    reviewSearchFilter.surveySearchFilterParams,
                    reviewSearchFilter.page,
                    reviewSearchFilter.limit,
                    userAgentType,
                    isIncludeParentProd
            )
    )

    @ApiOperation(value = "특정 상품의 포토 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{productNo}/review/photo")
    fun getPhotoReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "productNo", value = "상품번호", required = true)
                        productNo: BigInteger,

                        @RequestParam(required = false, defaultValue = "1")
                        @ApiParam(name = "page", value = "페이지", required = false, defaultValue = "1")
                        page: Long,

                        @RequestParam(required = false, defaultValue = "20")
                        @ApiParam(name = "limit", value = "리턴 개수", required = false, defaultValue = "20")
                        limit: Long
    ) = Response(
            data = productService.getPhotoReviewsByOffset(mId, productNo, page, limit, userAgentType, isIncludeParentProd)
    )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/{orderOptionNo}/writable")
    fun getWritableProducts(@RequestHeader(name = WmpHeaderKey.MID, required = true)
                            @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = true)
                            mId: Long,

                            @PathVariable
                            @ApiParam(name = "orderOptionNo", value = "주문건 PK", required = true)
                            orderOptionNo: BigInteger
    ) =
            Response(
                    data = productService.getWritableProductOption(isApp, mId, orderOptionNo)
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
                   @ApiParam(name = "reviewRequest", value = "등록 파라미터", required = true)
                   reviewRequest: ReviewRequest
    ): Response<DefaultResponse> =
            Response(
                    data = productService.postReview(
                            mId,
                            userAgentType,
                            orderOptionNo,
                            reviewRequest
                    )
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "$API_VERSION_2_1 특정 상품의 구매후기 작성창에 필요한 데이터")
    @GetMapping("/$API_VERSION_2_1/{orderOptionNo}/writable")
    fun getWritableProductsSurvey(@RequestHeader(name = WmpHeaderKey.MID, required = true)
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
                         @ApiParam(name = "reviewSurveyRequest", value = "등록 파라미터", required = true)
                         reviewSurveyRequest: ReviewSurveyRequest
    ): Response<DefaultResponse> = Response(
            data = productService.postReviewSurvey(mId,
                                                   WmpHeaders.getRequestHeader(WmpHeaderKey.USER_AGENT_TYPE),
                                                   orderOptionNo,
                                                   reviewSurveyRequest)
    )
}
