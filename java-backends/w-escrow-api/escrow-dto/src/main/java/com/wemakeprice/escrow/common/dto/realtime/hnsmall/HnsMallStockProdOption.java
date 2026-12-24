package com.wemakeprice.escrow.common.dto.realtime.hnsmall;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
public class HnsMallStockProdOption {

    @ApiModelProperty(name = "구매 수량", required = true)
    private Integer buyQty;
    @ApiModelProperty(name = "업체 옵션 코드", required = true)
    private String sellerOptionCode;

    @Builder
    public HnsMallStockProdOption(Integer buyQty, String sellerOptionCode) {
        this.buyQty = buyQty;
        this.sellerOptionCode = sellerOptionCode;
    }
}
