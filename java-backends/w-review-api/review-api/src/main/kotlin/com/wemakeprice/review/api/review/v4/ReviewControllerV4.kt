package com.wemakeprice.review.api.review.v4

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.common.constants.API_VERSION_4_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import java.math.BigInteger

@RestController
@Api(tags = ["리뷰4.0 - 리뷰 도메인 API"], description = "리뷰 데이터를 관리")
class ReviewControllerV4(
        private val reviewServiceV4: ReviewServiceV4
) {
    private val isApp = false

    @ApiOperation(value = "$API_VERSION_4_0 단일 리뷰 정보")
    @GetMapping("/$API_VERSION_4_0/{reviewSeq}/detail")
    fun getReviewDetail(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                        @ApiParam(name = WmpHeaderKey.MID, value = "유저 mId", required = false, defaultValue = "0")
                        mId: Long,

                        @RequestHeader(name = WmpHeaderKey.USER_AGENT_TYPE, required = false, defaultValue = "")
                        @ApiParam(name = WmpHeaderKey.USER_AGENT_TYPE, value = "PC, APP, MWEB", defaultValue = "")
                        userAgentType: String,

                        @PathVariable
                        @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
                        reviewSeq: BigInteger
    ) = Response(
            data = reviewServiceV4.getReviewDetail(mId, reviewSeq, isApp)
    )
}