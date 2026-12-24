package com.wemakeprice.review.api.mypage

import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.api.mypage.dto.ReviewStatusOrdersInfo
import com.wemakeprice.review.core.Response
import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import io.swagger.annotations.ApiParam
import org.springframework.web.bind.annotation.*
import java.math.BigInteger

@RestController
@RequestMapping("/mypage")
@Api(tags = ["마이페이지 도메인 API"], description = "마이페이지 리뷰 데이터를 관리")
class MypageController(
        private val mypageService: MypageService
) {
    @ApiOperation(value = "주문배송조회 orderOptNo 기반 리뷰 상태 조회")
    @GetMapping("/orders/reviewStatus")
    fun getReviewStatusMypage(@RequestHeader(name = WmpHeaderKey.MID, required = false, defaultValue = "0")
                              @ApiParam(name = WmpHeaderKey.MID,
                                        value = "유저 mId",
                                        required = false,
                                        defaultValue = "0")
                              mId: Long,

                              @RequestParam
                              @ApiParam(name = "orderOptNos",
                                        value = "orderOptNo 리스트",
                                        required = true)
                              orderOptNos: List<BigInteger>
    ): Response<List<ReviewStatusOrdersInfo>> =
            Response(
                    data = mypageService.getReviewStatusMypage(mId, orderOptNos)
            )
}
