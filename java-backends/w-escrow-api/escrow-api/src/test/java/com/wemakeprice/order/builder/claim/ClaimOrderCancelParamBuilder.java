package com.wemakeprice.order.builder.claim;

import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.order.product.ProductType;

public class ClaimOrderCancelParamBuilder {

    private long purchaseNo = 10000;
    private long bundleNo = 123456;
    private long prodNo = 1000001;
    private long optNo = 50000;
    private int cancelQty = 5;
    private long claimBundleNo = 1324;
    private long mid = 12222;
    private long orderOptNo = 9999;
    private String prodType = ProductType.NEW.getCode();

    public static ClaimOrderCancelParamBuilder aClaimOrderCancelParam() {
        return new ClaimOrderCancelParamBuilder();
    }

    public ClaimOrderCancelParamBuilder withPurchaseNo(long purchaseNo) {
        this.purchaseNo = purchaseNo;
        return this;
    }

    public ClaimOrderCancelParamBuilder withProdNo(long prodNo) {
        this.prodNo = prodNo;
        return this;
    }

    public ClaimOrderCancelParamBuilder withProductType(ProductType productType) {
        this.prodType = productType.getCode();
        return this;
    }


    public ClaimOrderCancelParam build() {

        ClaimOrderCancelParam claimOrderCancelParam = new ClaimOrderCancelParam();
        claimOrderCancelParam.setPurchaseNo(this.purchaseNo);
        claimOrderCancelParam.setBundleNo(this.bundleNo);
        claimOrderCancelParam.setProdNo(this.prodNo);
        claimOrderCancelParam.setOptNo(this.optNo);
        claimOrderCancelParam.setCancelQty(this.cancelQty);
        claimOrderCancelParam.setClaimBundleNo(this.claimBundleNo);
        claimOrderCancelParam.setMid(this.mid);
        claimOrderCancelParam.setOrderOptNo(this.orderOptNo);
        claimOrderCancelParam.setProdType(this.prodType);


        return claimOrderCancelParam;
    }

}
