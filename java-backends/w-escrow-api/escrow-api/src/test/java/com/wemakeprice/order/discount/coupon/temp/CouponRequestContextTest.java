package com.wemakeprice.order.discount.coupon.temp;

import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.api.v1.ordersheet.discount.DiscountParamConverter;
import com.wemakeprice.order.cart.builder.CartBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static org.assertj.core.api.Assertions.assertThat;

public class CouponRequestContextTest {
    private long mid = 123L;
    private long affiliateCd = 55L;
    private UserAgentType userAgentType = UserAgentType.APP;

    @Test
    public void testCalculatePrice() {
        long productNo1 = 200;
        long productNo2 = 300;

        CouponRequestContext context = aContext(
                aCartShipPolicyNo(
                        aCart().productNo(100).prodSalePrice(100).salePrice(100).salePriceQty(1),
                        aCart().productNo(productNo1).prodSalePrice(200).salePrice(200).salePriceQty(2).directProdList(discount(100))),
                aCartShipPolicyNo(
                        aCart().productNo(productNo2).prodSalePrice(1000).salePrice(1000).salePriceQty(2).directProdList(discount(200), discount(300)),
                        aCart().productNo(400).prodSalePrice(1000).salePrice(1000).salePriceQty(2)
                )
        );

        long price = context.getTotalSalePrice(Lists.newArrayList(productNo1, productNo2));

        assertThat(price).isEqualTo(2400);
    }

    private CouponRequestContext aContext(CartShipPolicyNo... cartShipPolicyNos) {
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = new PaymentPolicyApplyMethod();
        List<DiscountParam> discountParams = DiscountParamConverter.from(Lists.newArrayList(cartShipPolicyNos));
        return CouponRequestContext.create(discountParams, mid, affiliateCd, userAgentType, paymentPolicyApplyMethod.getCardPaymentMethodList(), null);
    }

    private CartShipPolicyNo aCartShipPolicyNo(CartBuilder... carts) {
        CartShipPolicyNo cartShipPolicyNo = new CartShipPolicyNo();
        cartShipPolicyNo.setCartList(
                Arrays.stream(carts)
                        .map(CartBuilder::build)
                        .collect(Collectors.toList())
        );
        return cartShipPolicyNo;
    }

    private DiscountOrderGetDto discount(long discountAmount) {
        DiscountOrderGetDto discount = new DiscountOrderGetDto();
        discount.setSalePriceDiscount(discountAmount);
        return discount;
    }

}