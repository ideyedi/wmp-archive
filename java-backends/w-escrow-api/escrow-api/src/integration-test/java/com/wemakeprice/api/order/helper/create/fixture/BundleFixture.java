package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.api.order.helper.create.builder.BundleBuilder;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.BundleKind;

import java.util.List;
import java.util.stream.Collectors;

public class BundleFixture {
    /**
     * 상품별 배송
     * 택배배송 - 조건부 무료
     * 차등여부 N
     *
     * @param orderSheet
     * @return
     */
    public static List<Bundle> basic(CartResponse orderSheet) {
        return orderSheet.getCartShipPolicyNoList().stream()
                .map(cartShipPolicyNo -> BundleBuilder.aBundle()
                        .withCartShipPolicyNo(orderSheet.getCartNo(), cartShipPolicyNo)
                        .withBundleKind(BundleKind.PRD)
                        .withShipMethod("KP")
                        .withShipType("COND")
                        .withDiffYn("N")
                        .withPrepaymentYn("Y")
                        .build())
                .collect(Collectors.toList());
    }

    public static List<Bundle> from(CartResponse orderSheet) {
        return orderSheet.getCartShipPolicyNoList().stream()
                .map(cartShipPolicyNo -> BundleBuilder.aBundle()
                        .withCartShipPolicyNo(orderSheet.getCartNo(), cartShipPolicyNo)
                        .build())
                .collect(Collectors.toList());
    }
}
