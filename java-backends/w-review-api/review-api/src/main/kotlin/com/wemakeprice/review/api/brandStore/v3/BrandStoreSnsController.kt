package com.wemakeprice.review.api.brandStore.v3

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.brandStore.v3.dto.BrandStoreReviewResponse
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/brandStore")
@Api(tags = ["리뷰3.0 - 브랜드스토어 API"], description = "브랜드스토어에 노출되는 리뷰 데이터")
class BrandStoreSnsController(
        private val brandStoreService: BrandStoreSnsService
) {
    @ApiOperation(value = "브랜드스토어의 베스트 리뷰 리스트 (최대 9개)")
    @GetMapping("/$API_VERSION_3_0/{brandStoreSeq}/review/best")
    fun getBestReviews(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                       @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                       mId: Long,

                       @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                       @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                       userAgentType: String,

                       @PathVariable
                       @ApiParam(name = "brandStoreSeq", value = "브랜드스토어 번호", required = true)
                       brandStoreSeq: BigInteger,

                       @RequestParam(required = true, defaultValue = "1")
                       @ApiParam(name = "page",
                                 value = "페이지로 보여줄 경우 페이지 번호",
                                 required = true, defaultValue = "1")
                       page: Long,

                       @RequestParam(required = false, defaultValue = "9")
                       @ApiParam(name = "limit", value = "리턴 개수", required = false)
                       limit: Long
    ): Response<BrandStoreReviewResponse> =
            Response(
                    data = brandStoreService.getBestReviews(mId, userAgentType, brandStoreSeq, page, limit)
            )
}