package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class WPayOrderSheetPolicyResponse {
    @ApiModelProperty(notes = "위메프페이 이벤트버튼 기본결제수단 코드", required = true)
    private String defaultWPayEventPaymentParentMethodCd;
    @ApiModelProperty(notes = "위메프페이 이벤트버튼 기본결제수단 상세코드", required = true)
    private String defaultWPayEventPaymentMethodCd;
    @ApiModelProperty(notes = "위메프페이 제휴카드 Map - wonderCd", required = true)
    private Map<String/* wonderCd */, List<String>> affiliateCardGroupForWPay;
    @ApiModelProperty(notes = "위메프페이 결제 수단", required = true)
    private List<WPayPaymentMethod> wpayPaymentMethods;
}
