package com.wemakeprice.escrow.common.dto.payment;

/**
 * Created by hoons on 2017. 4. 21..
 */
public enum BundleKind {
    NONE(0),
    PRD(1), //상품별 배송
    BND(2), //묶음배송
    ;

    private int code;

    public int getCode() {
        return code;
    }

    BundleKind(int code) {
        this.code = code;
    }

    public static BundleKind getBundleKind(int code){
        for(BundleKind bundleKind : BundleKind.values()){
            if(bundleKind.code == code){
                return bundleKind;
            }
        }
        return BundleKind.NONE;
    }

}
