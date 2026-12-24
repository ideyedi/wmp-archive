package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.dto.model.BizSearchParam;
import com.wemakeprice.review.dto.model.Review;
import com.wemakeprice.review.dto.model.ReviewBlindRequestDto;

import java.util.List;

@SlaveConnection
public interface BizSlaveMapper {
    List<Review> getBizReviewList(BizSearchParam param);

    ReviewBlindRequestDto getLastBlindRequest(Long reviewSeq);
}
