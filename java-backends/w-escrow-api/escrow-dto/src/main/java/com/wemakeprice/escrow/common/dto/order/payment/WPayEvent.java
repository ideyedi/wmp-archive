package com.wemakeprice.escrow.common.dto.order.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WPayEvent {
    @ApiModelProperty(notes = "이벤트구분", position = 1)
    private String eventType;
    @ApiModelProperty(notes = "이벤트명", position = 2)
    private String eventName;
    @ApiModelProperty(notes = "이미지 모바일 URL", position = 3)
    private String mobileImgUrl;
    @ApiModelProperty(notes = "이미지 모바일 URL", position = 4)
    private String activeMobileImgUrl;
}