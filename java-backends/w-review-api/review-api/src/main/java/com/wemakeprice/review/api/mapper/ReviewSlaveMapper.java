package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.dto.model.ReviewInfoDto;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParamV4;

@SlaveConnection
public interface ReviewSlaveMapper {

    ReviewInfoDto selectReviewInfo(ReviewSnsInfoParamV4 reviewSnsInfoParamV4);

    ReviewInfoDto selectOneReview(Long reviewSeq);
}
