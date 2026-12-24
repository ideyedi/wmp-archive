package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method;

import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AvailablePaymentMethodList {

    private List<AvailableCardPaymentMethod> cardList = new ArrayList<>();
    private List<AvailablePaymentMethod> vbankList = new ArrayList<>();
    private List<AvailablePaymentMethod> phoneList = new ArrayList<>();
    private List<AvailableEasyPaymentMethod> easyList = new ArrayList<>();
    private List<AvailablePaymentMethod> wpayEasyList = new ArrayList<>();
    private List<AvailablePaymentMethod> wpayEtcEasyList = new ArrayList<>();
    private List<AvailablePaymentMethod> wpayAcctList = new ArrayList<>();
    private boolean rbank;

    @Builder
    public AvailablePaymentMethodList(
        List<AvailableCardPaymentMethod> cardList,
        List<AvailablePaymentMethod> vbankList,
        List<AvailablePaymentMethod> phoneList,
        List<AvailableEasyPaymentMethod> easyList,
        List<AvailablePaymentMethod> wpayEasyList,
        List<AvailablePaymentMethod> wpayEtcEasyList,
        List<AvailablePaymentMethod> wpayAcctList, boolean rbank) {
        this.cardList = cardList;
        this.vbankList = vbankList;
        this.phoneList = phoneList;
        this.easyList = easyList;
        this.wpayEasyList = wpayEasyList;
        this.wpayEtcEasyList = wpayEtcEasyList;
        this.wpayAcctList = wpayAcctList;
        this.rbank = rbank;
    }
}
