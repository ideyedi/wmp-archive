package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;

import java.util.List;

@EscrowSlaveConnection
public interface OrderPartnerStockMappingSlaveMapper {

    List<PartnerStockMapping> selectSlaveOrderRealTimeMappingUrl(List<String> partnerIdList);

}
