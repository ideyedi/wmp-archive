package com.wemakeprice.api.order.helper;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import org.assertj.core.util.Lists;

import java.util.List;

public class ProductBuilder {
    private List<ProdCartSave> products = Lists.newArrayList(aProduct(100078375, 9900, anOption(3732270, 1)));

    public static ProductBuilder builder() {
        return new ProductBuilder();
    }

    public List<ProdCartSave> build() {
        return products;
    }

    public ProductBuilder withProducts(ProdCartSave ... product) {
        this.products = Lists.newArrayList(product);
        return this;
    }

    private ProdCartSave aProduct(int productNo, long salePrice, CartOptionSave... cartOptionSave) {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(productNo);
        product.setSalePrice(salePrice);
        product.setCartOptionSave(Lists.newArrayList(cartOptionSave));
        return product;
    }

    private CartOptionSave anOption(int optionNo, int qty) {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(optionNo);
        cartOptionSave.setQty(qty);
        return cartOptionSave;
    }
}
