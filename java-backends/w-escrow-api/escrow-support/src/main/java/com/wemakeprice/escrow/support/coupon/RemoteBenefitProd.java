package com.wemakeprice.escrow.support.coupon;

import lombok.Data;

import java.util.List;

@Data
public class RemoteBenefitProd {
    private long prodNo;
    private int lcate;
    private int mcate;
    private int scate;
    private int dcate;
    private String partnerId;
    private String wmpSupportDiscountYn;
    private Long brandNo;
    private List<String> dealNoList;
    private List<String> promoNoList;
    private String isNotExcept;

    public static RemoteBenefitProd create(long prodNo, int lcate, int mcate, int scate, int dcate) {
        RemoteBenefitProd prod = new RemoteBenefitProd();
        prod.setProdNo(prodNo);
        prod.setLcate(lcate);
        prod.setMcate(mcate);
        prod.setScate(scate);
        prod.setDcate(dcate);
        return prod;
    }
}




