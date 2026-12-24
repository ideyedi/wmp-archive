package com.wemakeprice.escrow.common.dto.order.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PaymentVbankManage {
    @ApiModelProperty(notes = "관리번호", position = 1)
    private long mngNo;
    @ApiModelProperty(notes = "구매번호", position = 2)
    private long purchaseNo;
    @ApiModelProperty(notes = "처리유형(VBankComplete: 가상계좌 입금확인, 가상계좌 주문취소:VBankCancel)", position = 3)
    private String processType;
    @ApiModelProperty(notes = "처리상태(R:대기, S:성공, F:실패, C:취소)", position = 4)
    private String processStatus;
    @ApiModelProperty(notes = "결과코드", position = 5)
    private String resultCd;
    @ApiModelProperty(notes = "결과메시지", position = 6)
    private String resultMessage;
    @ApiModelProperty(notes = "등록자아이디", position = 7)
    private String regId;
    @ApiModelProperty(notes = "등록일시", position = 8)
    private String regDt;
    @ApiModelProperty(notes = "변경자아이디", position = 9)
    private String chgId;
    @ApiModelProperty(notes = "변경일시", position = 10)
    private String chgDt;
    @ApiModelProperty(notes = "inicis 전용- 가상계좌 채번 TID", position = 11)
    private String pgOrgTid;
}