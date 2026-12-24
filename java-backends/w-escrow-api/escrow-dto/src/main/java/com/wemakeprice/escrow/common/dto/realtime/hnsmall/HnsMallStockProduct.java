package com.wemakeprice.escrow.common.dto.realtime.hnsmall;

import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
public class HnsMallStockProduct {

    @ApiModelProperty(name = "상품번호", required = true)
    private long productNo;
    @ApiModelProperty(name = "업체상품코드 (존재시 사용)")
    private String sellerProdCode;
    @ApiModelProperty(name = "구매수량 (옵션 없는 경우 필수)")
    private Integer buyQty;
    @ApiModelProperty(name = "옵션")
    private List<HnsMallStockProdOption> option;

    @Builder
    public HnsMallStockProduct(long productNo, String sellerProdCode, Integer buyQty, List<HnsMallStockProdOption> option) {
        this.productNo = productNo;
        this.sellerProdCode = sellerProdCode;
        this.buyQty = buyQty;
        this.option = option;
    }
}
