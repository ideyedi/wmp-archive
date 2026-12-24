package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PgCompareReasonRes {
    private long seq;
    private String basicDt;             //기준일
    private String pgKind;              //PG구분
    private String reasonCode;          //사유코드
    private String divisionBusiness;    //거래구분
    private String divisionBusinessNm;  //거래구분명
    private String purchaseNo;          //구매번호
    private long paymentAmount;         //위메프금액
    private long approvalAmount;        //승인금액
    private long discountAmount;        //할인금액
    private String parentMethodCd;      //결제수단
    private String isCash;              //유무료구분
    private String isCashName;          //유무료구분명
    private String note;                //비고
    private String orderDt;             //결제 일자
    private String regId;
    private String regDt;
    private String chgId;
    private String chgDt;
}
