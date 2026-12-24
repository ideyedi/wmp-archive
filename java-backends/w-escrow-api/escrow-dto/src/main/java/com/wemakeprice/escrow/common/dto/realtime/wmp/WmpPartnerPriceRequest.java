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
public class WmpPartnerPriceRequest {

    @ApiModelProperty(value = "파트너 ID")
    private String partnerId;

    @ApiModelProperty(value = "상품정보")
    private List<WmpPartnerProductPriceInfo> productPriceInfoList;

    public static WmpPartnerPriceRequest create(String partnerId, List<WmpPartnerProductPriceInfo> productPriceInfoList) {
        return new WmpPartnerPriceRequest(partnerId, productPriceInfoList);
    }
}
