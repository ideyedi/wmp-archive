package com.wemakeprice.review.api.catalog

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.review.dto.ProductReviewList
import com.wemakeprice.review.api.review.dto.ReviewResponse
import com.wemakeprice.review.common.enums.Review20SortType
import com.wemakeprice.review.common.enums.Review20ViewScoreType
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/catalog")
@Api(tags = ["리뷰2.0 - 카탈로그 도메인 API"], description = "카탈로그에 속하는 리뷰 데이터들을 관리")
class CatalogController(
        private val catalogService: CatalogService
) {
    private val isIncludeParentProd = true

    @ApiOperation(value = "카탈로그 리뷰 전체 보기")
    @GetMapping("/{catalogId}/review/info")
    fun getAllReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                      @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                      mId: Long,

                      @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                      @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                      userAgentType: String,

                      @PathVariable
                      @ApiParam(name = "catalogId", value = "카탈로그 번호", required = true)
                      catalogId: Long,

                      @RequestParam(required = false, defaultValue = "10")
                      @ApiParam(name = "limit",
                                value = "리턴 개수",
                                required = false)
                      limit: Long
    ) = Response(
            data = catalogService.getAllReviews(mId,
                                                catalogId,
                                                limit,
                                                userAgentType,
                                                isIncludeParentProd)
    )

    @ApiOperation(value = "특정 카탈로그의 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{catalogId}/review")
    fun getProductReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                          @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                          userAgentType: String,

                          @PathVariable
                          @ApiParam(name = "catalogId", value = "카탈로그 번호", required = true)
                          catalogId: Long,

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
                    data = catalogService.getCatalogReviews(mId,
                                                            catalogId,
                                                            sortType,
                                                            viewScoreType,
                                                            page,
                                                            limit,
                                                            userAgentType,
                                                            isIncludeParentProd)
            )

    @ApiOperation(value = "특정 카탈로그의 포토 리뷰 읽어오기 (리스팅)")
    @GetMapping("/{catalogId}/review/photo")
    fun getPhotoReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "catalogId", value = "카탈로그 번호", required = true)
                        catalogId: Long,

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
            data = catalogService.getPhotoReviews(mId, catalogId, page, limit, userAgentType, isIncludeParentProd)
    )
}