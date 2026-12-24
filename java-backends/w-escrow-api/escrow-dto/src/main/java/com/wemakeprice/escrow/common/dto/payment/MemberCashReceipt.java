package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.Constants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.function.UnaryOperator;

/**
 * Created on 2019. 2. 12.
 */
@Data
public class MemberCashReceipt {
    @ApiModelProperty(notes = "회원번호", required = true)
    private long mid;
    @ApiModelProperty(notes = "요청용도(RP:개인소득공제용/RS:사업자증빙용/RN:신청안함)", required = true)
    private String cashReceiptUsage;
    @ApiModelProperty(notes = "요청타입(M:휴대폰번호/C:현금영수증 카드번호/V:사업자번호)")
    private String cashReceiptType;
    @ApiModelProperty(notes = "요청번호")
    private String cashReceiptNo;
    @ApiModelProperty(notes = "현금영수증저장여부(Y:저장)")
    private String cashReceiptStatus; //주문 생성시 현금영수증 저장여부를 체크할때 사용함. 주문서 프론트에서 넣어주고 있다.

    /**
     * 요청타입이 휴대폰 인 경우 복호화
     *
     * @param decryptMobileFunction 휴대폰 정보를 복호화 하는 함수
     * @return 복호화된 휴대폰번호를 갖는 현금영수증
     */
    public MemberCashReceipt decryptCashReceiptNoIfMobileType(UnaryOperator<String> decryptMobileFunction) {
        if (Constants.CASH_RECEIPT_TYPE_M.equals(cashReceiptType)) {
            String decryptCashReceiptNo = decryptMobileFunction.apply(cashReceiptNo);

            MemberCashReceipt memberCashReceipt = new MemberCashReceipt();
            memberCashReceipt.setCashReceiptNo(decryptCashReceiptNo);
            memberCashReceipt.setMid(this.mid);
            memberCashReceipt.setCashReceiptUsage(this.cashReceiptUsage);
            memberCashReceipt.setCashReceiptType(this.cashReceiptType);
            memberCashReceipt.setCashReceiptStatus(this.cashReceiptStatus);

            return memberCashReceipt;
        }
        return this;
    }
}
