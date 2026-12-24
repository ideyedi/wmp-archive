package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 위메프페이 결제 수단
 */
@Setter
@Getter
@Builder
public class WPayPaymentMethodResponse {
    @ApiModelProperty(notes = "결제수단 구분")
    private String type;
    @ApiModelProperty(notes = "결제수단명")
    private String name;
    @ApiModelProperty(notes = "위메프페이의 결제수단")
    private String wpayPayMthd;
    @ApiModelProperty(notes = "위메프페이의 결제수단 코드")
    private String wpayPayCd;
    @ApiModelProperty(notes = "이벤트활성화 여부")
    private boolean activeEvent;
    @ApiModelProperty(notes = "이벤트명")
    private String eventName;
    @ApiModelProperty(notes = "이미지 모바일 URL")
    private String mobileImgUrl;
    @ApiModelProperty(notes = "이미지 모바일 URL")
    private String activeMobileImgUrl;

}
