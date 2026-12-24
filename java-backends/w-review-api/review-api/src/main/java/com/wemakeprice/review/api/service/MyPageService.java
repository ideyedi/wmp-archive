package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.ReviewInfoDto;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;

public interface MyPageService {
    ReviewInfoDto getReviewInfo(ReviewSnsInfoParam reviewSnsInfoParam);
}
