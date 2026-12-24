package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrderBannerResponse {
    @ApiModelProperty(notes = "링크 PC URL", required = true)
    private String linkPcUrl;
    @ApiModelProperty(notes = "링크 모바일 URL", required = true)
    private String linkMobileUrl;
    @ApiModelProperty(notes = "이미지 PC URL", required = true)
    private String imgPcUrl;
    @ApiModelProperty(notes = "이미지 모바일 URL", required = true)
    private String imgMobileUrl;
    @ApiModelProperty(notes = "모바일 헤더 명", required = true)
    private String mobileHeaderNm;
}
