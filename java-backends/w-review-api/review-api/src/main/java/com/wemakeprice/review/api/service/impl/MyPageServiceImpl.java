package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.review.api.service.MyPageService;
import com.wemakeprice.review.dto.model.ReviewInfoDto;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 마이페이지와 관련된 서비스를 제공하는 클래스
 */
@Slf4j
@Service
public class MyPageServiceImpl extends DefaultMyPageServiceImpl implements MyPageService {

    /**
     * 구매후기 상세정보 및 대시보드를 구성하는 정보 반환.
     *
     * @param reviewSnsInfoParam
     * @return {@link ReviewInfoDto}
     */
    @Override
    public ReviewInfoDto getReviewInfo(ReviewSnsInfoParam reviewSnsInfoParam) {
        return super.getMyPageReviewInfo(reviewSnsInfoParam);
    }
}
