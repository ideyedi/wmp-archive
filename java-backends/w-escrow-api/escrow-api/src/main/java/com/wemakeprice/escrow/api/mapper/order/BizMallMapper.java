package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;

import java.util.Map;

/**
 * Created on 2019-01-30
 */
@EscrowMasterConnection
public interface BizMallMapper {
    /**
     * 대량견적신청
     */
    int createMassEstimateOffer(MassEstimateOffer massEstimateOffer);
    int createMassEstimateOfferProd(Map prod);

}
