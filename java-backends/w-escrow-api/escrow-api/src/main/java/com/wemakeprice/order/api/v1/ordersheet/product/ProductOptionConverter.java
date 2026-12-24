package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductOption;

import java.util.List;
import java.util.stream.Collectors;

public class ProductOptionConverter {

    private ProductOptionConverter() {}

    public static List<ProductOption> from(List<CartOption> cartOptions) {
        return cartOptions.stream()
                .map(o -> ProductOption.builder()
                        .optNo(o.getOptNo())
                        .txtOptionChange(o.isTxtOptionChangeFlag())
                        .notSale(o.isNotSale())
                        .soldOut(o.isSoldOut())
                        .selectedOptionValues(o.getSelectedOptionValues())
                        .topt1Title(o.getTopt1Title())
                        .topt1Val(o.getTopt1Val())
                        .topt2Title(o.getTopt2Title())
                        .topt2Val(o.getTopt2Val())
                        .cartSeq(o.getCartSeq())
                        .qty(o.getQty())
                        .depth(o.getDepth())
                        .optPrice(o.getOptPrice())
                        .optSalePrice(o.getOptSalePrice())
                        .sellerOptCd(o.getSellerOptCd())
                        .build())
                .collect(Collectors.toList());
    }
}
