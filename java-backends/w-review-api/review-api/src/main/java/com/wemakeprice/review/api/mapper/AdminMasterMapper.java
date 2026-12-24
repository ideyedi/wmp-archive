package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.MasterConnection;
import com.wemakeprice.review.dto.model.Review;
import com.wemakeprice.review.dto.model.ReviewBlindRequestDto;

/**
 * Created by we on 2016. 8. 14..
 */
@MasterConnection
public interface AdminMasterMapper {

    Integer updateReviewBlind(Review review);

    void updateReviewBlindRequest(ReviewBlindRequestDto modifyBlindParam);
}
