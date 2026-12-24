package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.ReviewInfoDto;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;
import com.wemakeprice.review.dto.model.view.SnsShareMetaInfoView;

/**
 * 구매후기 SNS 공유, 팝업을 위한 서비스 제공.
 */
public interface ReviewService {
    ReviewInfoDto getReviewInfoDto(ReviewSnsInfoParam reviewSnsInfoParam);

    ReviewInfoDto getReviewInfoDtoV4(ReviewSnsInfoParam reviewSnsInfoParam);

    ReviewInfoDto getReviewInfoDtoForMyPage(ReviewSnsInfoParam reviewSnsInfoParam);

    SnsShareMetaInfoView getReviewForSnsMetaData(ReviewSnsInfoParam reviewSnsInfoParam);

    /**
     * 구매후기 최종 수정일자를 timestamp 형태로 반환한다.
     *
     * @param reviewInfoDto
     * @return
     */
    long getLatestModifiedDateTime(ReviewInfoDto reviewInfoDto);
}
