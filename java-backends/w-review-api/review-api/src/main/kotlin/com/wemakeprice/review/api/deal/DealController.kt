package com.wemakeprice.review.api.deal

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.product.dto.AllReviewInfo
import com.wemakeprice.review.api.product.dto.MainReviewInfo
import com.wemakeprice.review.api.review.dto.ProductReviewList
import com.wemakeprice.review.api.review.dto.ReviewResponse
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/deal")
@Api(tags = ["리뷰2.0 - 딜 도메인 API"], description = "딜에 속하는 리뷰 데이터들을 관리")
class DealController(
        private val dealService: DealService
) {
    private val isIncludeParentProd = true

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "딜의 베스트3 리뷰 조회")
    @GetMapping("/{dealNo}/review/info/best")
    fun getBestReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                       @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                       mId: Long,

                       @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                       @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                       userAgentType: String,

                       @PathVariable
                       @ApiParam(name = "dealNo", value = "딜번호", required = true)
                       dealNo: BigInteger
    ): Response<MainReviewInfo> =
            Response(
                    data = dealService.getBestReviews(mId,
                                                      dealNo,
                                                      userAgentType,
                                                      isIncludeParentProd)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "딜 리뷰 전체 보기")
    @GetMapping("/{dealNo}/review/info")
    fun getAllReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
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
                                required = false)
                      limit: Long
    ): Response<AllReviewInfo<ReviewResponse>> =
            Response(
                    data = dealService.getAllReviews(mId,
                                                     dealNo,
                                                     limit,
                                                     userAgentType,
                                                     isIncludeParentProd)
            )

    @Deprecated("사용이 중단될 예정입니다")
    @java.lang.Deprecated // FIXME swagger 가 kotlin 의 @Deprecated를 지원하지 않음
    @ApiOperation(value = "특정 딜의 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{dealNo}/review")
    fun getProductReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                          @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                          userAgentType: String,

                          @PathVariable
                          @ApiParam(name = "dealNo", value = "딜 번호", required = true)
                          dealNo: BigInteger,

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

                          @RequestParam(required = false, defaultValue = "1")
                          @ApiParam(name = "page",
                                    value = "페이지",
                                    required = false, defaultValue = "1")
                          page: Long,

                          @RequestParam(required = false, defaultValue = "10")
                          @ApiParam(name = "limit",
                                    value = "리턴 개수",
                                    required = false)
                          limit: Long
    ): Response<ProductReviewList<ReviewResponse>> =
            Response(
                    data = dealService.getDealReviews(mId,
                                                      dealNo,
                                                      sortType,
                                                      viewScoreType,
                                                      page,
                                                      limit,
                                                      userAgentType,
                                                      isIncludeParentProd)
            )

    @ApiOperation(value = "특정 딜의 포토 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{dealNo}/review/photo")
    fun getPhotoReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "dealNo", value = "딜 번호", required = true)
                        dealNo: BigInteger,

                        @RequestParam(required = false, defaultValue = "1")
                        @ApiParam(name = "page",
                                  value = "페이지",
                                  required = false, defaultValue = "1")
                        page: Long,

                        @RequestParam(required = false, defaultValue = "20")
                        @ApiParam(name = "limit",
                                  value = "리턴 개수",
                                  required = false)
                        limit: Long
    ) = Response(
            data = dealService.getPhotoReviews(mId, dealNo, page, limit, userAgentType, isIncludeParentProd)
    )
}