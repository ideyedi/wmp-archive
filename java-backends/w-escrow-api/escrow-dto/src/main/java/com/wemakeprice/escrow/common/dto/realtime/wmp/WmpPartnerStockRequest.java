package com.wemakeprice.escrow.common.dto.realtime.wmp;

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
public class WmpPartnerStockRequest {

    @ApiModelProperty(value = "파트너 ID")
    private String partnerId;

    @ApiModelProperty(value = "상품정보")
    private List<WmpPartnerStockProductInfo> productInfo;

    public static WmpPartnerStockRequest create(String partnerId, List<WmpPartnerStockProductInfo> productInfo) {
        return new WmpPartnerStockRequest(partnerId, productInfo);
    }
}
