package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOderInfoOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfoProduct;

import java.util.List;

public final class CJOShopOrderInfoBuilder {
    private CJOShopOrderInfoProduct CJOShopOrderInfoProduct;
    private List<CJOShopOderInfoOptionInfo> CJOShopOderInfoOptionInfo;
    private String partnerId;

    private CJOShopOrderInfoBuilder() {
    }

    public static CJOShopOrderInfoBuilder aCjoOrderInfo() {
        return new CJOShopOrderInfoBuilder();
    }

    public CJOShopOrderInfoBuilder withCjoOrderInfoProduct(CJOShopOrderInfoProduct CJOShopOrderInfoProduct) {
        this.CJOShopOrderInfoProduct = CJOShopOrderInfoProduct;
        return this;
    }

    public CJOShopOrderInfoBuilder withCjoOderInfoOptionInfo(List<CJOShopOderInfoOptionInfo> CJOShopOderInfoOptionInfo) {
        this.CJOShopOderInfoOptionInfo = CJOShopOderInfoOptionInfo;
        return this;
    }

    public CJOShopOrderInfoBuilder withPartnerId(String partnerId) {
        this.partnerId = partnerId;
        return this;
    }

    public CJOShopOrderInfo build() {
        return CJOShopOrderInfo.builder()
            .cjoShopOrderInfoProduct(CJOShopOrderInfoProduct)
            .cjoShopOderInfoOptionInfo(CJOShopOderInfoOptionInfo)
            .partnerId(partnerId)
            .build();
    }
}
