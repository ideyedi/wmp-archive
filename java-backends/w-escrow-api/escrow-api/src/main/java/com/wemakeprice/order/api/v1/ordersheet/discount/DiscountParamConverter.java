package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;

import java.util.List;
import java.util.stream.Collectors;

public class DiscountParamConverter {

    private DiscountParamConverter() {
    }

    /**
     * 장바구니쿠폰/카드사즉시할인 조회에 필요한 Parameter 값세팅
     *
     * @param cartShipPolicyNoList
     * @return
     */
    public static List<DiscountParam> from(List<CartShipPolicyNo> cartShipPolicyNoList) {
        return cartShipPolicyNoList.stream()
                .flatMap(cartShipPolicyNo -> cartShipPolicyNo.getCartList().stream())
                .map(c -> DiscountParam.create(c.getProdNo(), c.getLcateCd(), c.getMcateCd(), c.getScateCd(), c.getDcateCd(), c.getSalePrice(), c.getSalePriceQty(), DiscountOptConverter.fromDiscountOptOrder(c.getCartOption())))
                .collect(Collectors.toList());
    }
}
