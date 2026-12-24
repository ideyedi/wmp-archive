package com.wemakeprice.order.builder.cart;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;

public class CartOptionSaveBuilder {
    private long optNo;
    private int depth;
    private String topt1Title;
    private String topt2Title;
    private String topt1Val;
    private String topt2Val;
    private int qty = 1;

    public static CartOptionSaveBuilder aCartOption() {
        return new CartOptionSaveBuilder();
    }

    public CartOptionSaveBuilder optNo(long optNo) {
        this.optNo = optNo;
        return this;
    }

    public CartOptionSaveBuilder quantity(int quantity) {
        this.qty = quantity;
        return this;
    }

    public CartOptionSaveBuilder topt1Title(String topt1Title) {
        this.topt1Title = topt1Title;
        return this;
    }

    public CartOptionSaveBuilder topt1Val(String topt1Val) {
        this.topt1Val = topt1Val;
        return this;
    }

    public CartOptionSaveBuilder topt2Title(String topt2Title) {
        this.topt2Title = topt2Title;
        return this;
    }

    public CartOptionSaveBuilder topt2Val(String topt2Val) {
        this.topt2Val = topt2Val;
        return this;
    }

    public CartOptionSave build() {
        CartOptionSave result = new CartOptionSave();
        result.setOptNo(optNo);
        result.setDepth(depth);
        result.setQty(qty);
        result.setTopt1Title(topt1Title);
        result.setTopt1Val(topt1Val);
        result.setTopt2Title(topt2Title);
        result.setTopt2Val(topt2Val);
        return result;
    }
}
