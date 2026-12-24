package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProduct;
import java.util.List;
import lombok.Getter;
import org.assertj.core.util.Lists;

@Getter
public class HnsMallProductInfoBuilder {

    private List<HnsMallStockProduct> productInfo;

    public static HnsMallProductInfoBuilder aHnsMallProductInfoBuilder() {
        return new HnsMallProductInfoBuilder();
    }

    public HnsMallProductInfoBuilder withHnsMallProducts(HnsMallStockProduct... hnsMallStockProducts) {
        this.productInfo = Lists.newArrayList(hnsMallStockProducts);
        return this;
    }

    public HnsMallStockRequest build() {
        return HnsMallStockRequest.create(this.productInfo);
    }
}
