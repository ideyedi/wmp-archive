package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProd;

public class GSShopProdBuilder {
    private String prdNo = "1";
    private String stockNo = "";
    private String ordQty = "5";
    private String prdNm = "테스트 상품";
    private String stockNm = "";
    private String selPrc = "1000";
    private String sellerPrdCd = "112345";
    private String sellerStockCd = "";
    private String stockStat = "01";   // 01 : 판매가능, 02 : 품절, 03 : 주문수량 부족, 04 : 판매가 불일치

    public static GSShopProdBuilder aGSShopProdBuilder() {
        return new GSShopProdBuilder();
    }

    public GSShopProdBuilder withStockStat(String stockStat) {
        this.stockStat = stockStat;
        return this;
    }

    public GSShopProd build() {
        GSShopProd gsShopProd = GSShopProd.builder()
            .prdNo(prdNo)
            .stockNo(stockNo)
            .ordQty(ordQty)
            .prdNm(prdNm)
            .stockNm(stockNm)
            .selPrc(selPrc)
            .sellerPrdCd(sellerPrdCd)
            .sellerStockCd(sellerStockCd)
            .build();

        gsShopProd.setStockStat(stockStat);
        return gsShopProd;
    }
}
