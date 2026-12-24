package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class PurchaseAssert {

    @Autowired
    private OrderMapper orderMapper;

    public void isNotFreePaymentFreeDelivery(long purchaseNo, long mid) {
        Purchase savedPurchase = orderMapper.selectPurchaseNo(purchaseNo);

        assertThat(savedPurchase.getTotPaymentPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getPgPaymentPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getTotPaymentPrice()).isEqualTo(savedPurchase.getPgPaymentPrice());
        assertThat(savedPurchase.getTotShipPrice()).isEqualTo(0);
        assertThat(savedPurchase.getTotProdPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getTotProdDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getTotShipDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getCartDiscountPrice()).isEqualTo(0);
        assertThat(savedPurchase.getPointPaymentPrice()).isEqualTo(0);
        assertThat(savedPurchase.getMid()).isEqualTo(mid);
        assertThat(savedPurchase.getBuyerNm()).isNotBlank();
        assertThat(savedPurchase.getSenderNm()).isNotBlank();
        assertThat(savedPurchase.getBuyerPhone()).isNotBlank();
        assertThat(savedPurchase.getNonmemberOrderYn()).isEqualTo("1");

        long totPrice = savedPurchase.getTotProdPrice() + savedPurchase.getTotShipPrice();
        assertThat(savedPurchase.getTotPaymentPrice()).isEqualTo(totPrice);
    }

    public void isNotFreePayment(long purchaseNo, long mid) {
        Purchase savedPurchase = orderMapper.selectPurchaseNo(purchaseNo);

        assertThat(savedPurchase.getTotPaymentPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getPgPaymentPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getTotPaymentPrice()).isEqualTo(savedPurchase.getPgPaymentPrice());
        assertThat(savedPurchase.getTotShipPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getTotProdPrice()).isGreaterThan(0);
        assertThat(savedPurchase.getTotProdDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getTotShipDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getCartDiscountPrice()).isEqualTo(0);
        assertThat(savedPurchase.getPointPaymentPrice()).isEqualTo(0);
        assertThat(savedPurchase.getMid()).isEqualTo(mid);
        assertThat(savedPurchase.getBuyerNm()).isNotBlank();
        assertThat(savedPurchase.getSenderNm()).isNotBlank();
        assertThat(savedPurchase.getBuyerPhone()).isNotBlank();
        assertThat(savedPurchase.getNonmemberOrderYn()).isEqualTo("1");

        long totPrice = savedPurchase.getTotProdPrice() + savedPurchase.getTotShipPrice();
        assertThat(savedPurchase.getTotPaymentPrice()).isEqualTo(totPrice);
    }

    public void isFreePayment(long purchaseNo, long mid) {
        Purchase savedPurchase = orderMapper.selectPurchaseNo(purchaseNo);

        assertThat(savedPurchase.getTotProdPrice()).isEqualTo(0);
        assertThat(savedPurchase.getTotShipPrice()).isEqualTo(0);
        assertThat(savedPurchase.getTotProdDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getTotShipDiscount()).isEqualTo(0);
        assertThat(savedPurchase.getCartDiscountPrice()).isEqualTo(0);
        assertThat(savedPurchase.getTotPaymentPrice()).isEqualTo(0);
        assertThat(savedPurchase.getPgPaymentPrice()).isEqualTo(0);
        assertThat(savedPurchase.getPointPaymentPrice()).isEqualTo(0);
        assertThat(savedPurchase.getMid()).isEqualTo(mid);
        assertThat(savedPurchase.getNonmemberOrderYn()).isEqualTo("1");
        assertThat(savedPurchase.getBuyerNm()).isNotBlank();
        assertThat(savedPurchase.getSenderNm()).isNotBlank();
        assertThat(savedPurchase.getBuyerPhone()).isNotBlank();
    }
}
