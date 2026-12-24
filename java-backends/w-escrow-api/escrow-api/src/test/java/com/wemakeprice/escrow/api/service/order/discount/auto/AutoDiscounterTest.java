package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.api.service.order.discount.auto.apply.BySalesPrice;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.AutoDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedProduct;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AutoDiscounterTest {

    @Test
    public void getAutoDiscounts() {
        AutoDiscounter autoDiscounter = new AutoDiscounter(new BySalesPrice());
        List<DiscountedProduct> autoDiscounts = autoDiscounter.maximumDiscountProducts(OrderCouponTestCase.directAndCoupon2Prods());

        assertThat(autoDiscounts.isEmpty()).isFalse();
        assertThat(autoDiscounts.size()).isEqualTo(2);

        AutoDiscountResponse autoDiscountResponse = new AutoDiscountResponse();
        autoDiscountResponse.setAutoDiscounts(autoDiscounts);

        assertThat(autoDiscountResponse.getTotalDiscountAmt()).isEqualTo(1000);
    }
}