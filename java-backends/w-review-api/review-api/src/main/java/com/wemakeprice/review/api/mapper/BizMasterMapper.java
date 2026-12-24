package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.MasterConnection;
import com.wemakeprice.review.dto.model.ReviewBlindRequestDto;

@MasterConnection
public interface BizMasterMapper {
    int insertBlindRequest(ReviewBlindRequestDto reviewBlindRequest);
}
