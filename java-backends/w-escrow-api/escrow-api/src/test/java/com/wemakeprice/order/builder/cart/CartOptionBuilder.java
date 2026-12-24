package com.wemakeprice.order.builder.cart;

import com.wemakeprice.escrow.common.dto.cart.CartOption;

public class CartOptionBuilder {
    private long optNo;
    private int depth;
    private String topt1Title;
    private String topt2Title;
    private String topt1Val;
    private String topt2Val;
    private int qty = 1;
    private long optSalePrice = 0;
    private int stockCount;

    public static CartOptionBuilder aCartOption() {
        return new CartOptionBuilder();
    }

    public CartOptionBuilder optNo(long optNo) {
        this.optNo = optNo;
        return this;
    }

    public CartOptionBuilder quantity(int quantity) {
        this.qty = quantity;
        return this;
    }

    public CartOptionBuilder topt1Title(String topt1Title) {
        this.topt1Title = topt1Title;
        return this;
    }

    public CartOptionBuilder topt1Val(String topt1Val) {
        this.topt1Val = topt1Val;
        return this;
    }

    public CartOptionBuilder topt2Title(String topt2Title) {
        this.topt2Title = topt2Title;
        return this;
    }

    public CartOptionBuilder topt2Val(String topt2Val) {
        this.topt2Val = topt2Val;
        return this;
    }

    public CartOptionBuilder optSalePrice(long optSalePrice) {
        this.optSalePrice = optSalePrice;
        return this;
    }

    public CartOptionBuilder stockCount(int stockCount) {
        this.stockCount = stockCount;
        return this;
    }

    public CartOption build() {
        CartOption result = new CartOption();
        result.setOptNo(optNo);
        result.setDepth(depth);
        result.setQty(qty);
        result.setTopt1Title(topt1Title);
        result.setTopt1Val(topt1Val);
        result.setTopt2Title(topt2Title);
        result.setTopt2Val(topt2Val);
        result.setOptSalePrice(optSalePrice);
        result.setStockCount(stockCount);
        return result;
    }
}
