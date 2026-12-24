package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;

public class OrderOptBuilder {
    private long optNo = 90L;
    private String sopt1Title;
    private String sopt1Val;
    private String sopt2Title;
    private String sopt2Val;
    private int depth = 1;
    private String topt1Title;
    private String topt1Val;
    private String topt2Title;
    private String topt2Val;
    private int optQty = 1;

    private long stockBuyNo;
    private long optPrice;

    public static OrderOptBuilder anOrderOpt() {
        return new OrderOptBuilder();
    }

    public OrderOptBuilder withOptNo(long optNo) {
        this.optNo = optNo;
        return this;
    }

    public OrderOptBuilder withOptQty(int optQty) {
        this.optQty = optQty;
        return this;
    }

    public OrderOptBuilder withTopt1(String title, String value) {
        this.topt1Title = title;
        this.topt1Val = value;
        return this;
    }

    public OrderOptBuilder withTopt(String title1, String title2) {
        this.topt1Title = title1;
        this.topt2Title = title2;
        return this;
    }

    public OrderOptBuilder withTopt2(String title, String value) {
        this.topt2Title = title;
        this.topt2Val = value;
        return this;
    }

    public OrderOptBuilder withDepth(int depth) {
        this.depth = depth;
        return this;
    }

    public OrderOptBuilder withStockBuyNo(long stockBuyNo) {
        this.stockBuyNo = stockBuyNo;
        return this;
    }

    public OrderOptBuilder withOptPrice(long optPrice) {
        this.optPrice = optPrice;
        return this;
    }

    public OrderOpt build() {
        OrderOpt result = new OrderOpt();
        result.setOptNo(optNo);
        result.setSopt1Title(sopt1Title);
        result.setSopt1Val(sopt1Val);
        result.setSopt2Title(sopt2Title);
        result.setSopt2Val(sopt2Val);
        result.setDepth(depth);
        result.setTopt1Title(topt1Title);
        result.setTopt1Val(topt1Val);
        result.setTopt2Title(topt2Title);
        result.setTopt2Val(topt2Val);
        result.setOptQty(optQty);
        result.setStockBuyNo(stockBuyNo);
        result.setOptPrice(optPrice);
        return result;
    }

}
