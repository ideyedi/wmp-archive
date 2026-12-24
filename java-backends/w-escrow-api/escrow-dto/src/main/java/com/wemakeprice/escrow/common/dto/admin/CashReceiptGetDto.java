package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class CashReceiptGetDto {
    private int pgSeqNo;
    private String pgMid;
    private String method;
    private String platform;
    private long bundleNo;
    private long paymentNo;
    private long purchaseNo;
    private String pgOid;
    private String pgTid;
    private String partnerId;
    private long amount;
    private String cashCardNum;
    private String orderDt;
    private String requestDt;
    private String completedDt;
    private String customBusinessNum;
    private String customMertName;
    private String cashReceiptUse;
    private String selfIssue;
    private String cashReceiptCompleteNo;
    private String pgMethodCd;
    private String regDt;
    private String result;
    private String resultMessage;
    private String cultureCostYn;
    private String cashReceiptNum;
    private String shipCompleteDt;      //배송완료일
    private String cashReceiptIssueDt;   //현금영수증 발급일
    private String cashReceiptIssueType; //현금영수증 발급처
}
