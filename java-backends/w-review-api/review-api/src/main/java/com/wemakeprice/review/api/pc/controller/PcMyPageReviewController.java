package com.wemakeprice.review.api.pc.controller;

import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.review.api.error.ErrorStatus;
import com.wemakeprice.review.api.service.MyPageService;
import com.wemakeprice.review.dto.model.ReviewInfo;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@RestController
@EnableSwagger2
@EnableAutoConfiguration
@Api(tags = "(Deprecated)", description = "삭제예정이며 더이상 지원하지 않습니다.")
@ApiResponses(value = {
        @ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus.class),
        @ApiResponse(code = 404, message = "Not Found"),
        @ApiResponse(code = 500, message = "Failure")
}
)
public class PcMyPageReviewController {

    @Autowired
    private MyPageService myPageService;

    @Deprecated
    @ApiResponses(value = {@ApiResponse(code = 200, message = "Success", response = ReviewInfo.class)})
    @RequestMapping(method = RequestMethod.GET, path = "/mypage/detail/{reviewSeq}", produces = "application/json")
    @ApiOperation(value = "구매후기 상세정보 및 대시보드 정보.",
            notes = "마이페이지 구매후기의 상세 보기 페이지에 필요한 정보 반환."
    )
    public ReviewInfo reviewSnsInfo(
            @RequestHeader(name = WmpHeaderKey.MID, defaultValue = "0", required = false) long mId,
            @PathVariable @ApiParam(name = "reviewSeq", value = "구매후기 SEQ", required = true) Long reviewSeq
    ) {
        ReviewInfo reviewInfo = new ReviewInfo();

        ReviewSnsInfoParam reviewSnsInfoParam = new ReviewSnsInfoParam(reviewSeq);
        reviewSnsInfoParam.setMId(mId);

        reviewInfo.setData(myPageService.getReviewInfo(reviewSnsInfoParam));
        return reviewInfo;
    }
}
