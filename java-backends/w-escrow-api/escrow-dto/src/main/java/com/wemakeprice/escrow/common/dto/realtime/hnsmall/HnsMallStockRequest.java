package com.wemakeprice.escrow.common.dto.realtime.hnsmall;

import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HnsMallStockRequest {

    @ApiModelProperty(name = "업체ID", value = "PAWMP", required = true)
    private String partnerId;
    @ApiModelProperty(name = "재고 체크 상품 정보", required = true)
    private List<HnsMallStockProduct> productInfo;

    public static HnsMallStockRequest create(List<HnsMallStockProduct> productInfo) {
        return new HnsMallStockRequest("PAWMP", productInfo);
    }
}
