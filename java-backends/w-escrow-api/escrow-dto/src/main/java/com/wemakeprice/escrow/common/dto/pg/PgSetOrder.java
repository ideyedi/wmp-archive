package com.wemakeprice.escrow.common.dto.pg;

import com.wemakeprice.escrow.common.dto.admin.PgKind;
import lombok.Data;

@Data
public class PgSetOrder {
    //사용자번호
    private long mid;

    //PG구분
    private PgKind pgKind;

    //상점ID
    private String pgMid;

    //상품명
    private String prodNm;

    //PG 결제 금액
    private String pgAmount;

    //구매자명
    private String purchaseName;

    //구매자 전화번호
    private String purchasePhone;

    //구매자 이메일
    private String purchaseEmail;

    //인증 요청후 Return URL
    private String returnUrl;

    //결제수단 코드
    private String parentMethodCd;

    //결제수단 코드 (상세)
    private String methodCd;

    //카드 할부개월
    private String cardQuota;

    //현금영수증 구분
    private String vaReceipt;

    //현금영수증 전화번호
    private String vaReceiptTel;

    //현금영수증 카드번호
    private String vaReceiptCard;

    //현금영수증 사업자번호
    private String vaReceiptBissNo;

    //휴대폰결제 통신사
    private String mobileCompany;

    //가상계좌 입금마감일
    private String vbankDate = "";

    //클라이언트 IP
    private String custIp;

    //주문번호 생성을 위한 uniqe key
    private long cartPathNo;
}
