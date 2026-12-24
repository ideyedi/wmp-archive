package com.wemakeprice.review.api.pc.controller;

import com.wemakeprice.review.api.error.ErrorStatus;
import com.wemakeprice.review.api.service.ReviewService;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;
import com.wemakeprice.review.dto.model.view.SnsShareMetaInfoView;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
public class SnsController {

	@Autowired
	ReviewService reviewService;

	@Deprecated
	@ApiOperation(value = "SNS 기능 API", notes = "SNS 관련 기능을 제공하는 API")
	@RequestMapping(path = "/sns/share/opengraph", method = RequestMethod.GET)
	public SnsShareMetaInfoView getSnsShareOpenGraph(@RequestParam @ApiParam(name = "reviewSeq", value = "구매후기 번호", required = true) Long reviewSeq) {

		SnsShareMetaInfoView snsShareMetaInfoView = null;
		if (reviewSeq != null) {
			ReviewSnsInfoParam param = new ReviewSnsInfoParam(reviewSeq);
			snsShareMetaInfoView = reviewService.getReviewForSnsMetaData(param);
		} else {
			snsShareMetaInfoView = new SnsShareMetaInfoView();
		}

		return snsShareMetaInfoView;
	}
}
