package com.wemakeprice.escrow.common.dto.realtime.wmp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WmpPartnerCheckResponse {

    @ApiModelProperty(value = "파트너 ID", required = true)
    private String partnerId;

    @ApiModelProperty(value = "주문여부", required = true)
    private String orderYn;

    public static WmpPartnerCheckResponse create(String partnerId, String orderYn) {
        return new WmpPartnerCheckResponse(partnerId, orderYn);
    }
}
