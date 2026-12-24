package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ShipType;

import java.util.List;
import java.util.stream.Collectors;

public class ProductBundleConverter {

    private ProductBundleConverter() {}

    public static List<ProductBundle> from(List<CartShipPolicyNo> bundles) {
        return bundles.stream()
                .map(b -> ProductBundle.builder()
                        .shipPolicyNo(b.getShipPolicyNo())
                        .shipType(ShipType.valueOf(b.getShipType().name()))
                        .shipSalePrice(b.getShipSalePrice())
                        .freeConditionAmt(b.getFreeCondition())
                        .freeShipping(b.isProdFreeCondition())
                        .prepayment("Y".equals(b.getPrepaymentYn()))
                        .addShipPrice("Y".equals(b.getAddShipPriceYn()))
                        .jejuShipPrice(b.getJejuShipPrice())
                        .islandMountainShipPrice(b.getIslandMountainShipPrice())
                        .products(ProductConverter.from(b.getCartList()))
                        .shipMethod(b.getShipMethod())
                        .shipFee(b.shipFee())
                        .totalShipFee(b.calculateShipFee())
                        .diffShipping(b.isDiffShipping())
                        .diffCount(b.getDiffCount())
                        .diffCount(b.getDiffCount())
                        .build())
                .collect(Collectors.toList());
    }

}
