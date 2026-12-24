package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoProduct;

public final class CJOShopStockRemainInfoProductBuilder {
    private String no;
    private String remainYn;
    private String goodsQty;

    private CJOShopStockRemainInfoProductBuilder() {
    }

    public static CJOShopStockRemainInfoProductBuilder aCjoStockRemainInfoProduct() {
        return new CJOShopStockRemainInfoProductBuilder();
    }

    public CJOShopStockRemainInfoProductBuilder withNo(String no) {
        this.no = no;
        return this;
    }

    public CJOShopStockRemainInfoProductBuilder withRemainYn(String remainYn) {
        this.remainYn = remainYn;
        return this;
    }

    public CJOShopStockRemainInfoProductBuilder withGoodsQty(String goodsQty) {
        this.goodsQty = goodsQty;
        return this;
    }

    public CJOShopStockRemainInfoProduct build() {
        CJOShopStockRemainInfoProduct cjoShopStockRemainInfoProduct = new CJOShopStockRemainInfoProduct();
        cjoShopStockRemainInfoProduct.setNo(no);
        cjoShopStockRemainInfoProduct.setRemainYn(remainYn);
        cjoShopStockRemainInfoProduct.setGoodsQty(goodsQty);
        return cjoShopStockRemainInfoProduct;
    }
}
