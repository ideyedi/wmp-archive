package com.wemakeprice.review.api.category.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.category.v3.dto.CategoryResponse
import com.wemakeprice.review.api.review.v3.dto.ReviewResponseSns
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/categories")
@Api(tags = ["리뷰3.0 - 카테고리 도메인 API"])
class CategoryController(
        private val categoryService: CategoryService
) {
    private val isApp = false

    @ApiOperation(value = "카테고리 그룹 전체 조회")
    @GetMapping("/$API_VERSION_3_0")
    fun getCategories(): Response<List<CategoryResponse>> = Response(
            data = categoryService.getCategories()
    )

    @ApiOperation(value = "카테고리 리뷰 전체 조회")
    @GetMapping("/$API_VERSION_3_0/reviews")
    fun getAllCategoryReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                              @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                              mId: Long,

                              @RequestParam(required = false, defaultValue = "-1")
                              @ApiParam(name = "lastReviewSeq", value = "마지막 리뷰 키", required = false, defaultValue = "-1")
                              lastReviewSeq: Long,

                              @RequestParam(required = false, defaultValue = "10")
                              @ApiParam(name = "limit", value = "리턴 개수", required = false, defaultValue = "10")
                              limit: Long
    ): Response<List<ReviewResponseSns>> = Response(
            data = categoryService.getCategoryReviewByLastSeq(isApp, mId, -1, lastReviewSeq, limit)
    )

    @ApiOperation(value = "특정 카테고리의 리뷰 조회")
    @GetMapping("/$API_VERSION_3_0/{gCateCode}/reviews")
    fun getCategoryReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                           @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                           mId: Long,

                           @PathVariable
                           @ApiParam(name = "gCateCode", value = "카테고리 그룹 번호 (대대카테고리)", required = true)
                           gCateCode: Long,

                           @RequestParam(required = false, defaultValue = "-1")
                           @ApiParam(name = "lastReviewSeq", value = "마지막 리뷰 키", required = false, defaultValue = "-1")
                           lastReviewSeq: Long,

                           @RequestParam(required = false, defaultValue = "10")
                           @ApiParam(name = "limit", value = "리턴 개수", required = false, defaultValue = "10")
                           limit: Long
    ): Response<List<ReviewResponseSns>> = Response(
            data = categoryService.getCategoryReviewByLastSeq(isApp, mId, gCateCode, lastReviewSeq, limit)
    )
}