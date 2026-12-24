package com.wemakeprice.review.api.share.v3

import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.math.BigInteger

@RestController
@RequestMapping("/share")
@Api(tags = ["리뷰3.0 - 위메프 쉐어 사용 API"])
class ShareController(
        private val shareService: ShareService
) {
    @ApiOperation(value = "$API_VERSION_3_0 프로필 공유")
    @GetMapping("/$API_VERSION_3_0/profile/{mId}", produces = ["application/json"])
    fun getShareProfileInfo(
            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId(Base64 Encoded)", required = true)
            mId: String
    ) = Response(
            data = shareService.getShareProfileInfo(mId)
    )

    @ApiOperation(value = "$API_VERSION_3_0 리뷰 공유")
    @GetMapping("/$API_VERSION_3_0/review/{mId}/{reviewSeq}", produces = ["application/json"])
    fun getShareReviewInfo(
            @PathVariable(name = "mId", required = true)
            @ApiParam(name = "mId", value = "유저 mId(Base64 Encoded)", required = true)
            mId: String,

            @PathVariable
            @ApiParam(name = "reviewSeq", value = "리뷰 번호", required = true)
            reviewSeq: BigInteger
    ) = Response(
            data = shareService.getShareReviewInfo(mId, reviewSeq)
    )
}