package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfoProduct;

import java.util.List;

public final class CJOShopStockRemainInfoBuilder {
    private CJOShopStockRemainInfoProduct CJOShopStockRemainInfoProduct;
    private List<CJOShopStockRemainInfoOptionInfo> CJOShopStockRemainInfoOptionInfo;

    private CJOShopStockRemainInfoBuilder() {
    }

    public static CJOShopStockRemainInfoBuilder aCjoStockRemainInfo() {
        return new CJOShopStockRemainInfoBuilder();
    }

    public CJOShopStockRemainInfoBuilder withCjoStockRemainInfoProduct(CJOShopStockRemainInfoProduct CJOShopStockRemainInfoProduct) {
        this.CJOShopStockRemainInfoProduct = CJOShopStockRemainInfoProduct;
        return this;
    }

    public CJOShopStockRemainInfoBuilder withCjoStockRemainInfoOptionInfo(List<CJOShopStockRemainInfoOptionInfo> CJOShopStockRemainInfoOptionInfo) {
        this.CJOShopStockRemainInfoOptionInfo = CJOShopStockRemainInfoOptionInfo;
        return this;
    }

    public CJOShopStockRemainInfo build() {
        CJOShopStockRemainInfo CJOShopStockRemainInfo = new CJOShopStockRemainInfo();
        CJOShopStockRemainInfo.setCjoShopStockRemainInfoProduct(CJOShopStockRemainInfoProduct);
        CJOShopStockRemainInfo.setCjoShopStockRemainInfoOptionInfo(CJOShopStockRemainInfoOptionInfo);
        return CJOShopStockRemainInfo;
    }
}
