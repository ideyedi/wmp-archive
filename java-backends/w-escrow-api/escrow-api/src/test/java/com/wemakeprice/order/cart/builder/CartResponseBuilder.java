package com.wemakeprice.order.cart.builder;

import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.payment.WPayPaymentMethod;
import org.assertj.core.util.Lists;

import java.util.ArrayList;
import java.util.List;


public class CartResponseBuilder {

    private long cartNo;
    private long mid = 1234L;
    private String sessionId;
    private long cartPathNo = 12345L;
    List<CartShipPolicyNo> cartShipPolicyNoList = new ArrayList<>();
    private PurchaseProdType purchaseProdType = new PurchaseProdType();
    private List<WPayPaymentMethod> wPayPaymentMethods;

    public static CartResponseBuilder aCartResponse() {
        return new CartResponseBuilder();
    }

    public CartResponseBuilder withCartNo(long cartNo) {
        this.cartNo = cartNo;
        return this;
    }

    public CartResponseBuilder withCartShipPolicyNo(CartShipPolicyNo... cartShipPolicyNos) {
        this.cartShipPolicyNoList = Lists.newArrayList(cartShipPolicyNos);
        return this;
    }

    public CartResponse build() {
        CartResponse cartResponse = new CartResponse();
        cartResponse.setCartNo(cartNo);
        cartResponse.setMid(mid);
        cartResponse.setPurchaseProdType(purchaseProdType);


        return cartResponse;
    }
}
