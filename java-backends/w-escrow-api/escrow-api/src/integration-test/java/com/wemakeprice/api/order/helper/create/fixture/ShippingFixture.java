package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.ship.Shipping;

public class ShippingFixture {
    private ShippingFixture() {
    }

    public static Shipping basic() {
        Shipping result = new Shipping();
        result.setPartnerId("0");
        return result;
    }
}
