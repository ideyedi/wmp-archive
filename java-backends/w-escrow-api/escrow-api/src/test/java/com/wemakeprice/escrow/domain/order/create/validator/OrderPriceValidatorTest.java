package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Java6Assertions.assertThatThrownBy;

public class OrderPriceValidatorTest {
    private OrderPriceValidator validator = new OrderPriceValidator();

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testValidate() {
        OrderRequest request = createNormalOrderRequest();

        validator.validate(request);
    }

    @Test
    public void testValidate_invalid_prod_price() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setTotProdDiscount(10000L);
        request.getTotalOrderPrice().setTotProdPrice(10010L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5061.getMessage());
    }

    @Test
    public void testValidate_invalid_discount() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setTotProdDiscount(200L);
        request.getTotalOrderPrice().setTotProdCouponPrice(100L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5062.getMessage());
    }

    @Test
    public void testValidate_invalid_ship_price() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setTotShipPrice(1000L);
        request.getTotalOrderPrice().setTotShipPrice(0L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.NOT_SHIP_PRICE.getMessage());
    }

    @Test
    public void testValidate_invalid_ship_discount() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setTotShipDiscount(0L);
        request.getTotalOrderPrice().setTotShipCouponPrice(100L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5063.getMessage());
    }

    @Test
    public void testValidate_invalid_cart_discount() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setCartDiscountPrice(10L);
        request.getTotalOrderPrice().setTotCartDiscountPrice(100L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5064.getMessage());
    }

    @Test
    public void testValidate_invalid_pg_price() {
        OrderRequest request = createNormalOrderRequest();
        request.getPurchase().setPgPaymentPrice(20000L);

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5103.getMessage());
    }

    private OrderRequest createNormalOrderRequest() {
        long totalProductPrice = 10000L;
        long totalProductDiscount = 1000L;
        long totalShipPrice = 2000L;
        long totalShipDiscount = 1000L;
        long cartDiscount = 200L;
        long pointPaymentPrice = 1000L;
        Purchase purchase = new Purchase();
        purchase.setPgPaymentPrice(8800L);
        purchase.setTotProdPrice(totalProductPrice);
        purchase.setTotProdDiscount(totalProductDiscount);

        purchase.setTotShipPrice(totalShipPrice);
        purchase.setTotShipDiscount(totalShipDiscount);

        purchase.setCartDiscountPrice(cartDiscount);

        purchase.setPointPaymentPrice(pointPaymentPrice);

        OrderRequest request = OrderRequestBuilder.anOrderRequest().withPurchase(purchase).build();
        request.getTotalOrderPrice().setTotProdPrice(totalProductPrice);
        request.getTotalOrderPrice().setTotProdCouponPrice(totalProductDiscount);

        request.getTotalOrderPrice().setTotShipPrice(totalShipPrice);
        request.getTotalOrderPrice().setTotShipCouponPrice(totalShipDiscount);

        request.getTotalOrderPrice().setTotCartDiscountPrice(cartDiscount);
        request.getTotalOrderPrice().setTotPointPrice(pointPaymentPrice);
        return request;
    }
}