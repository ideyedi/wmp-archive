package com.wemakeprice.order.builder.cart;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ProdCartSaveBuilder {
    private long productNo = 21;
    private long salePrice = 1000;

    private List<CartOptionSave> options = Lists.newArrayList(CartOptionSaveBuilder.aCartOption().build());

    public static ProdCartSaveBuilder anItem() {
        return new ProdCartSaveBuilder();
    }

    public ProdCartSaveBuilder withProductNo(long productNo) {
        this.productNo = productNo;
        return this;
    }

    public ProdCartSaveBuilder withOption(CartOptionSaveBuilder... options) {
        this.options = Arrays.stream(options).map(CartOptionSaveBuilder::build).collect(Collectors.toList());
        return this;
    }

    public ProdCartSaveBuilder withOption(CartOptionSave... options) {
        this.options = Lists.newArrayList(options);
        return this;
    }

    public ProdCartSave build() {
        ProdCartSave item = new ProdCartSave();
        item.setSalePrice(salePrice);
        item.setProdNo(productNo);
        item.setCartOptionSave(options);
        return item;
    }
}
