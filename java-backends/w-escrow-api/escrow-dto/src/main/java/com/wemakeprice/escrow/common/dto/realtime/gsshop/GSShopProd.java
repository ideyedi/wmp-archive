package com.wemakeprice.escrow.common.dto.realtime.gsshop;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class GSShopProd {

    @ApiModelProperty(name = "제휴몰 상품번호")
    private String prdNo;
    @ApiModelProperty(name = "제휴몰 옵션번호")
    private String stockNo;
    @ApiModelProperty(name = "주문수량")
    private String ordQty;
    @ApiModelProperty(name = "상품명")
    private String prdNm;
    @ApiModelProperty(name = "옵션명")
    private String stockNm;
    @ApiModelProperty(name = "판매가")
    private String selPrc;
    @ApiModelProperty(name = "GSSHOP 상품코드")
    private String sellerPrdCd;
    @ApiModelProperty(name = "GSSHOP 상품속성코드")
    private String sellerStockCd;
    @ApiModelProperty(name = "GSSHOP 재고상태")
    private String stockStat;   // 01 : 판매가능, 02 : 품절, 03 : 주문수량 부족, 04 : 판매가 불일치

    @Builder
    public GSShopProd(String prdNo, String stockNo, String ordQty, String prdNm, String stockNm, String selPrc, String sellerPrdCd, String sellerStockCd) {
        this.prdNo = prdNo;
        this.stockNo = stockNo;
        this.ordQty = ordQty;
        this.prdNm = prdNm;
        this.stockNm = stockNm;
        this.selPrc = selPrc;
        this.sellerPrdCd = sellerPrdCd;
        this.sellerStockCd = sellerStockCd;
    }
}
