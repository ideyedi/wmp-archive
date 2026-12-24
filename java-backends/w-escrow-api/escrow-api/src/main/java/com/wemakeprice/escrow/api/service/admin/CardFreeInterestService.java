package com.wemakeprice.escrow.api.service.admin;

import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.green.web.client.header.UserAgentType;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
public interface CardFreeInterestService {

    List<CardFreeInterest> selectCardFreeInterest(String regDate, UserAgentType userAgentType) throws Exception;
    CardFreeInterest selectAppointCardFreeInterest(String methodCd) throws Exception;

}
