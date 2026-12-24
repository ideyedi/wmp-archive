package com.wemakeprice.escrow.common.dto.admin;


import lombok.Data;

@Data
public class PgSettleCompareSumInfoRes {

    private String pgKind;                  //PG사
    private long apporvalPaymentAmt;        //결제요청금액(승인)
    private long cancelPaymentAmt;          //결제요청금액(취소)
    private long approvalFeeAmt;            //수수료(승인)
    private long cancelFeeAmt;              //수수료(취소)
    private long approvalVatAmt;            //부가세(승인)
    private long cancelVatAmt;              //부가세(취소)
    private long approvalSettleAmt;         //정산금액(승인)
    private long cancelSettleAmt;           //정산금액(취소)

}
