package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfoProduct;

public final class CJOShopOrderInfoProductBuilder {
    private String no;
    private String gdNo;
    private String orderQty;
    private String price;

    private CJOShopOrderInfoProductBuilder() {
    }

    public static CJOShopOrderInfoProductBuilder aCjoOrderInfoProduct() {
        return new CJOShopOrderInfoProductBuilder();
    }

    public CJOShopOrderInfoProductBuilder withNo(String no) {
        this.no = no;
        return this;
    }

    public CJOShopOrderInfoProductBuilder withGdNo(String gdNo) {
        this.gdNo = gdNo;
        return this;
    }

    public CJOShopOrderInfoProductBuilder withOrderQty(String orderQty) {
        this.orderQty = orderQty;
        return this;
    }

    public CJOShopOrderInfoProductBuilder withPrice(String price) {
        this.price = price;
        return this;
    }

    public CJOShopOrderInfoProduct build() {
        return CJOShopOrderInfoProduct.builder()
            .no(no)
            .gdNo(gdNo)
            .orderQty(orderQty)
            .price(price)
            .build();
    }
}
