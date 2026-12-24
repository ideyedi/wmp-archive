package com.wemakeprice.escrow.api.service.admin;

import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOfferSearch;

import java.util.List;

/**
 * Created on 2019. 1. 30.
 */
public interface AdminBizMallService {

    List<MassEstimateOffer> getMassEstimateOfferList(MassEstimateOfferSearch massEstimateOfferSearch) throws Exception;

    MassEstimateOffer getMassEstimateOffer(long offerNo) throws Exception;
}