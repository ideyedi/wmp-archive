package com.wemakeprice.escrow.common.dto.stock;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 5. 11..
 */
@Data
public class StockBuy {
    private long stockBuyNo;
    private long stockSellNo;
    private int buyQty;
    private String buyStatus;
    @ApiModelProperty(notes = "주문취소 재고환원 요청한 클레임번들번호", required = true)
    private long claimBundleNo;
    @ApiModelProperty(notes = "남은재고 변경여부(Y:stock_sell.remain_qty 변경, N:stock_sell.remain_qty 미변경)", required = true)
    private String remainChgYn;
    private String regDt;
    private String chgDt;
}

