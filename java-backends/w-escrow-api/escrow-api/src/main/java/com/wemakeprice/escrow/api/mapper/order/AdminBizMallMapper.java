package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOfferProd;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOfferSearch;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2019. 1. 30
 */
@EscrowMasterConnection
public interface AdminBizMallMapper {

    /**
     * 대량견적신청
     */
    List<MassEstimateOffer> selectMassEstimateOffer(MassEstimateOfferSearch massEstimateOfferSearch);
    List<MassEstimateOfferProd> selectMassEstimateOfferProd(@Param("schOfferNo") long offerNo);

}
