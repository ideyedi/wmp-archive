package com.wemakeprice.escrow.common.dto.payment.verification;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
@Api(description = "주문생성금액검증")
public class TotalOrderPrice {

    @ApiModelProperty(notes = "총상품전체주문금액", required = true)
    private long totProdPrice;
    @ApiModelProperty(notes = "구매상품정보(금액/수량)", required = true)
    private Map<Long, TotalOrderProd> totOrderProdMap;
    @ApiModelProperty(notes = "총상품쿠폰할인금액", required = true)
    private long totProdCouponPrice;
    @ApiModelProperty(notes = "총배송비전체주문금액", required = true)
    private long totShipPrice;
    @ApiModelProperty(notes = "총배송비쿠폰할인금액", required = true)
    private long totShipCouponPrice;
    @ApiModelProperty(notes = "총즉시(상품/제휴)할인금액", required = true)
    private long totAffliDiscountPrice;
    @ApiModelProperty(notes = "총장바구니할인금액", required = true)
    private long totCartDiscountPrice;
    @ApiModelProperty(notes = "총포인트사용요청 금액(인증완료금액)", required = true)
    private long totPointPrice;
    @ApiModelProperty(notes = "주문생성 PG결제 금액", required = true)
    private long createPgPrice;


    public long calculatePgPrice() {
        return getTotProdPrice() + getTotShipPrice() - getTotProdCouponPrice() - getTotShipCouponPrice() - getTotCartDiscountPrice() - getTotPointPrice();
    }

}
