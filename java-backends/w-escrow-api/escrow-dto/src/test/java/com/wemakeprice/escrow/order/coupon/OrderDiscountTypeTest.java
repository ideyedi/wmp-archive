package com.wemakeprice.escrow.order.coupon;


import org.junit.Test;

import static com.wemakeprice.escrow.common.Constants.SHIP_COUPON;
import static org.assertj.core.api.Assertions.assertThat;

public class OrderDiscountTypeTest {

    @Test
    public void testFindByCode() {
        OrderDiscountType type = OrderDiscountType.findByCode(SHIP_COUPON);
        assertThat(type.isCoupon()).isTrue();
    }
}