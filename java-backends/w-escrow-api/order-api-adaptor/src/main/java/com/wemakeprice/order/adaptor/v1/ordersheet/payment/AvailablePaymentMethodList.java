package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
public class AvailablePaymentMethodList {
    private List<AvailableCardPaymentMethod> cardList = new ArrayList<>();
    private List<AvailablePaymentMethod> vbankList = new ArrayList<>();
    private List<AvailablePaymentMethod> phoneList = new ArrayList<>();
    private List<AvailablePaymentMethod> easyList = new ArrayList<>();
    private boolean rbank;
    private boolean naverPay;
    private boolean kakaoPay;
    private boolean wonderPay;
}
