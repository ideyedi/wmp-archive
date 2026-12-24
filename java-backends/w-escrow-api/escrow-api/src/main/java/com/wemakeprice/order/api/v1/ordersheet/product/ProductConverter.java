package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.MartPromotionKind;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.Product;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ProductConverter {

    private ProductConverter() {}

    public static List<Product> from(List<Cart> carts) {
        return carts.stream()
                .map(c -> Product.builder()
                        .dealNo(c.getDealNo())
                        .prodNo(c.getProdNo())
                        .prodSalePrice(c.getProdSalePrice())
                        .salePriceQty(c.getSalePriceQty())
                        .prodType(c.getProdType())
                        .bundleKind(c.getShip().getBundleKind())
                        .prodNm(c.getProdNm())
                        .imgUrl(c.getImgUrl())
                        .adultLimit("Y".equals(c.getAdultLimitYn()))
                        .partnerNm(c.getPartnerNm())
                        .partnerId(c.getPartnerId())
                        .activePromotionKinds(toAdaptor(c.getActivePromotionKinds()))
                        .options(ProductOptionConverter.from(c.getCartOption()))
                        .optionProd("Y".equals(c.getOptYn()))
                        .txtOption("Y".equals(c.getTxtOptYn()))
                        .lcateCd(c.getLcateCd())
                        .mcateCd(c.getMcateCd())
                        .scateCd(c.getScateCd())
                        .dcateCd(c.getDcateCd())
                        .businessNm(c.getPartner().getBusinessNm())
                        .displayBrandName(c.getDisplayBrandName())
                        .sellerProdCd(c.getSellerProdCd())
                        .parcelCompanyCd(c.getShip().getParcelCompanyCd())
                        .hopeDeliveryType(c.getHopeDeliveryType())
                        .build())
                .collect(Collectors.toList());
    }

    private static List<MartPromotionKind> toAdaptor(List<com.wemakeprice.escrow.common.dto.prod.MartPromotionKind> kinds) {
        if (kinds == null) {
            return Collections.emptyList();
        }
        return kinds.stream().map(k -> MartPromotionKind.findByName(k.name())).collect(Collectors.toList());
    }
}
