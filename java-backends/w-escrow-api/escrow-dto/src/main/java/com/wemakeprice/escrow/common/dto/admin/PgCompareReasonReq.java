package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PgCompareReasonReq {
    private String seq;
    private String schStartDt;          //검색시작일
    private String schEndDt;            //검색종료일
    private String basicDt;             //기준일
    private String pgKind;              //PG구분
    private String reasonCode;          //사유코드
    private String divisionBusiness;    //거래구분
    private String purchaseNo;          //구매번호
    private long paymentAmount;         //위메프금액
    private long approvalAmount;        //승인금액
    private long discountAmount;        //할인금액
    private String parentMethodCd;      //결제수단
    private String isCash;              //유무료구분
    private String note;                //비고
    private String useYn;               //사용유무
    private String regId;               //등록자
}
