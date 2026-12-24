package com.wemakeprice.escrow.common.dto.hybrid;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "융합 구매정보 제공")
public class HybridPurchase extends BaseModel {

    @ApiModelProperty(notes = "구매번호", required = true, position = 1)
    private String purchaseNo;
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 2)
    private String mid;
    @ApiModelProperty(notes = "CARD(신용카드),VBANK(무통장입금),RBANK(실시간계좌이체),PHONE(휴대폰결제),EASY(간편결제),FREE(0원결제)", required = true, position = 3)
    private ParentMethodCd parentMethodCd;
    @ApiModelProperty(notes = "주문일시", required = true, position = 4)
    private String orderDt;
    @ApiModelProperty(notes = "총상품금액", required = true, position = 5)
    private String totProdPrice;
    @ApiModelProperty(notes = "총배송비금액", required = true, position = 6)
    private String totShipPrice;
    @ApiModelProperty(notes = "총상품할인금액", required = true, position = 7)
    private String totProdDiscount;
    @ApiModelProperty(notes = "배송비 할인금액", required = true, position = 8)
    private String totShipDiscount;
    @ApiModelProperty(notes = "장바구니할인금액", required = true, position = 9)
    private String cartDiscountPrice;
    @ApiModelProperty(notes = "총결제금액(PG결제금액 + 포인트결제금액)", required = true, position = 10)
    private String totPaymentPrice;
    @ApiModelProperty(notes = "PG결제금액", required = true, position = 11)
    private String pgPaymentPrice;
    @ApiModelProperty(notes = "포인트결제금액", required = true, position = 12)
    private String pointPaymentPrice;
    @ApiModelProperty(notes = "묶음정보", required = true, position = 13)
    private List<HybridBundle> hybridBundleList;
    @ApiModelProperty(notes = "상품정보", required = true, position = 14)
    private List<HybridOrderProd> hybridOrderProdList;

    // OrderHistory Log 호출시 사용 (front에서 사용)
    @ApiModelProperty(notes = "wmp_pcstamp", required = true, position = 15)
    private String pcstamp;
}