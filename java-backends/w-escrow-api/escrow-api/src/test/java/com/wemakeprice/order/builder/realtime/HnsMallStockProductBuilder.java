package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProdOption;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProduct;
import java.util.List;
import lombok.Getter;
import org.assertj.core.util.Lists;

@Getter
public class HnsMallStockProductBuilder {

    private List<HnsMallStockProdOption> option; // 옵션

    public static HnsMallStockProductBuilder aHnsMallStockProductBuilder() {
        return new HnsMallStockProductBuilder();
    }

    public HnsMallStockProductBuilder withOptions(HnsMallStockProdOption... hnsMallStockProdOptions) {
        this.option = Lists.newArrayList(hnsMallStockProdOptions);
        return this;
    }

    public HnsMallStockProduct build() {
        return HnsMallStockProduct.builder()
            .productNo(1L)
            .sellerProdCode("prod00")
            .buyQty(3)
            .build();
    }
}
