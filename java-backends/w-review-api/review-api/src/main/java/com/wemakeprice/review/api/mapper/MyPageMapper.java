package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.MasterConnection;
import com.wemakeprice.review.dto.model.Review;
import com.wemakeprice.review.dto.model.ReviewStatusHistory;

import java.util.HashMap;

/**
 * Created by KwakJaeeun on 2016. 8. 3..
 */
@MasterConnection
public interface MyPageMapper {
    Integer setReviewHistory(ReviewStatusHistory reviewStatusHistory);

    // 구매후기 1건 가져오기.
    Review getReviewInfo(Review review);
}

