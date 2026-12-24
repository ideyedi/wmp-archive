package com.wemakeprice.escrow.common.dto.realtime.wmp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
public class WmpPartnerPriceOptionInfo {

    @ApiModelProperty(value = "옵션 번호")
    private Long optNo;

    @ApiModelProperty(value = "업체 옵션 코드")
    private String sellerOptionCode;

    @ApiModelProperty(value = "옵션 추가 가격")
    private Long optPrice;

    @ApiModelProperty(value = "옵션가(상품가 + 옵션 추가 가격)")
    private Long optSalePrice;

    @Builder
    private WmpPartnerPriceOptionInfo(Long optNo, String sellerOptionCode, Long optPrice, Long optSalePrice) {
        this.optNo = optNo;
        this.sellerOptionCode = sellerOptionCode;
        this.optPrice = optPrice;
        this.optSalePrice = optSalePrice;
    }
}
