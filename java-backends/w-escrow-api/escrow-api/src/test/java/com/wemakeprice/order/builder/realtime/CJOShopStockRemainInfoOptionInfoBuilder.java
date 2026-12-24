package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoOptionInfo;

public final class CJOShopStockRemainInfoOptionInfoBuilder {
    private String name;
    private String value;
    private String remainYn;
    private String goodsQty;
    private String stockNo;

    private CJOShopStockRemainInfoOptionInfoBuilder() {
    }

    public static CJOShopStockRemainInfoOptionInfoBuilder aCjoStockRemainInfoOptionInfo() {
        return new CJOShopStockRemainInfoOptionInfoBuilder();
    }

    public CJOShopStockRemainInfoOptionInfoBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CJOShopStockRemainInfoOptionInfoBuilder withValue(String value) {
        this.value = value;
        return this;
    }

    public CJOShopStockRemainInfoOptionInfoBuilder withRemainYn(String remainYn) {
        this.remainYn = remainYn;
        return this;
    }

    public CJOShopStockRemainInfoOptionInfoBuilder withGoodsQty(String goodsQty) {
        this.goodsQty = goodsQty;
        return this;
    }

    public CJOShopStockRemainInfoOptionInfoBuilder withStockNo(String stockNo) {
        this.stockNo = stockNo;
        return this;
    }

    public CJOShopStockRemainInfoOptionInfo build() {
        CJOShopStockRemainInfoOptionInfo CJOShopStockRemainInfoOptionInfo = new CJOShopStockRemainInfoOptionInfo();
        CJOShopStockRemainInfoOptionInfo.setName(name);
        CJOShopStockRemainInfoOptionInfo.setValue(value);
        CJOShopStockRemainInfoOptionInfo.setRemainYn(remainYn);
        CJOShopStockRemainInfoOptionInfo.setGoodsQty(goodsQty);
        CJOShopStockRemainInfoOptionInfo.setStockNo(stockNo);
        return CJOShopStockRemainInfoOptionInfo;
    }
}
