package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;

import java.util.List;

/**
 * Created by dhyoo on 2018. 5. 15..
 */
@EscrowMasterConnection
public interface OrderPartnerStockMappingMapper {

    List<PartnerStockMapping> selectOrderRealTimeMappingUrl(List<String> partnerIdList);

}
