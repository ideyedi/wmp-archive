package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.wemakeprice.escrow.common.Constants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class BundlesAssert {

    @Autowired
    private OrderMapper orderMapper;


    public void is_E티켓_무료(long purchaseNo, long mid, BiConsumer<Long, Long> shippingAssert, BiConsumer<Long, Long> orderProdAssert) {
        Consumer<Bundle> bundleAssert = bundle -> {
            assertThat(bundle.getPurchaseNo()).isEqualTo(purchaseNo);
            assertThat(bundle.getBundlePrice()).isEqualTo(0);
            assertThat(bundle.getOriginalShipPrice()).isEqualTo(0);
            assertThat(bundle.getDiscountPrice()).isEqualTo(0);
            assertThat(bundle.getShipPrice()).isEqualTo(0);
            assertThat(bundle.getAddShipPrice()).isEqualTo(0);
            assertThat(bundle.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_TI);
            assertThat(bundle.getPrepaymentYn()).isEqualTo("Y");
            assertThat(bundle.getShipType()).isEqualTo(COUPON_SHIP_TYPE_FREE);
            assertThat(bundle.getShipFee()).isEqualTo(0);
            assertThat(bundle.getAddShipFee()).isEqualTo(0);
            assertThat(bundle.getFreeCondition()).isEqualTo(0);
            assertThat(bundle.getReleaseDay()).isEqualTo(0);
            assertThat(bundle.getDiffYn()).isEqualTo("N");
            assertThat(bundle.getDiffCount()).isEqualTo(0);
        };

        this.assertBundle(purchaseNo, mid, bundleAssert, shippingAssert, orderProdAssert);
    }


    public void is_택배배송_무료(long purchaseNo, long mid, BiConsumer<Long, Long> shippingAssert, BiConsumer<Long, Long> orderProdAssert) {
        Consumer<Bundle> bundleAssert = bundle -> {
            assertThat(bundle.getPurchaseNo()).isEqualTo(purchaseNo);
            assertThat(bundle.getBundlePrice()).isEqualTo(0);
            assertThat(bundle.getOriginalShipPrice()).isEqualTo(0);
            assertThat(bundle.getDiscountPrice()).isEqualTo(0);
            assertThat(bundle.getShipPrice()).isEqualTo(0);
            assertThat(bundle.getAddShipPrice()).isEqualTo(0);
            assertThat(bundle.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_KP);
            assertThat(bundle.getPrepaymentYn()).isEqualTo("Y");
            assertThat(bundle.getShipType()).isEqualTo(COUPON_SHIP_TYPE_FREE);
            assertThat(bundle.getShipFee()).isEqualTo(0);
            assertThat(bundle.getAddShipFee()).isEqualTo(0);
            assertThat(bundle.getFreeCondition()).isEqualTo(0);
            assertThat(bundle.getReleaseDay()).isEqualTo(0);
            assertThat(bundle.getDiffYn()).isEqualTo("N");
            assertThat(bundle.getDiffCount()).isEqualTo(0);
        };

        this.assertBundle(purchaseNo, mid, bundleAssert, shippingAssert, orderProdAssert);
    }

    public void is_택배배송_유료_배송비선결제(long purchaseNo, long mid, BiConsumer<Long, Long> shippingAssert, BiConsumer<Long, Long> orderProdAssert) {
        Consumer<Bundle> bundleAssert = bundle -> {
            assertThat(bundle.getPurchaseNo()).isEqualTo(purchaseNo);
            assertThat(bundle.getBundlePrice()).isEqualTo(0);
            assertThat(bundle.getOriginalShipPrice()).isGreaterThan(0);
            assertThat(bundle.getDiscountPrice()).isEqualTo(0);
            assertThat(bundle.getShipPrice()).isGreaterThan(0);
            assertThat(bundle.getAddShipPrice()).isEqualTo(0);
            assertThat(bundle.getShipMethod()).isEqualTo(PROD_SHIP_METHOD_KP);
            assertThat(bundle.getPrepaymentYn()).isEqualTo("Y");
            assertThat(bundle.getShipType()).isEqualTo(COUPON_SHIP_TYPE_FIXED);
            assertThat(bundle.getShipFee()).isGreaterThan(0);
            assertThat(bundle.getAddShipFee()).isEqualTo(0);
            assertThat(bundle.getFreeCondition()).isEqualTo(0);
            assertThat(bundle.getReleaseDay()).isEqualTo(0);
            assertThat(bundle.getDiffYn()).isEqualTo("Y");
            assertThat(bundle.getDiffCount()).isEqualTo(1);
            assertThat(bundle.getClaimShipFee()).isGreaterThan(0);
        };

        this.assertBundle(purchaseNo, mid, bundleAssert, shippingAssert, orderProdAssert);
    }

    private void assertBundle(long purchaseNo, long mid, Consumer<Bundle> bundleAssert, BiConsumer<Long, Long> shippingAssert, BiConsumer<Long, Long> orderProdAssert) {
        List<Bundle> bundles = orderMapper.selectBundle(purchaseNo);

        assertThat(bundles).isNotEmpty();

        bundles.forEach(bundle -> {
            bundleAssert.accept(bundle);
            shippingAssert.accept(bundle.getBundleNo(), mid);
            orderProdAssert.accept(bundle.getBundleNo(), bundle.getPurchaseNo());
        });
    }
}
