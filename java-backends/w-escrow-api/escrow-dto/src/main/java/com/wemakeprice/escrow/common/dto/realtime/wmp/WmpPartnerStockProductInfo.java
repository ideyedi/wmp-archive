package com.wemakeprice.escrow.common.dto.realtime.wmp;

import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

@ToString
@Getter
@NoArgsConstructor
public class WmpPartnerStockProductInfo {

    @ApiModelProperty(notes = "실시간 재고체크 상품번호", required = true)
    private long productNo;

    @ApiModelProperty(notes = "실시간 재고체크 업체상품코드")
    private String sellerProdCode;

    @ApiModelProperty(notes = "옵션없을 경우 갯수")
    private Integer buyQty;

    @ApiModelProperty(notes = "실시간 재고체크 옵션정보")
    private List<WmpPartnerStockOptionInfo> optionInfo;

    @Builder
    private WmpPartnerStockProductInfo(long productNo, String sellerProdCode, Integer buyQty, List<WmpPartnerStockOptionInfo> optionInfo) {
        this.productNo = productNo;
        this.sellerProdCode = sellerProdCode;
        this.buyQty = buyQty;
        this.optionInfo = CollectionUtils.isEmpty(optionInfo) ? null : optionInfo;
    }
}
