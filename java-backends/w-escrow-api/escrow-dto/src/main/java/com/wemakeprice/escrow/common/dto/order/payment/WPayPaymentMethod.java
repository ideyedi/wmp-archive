package com.wemakeprice.escrow.common.dto.order.payment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.ObjectUtils;

/**
 * 위메프페이 결제 수단
 */
@Setter(AccessLevel.PRIVATE)
@Getter
@ToString
public class WPayPaymentMethod {
    @ApiModelProperty(notes = "결제수단 구분", position = 1)
    private String type;
    @ApiModelProperty(notes = "결제수단명", position = 1)
    private String name;
    @JsonIgnore
    private boolean canEvent;
    @ApiModelProperty(notes = "위메프페이의 결제수단", position = 1)
    private String wpayPayMthd;
    @ApiModelProperty(notes = "위메프페이의 결제수단 코", position = 1)
    private String wpayPayCd;

    @ApiModelProperty(notes = "이벤트활성화 여부", position = 2)
    private boolean activeEvent;
    @ApiModelProperty(notes = "이벤트명", position = 2)
    private String eventName;
    @ApiModelProperty(notes = "이미지 모바일 URL", position = 3)
    private String mobileImgUrl;
    @ApiModelProperty(notes = "이미지 모바일 URL", position = 4)
    private String activeMobileImgUrl;

    public WPayPaymentMethod() {
    }

    @Builder
    public WPayPaymentMethod(String type, String wpayPayMthd, String wpayPayCd, String name, boolean canEvent) {
        this.activeEvent = false;
        this.type = type;
        this.wpayPayMthd = wpayPayMthd;
        this.wpayPayCd = wpayPayCd;
        this.name = name;
        this.canEvent = canEvent;
    }

    /**
     * 결제수단에 이벤트를 적용한다.
     *
     * @param wPayEvent
     * @return
     */
    public WPayPaymentMethod applyEvent(WPayEvent wPayEvent) {
        if (ObjectUtils.notEqual(this.type, wPayEvent.getEventType())) {
            return this;
        }

        WPayPaymentMethod method = new WPayPaymentMethod();
        method.setActiveEvent(true);
        method.setType(this.type);
        method.setName(this.name);
        method.setWpayPayCd(this.wpayPayCd);
        method.setWpayPayMthd(this.wpayPayMthd);
        method.setEventName(wPayEvent.getEventName());
        method.setMobileImgUrl(wPayEvent.getMobileImgUrl());
        method.setActiveMobileImgUrl(wPayEvent.getActiveMobileImgUrl());
        return method;
    }
}
