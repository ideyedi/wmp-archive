package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;

@EscrowMasterConnection
public interface ShippingMapper {
    void createShipAddress(ShippingAddress shippingAddress);
    void createShipping(Shipping shipping);

    //테이블 업데이트
    void updateShipping(Shipping shipping);

    Shipping selectShippingByBundleNo(long bundleNo);

    Shipping selectShippingByShipNo(long bundleNo);
}
