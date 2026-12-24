package com.wemakeprice.escrow.common.dto.ad;

import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CartRecommendRequest {

    @ApiModelProperty(value = "최소 상품 개수")
    private Integer minQuantity;
    @ApiModelProperty(value = "최대 상품 개수")
    private Integer maxQuantity;
    @ApiModelProperty(value = "한 페이지에 나타낼 아이템 수")
    private Integer pageSize;

    @ApiModelProperty(hidden = true)
    @Setter(AccessLevel.NONE)
    private String setGM;
    @ApiModelProperty(hidden = true)
    @Setter(AccessLevel.NONE)
    private String userAgentStr;
    @ApiModelProperty(hidden = true)
    @Setter(AccessLevel.NONE)
    private String appVersion;

    public void setHeaderParams(String setGM, String userAgentStr, String appVersion) {
        this.setGM = setGM;
        this.userAgentStr = userAgentStr;
        this.appVersion = appVersion;
    }
}
