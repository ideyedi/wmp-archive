package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOderInfoOptionInfo;

public final class CJOShopOderInfoOptionInfoBuilder {
    private String name;
    private String value;
    private String price;
    private String qty;
    private String stockNo;

    private CJOShopOderInfoOptionInfoBuilder() {
    }

    public static CJOShopOderInfoOptionInfoBuilder aCjoOderInfoOptionInfo() {
        return new CJOShopOderInfoOptionInfoBuilder();
    }

    public CJOShopOderInfoOptionInfoBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CJOShopOderInfoOptionInfoBuilder withValue(String value) {
        this.value = value;
        return this;
    }

    public CJOShopOderInfoOptionInfoBuilder withPrice(String price) {
        this.price = price;
        return this;
    }

    public CJOShopOderInfoOptionInfoBuilder withQty(String qty) {
        this.qty = qty;
        return this;
    }

    public CJOShopOderInfoOptionInfoBuilder withStockNo(String stockNo) {
        this.stockNo = stockNo;
        return this;
    }

    public CJOShopOderInfoOptionInfo build() {
        return CJOShopOderInfoOptionInfo.builder()
            .name(name)
            .value(value)
            .price(price)
            .qty(qty)
            .stockNo(stockNo)
            .build();
    }
}
