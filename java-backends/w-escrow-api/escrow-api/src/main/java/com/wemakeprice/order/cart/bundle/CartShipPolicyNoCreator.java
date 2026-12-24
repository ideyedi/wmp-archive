package com.wemakeprice.order.cart.bundle;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.order.product.DesiredDelivery;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.product.ShipAreaType;
import com.wemakeprice.order.product.ShipType;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CartShipPolicyNoCreator {

    public static CartShipPolicyNo create(List<Cart> carts) {
        Cart represent = carts.get(0);
        Ship ship = represent.getShip();
        long shipSalePrice = carts.stream()
                .map(Cart::getTotalAmount)
                .reduce(0L, Long::sum);

        String shipProdNo = carts.stream()
            .map(c -> String.valueOf(c.getProdNo()))
            .collect(Collectors.joining("_"));

        CartShipPolicyNo cartShipPolicyNo = new CartShipPolicyNo();
        cartShipPolicyNo.setShipPolicyNo(ship.getShipPolicyNo());
        cartShipPolicyNo.setShipSalePrice(shipSalePrice);
        cartShipPolicyNo.setFreeCondition(ship.getFreeCondition());
        cartShipPolicyNo.setCartList(carts);
        cartShipPolicyNo.setShipProdNo(shipProdNo);
        cartShipPolicyNo.setShipType(ShipType.from(ship.getShipType()));
        cartShipPolicyNo.setShipMethod(ship.getShipMethod());
        cartShipPolicyNo.setDiffShipping("Y".equals(ship.getDiffYn()));
        cartShipPolicyNo.setDiffCount(ship.getDiffCount());
        cartShipPolicyNo.setPrepaymentYn(ship.getPrepaymentYn());
        cartShipPolicyNo.setDesiredDelivery(DesiredDelivery.from(ship.getDesiredDelivery()));

        boolean isContainTicket = carts.stream()
            .anyMatch(p -> ProductType.E_TICKET.getCode().equals(p.getProdType()) || ProductType.LOCAL.getCode().equals(p.getProdType()));
        setAddShipPriceInfo(cartShipPolicyNo, represent, shipSalePrice, isContainTicket);
        return cartShipPolicyNo;
    }

    public static CartShipPolicyNo create(Cart cart) {
        return create(Lists.newArrayList(cart));
    }

    /**
     * 추가배송비 설정
     * 1. 선결제여부 Y
     * 2. 배송가능지역 전국이면서 제주배송비,도서산간비 > 0
     * 4. 상품금액 + 배송비 > 0
     * 5. 비배송상품이 포함되지 않은경우,
     */
    private static void setAddShipPriceInfo(CartShipPolicyNo cartShipPolicyNo, Cart cart, long shipSalePrice, boolean isContainTicket) {
        Ship ship = cart.getShip();
        long salePriceQty = cart.getSalePriceQty();
        if (isContainTicket
                || !"Y".equals(ship.getPrepaymentYn())
                || ShipAreaType.NO_MOUNTAIN_ISLAND.isEquals(ship.getShipArea())
                || !ship.hasExtraFee()
                || (shipSalePrice + ship.getShipFee() <= 0)
        ) {
            cartShipPolicyNo.setAddShipPriceYn("N");
            return;
        }

        cartShipPolicyNo.setAddShipPriceYn("Y");  // 추가배송비 포함여부 설정
        cartShipPolicyNo.setJejuShipPrice(ship.calculateJejuShipFee(salePriceQty));
        cartShipPolicyNo.setIslandMountainShipPrice(ship.calculateIslandMountainShipFee(salePriceQty));
    }
}
