package com.wemakeprice.review.api.catalog.v4

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.catalog.v4.dto.CatalogSearchFilter
import com.wemakeprice.review.common.constants.API_VERSION_4_1
import com.wemakeprice.review.core.Response
import com.wemakeprice.review.enums.AttachType
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/catalog")
@Api(tags = ["리뷰4.1 - 통합 카탈로그 도메인 API"], description = "통합 카탈로그에 속하는 리뷰 데이터들을 관리")
class CatalogV4Controller(
        private val catalogV4Service: CatalogV4Service
) {
    private val isIncludeParentProd = true

    @ApiOperation(value = "$API_VERSION_4_1 카탈로그 리뷰 전체 보기")
    @GetMapping("/$API_VERSION_4_1/{catalogId}/review/info")
    fun getAllReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                      @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                      mId: Long,

                      @PathVariable
                      @ApiParam(name = "catalogId", value = "카탈로그 번호", required = true)
                      catalogId: Long,

                      @RequestParam(required = false, defaultValue = "10")
                      @ApiParam(name = "limit",
                                value = "리턴 개수",
                                allowableValues = "range[5, 40]",
                                required = false)
                      limit: Long,

                      @RequestParam(required = false, defaultValue = "true")
                      @ApiParam(name = "isIncludeEp",
                                value = "EpReview포함여부",
                                required = false)
                      isIncludeEp: Boolean
    ) = Response(
            data = catalogV4Service.getAllReviewsCatalog(mId, catalogId, limit, isIncludeEp, isIncludeParentProd)
                    .apply {
                        this.reviewList.reviews.forEach {
                            it.reviewImages = it.reviewImages?.filter { img -> AttachType.IMG.name == img.attachType }

                        }
                    }
    )

    @ApiOperation(value = "$API_VERSION_4_1 특정 카탈로그의 리뷰 읽어오기 (리스팅)")
    @PostMapping("/$API_VERSION_4_1/{catalogId}/review/search")
    fun getCatalogReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                          @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                          mId: Long,

                          @PathVariable
                          @ApiParam(name = "catalogId", value = "카탈로그 번호", required = true)
                          catalogId: Long,

                          @RequestBody(required = true)
                          @ApiParam(name = "catalogSearchFilter", value = "구매후기 목록 검색 필터", required = true)
                          catalogSearchFilter: CatalogSearchFilter
    ) = Response(
            data = catalogV4Service.getCatalogReviews(mId, catalogId, catalogSearchFilter, isIncludeParentProd)
                    .apply {
                        this.reviews.forEach {
                            it.reviewImages = it.reviewImages?.filter { img -> AttachType.IMG.name == img.attachType }
                        }
                    }
    )
}