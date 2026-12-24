package com.wemakeprice.escrow.common.dto.payment;

/**
 * Created by hoons on 2017. 4. 20..
 */
public enum PaymentStatus {
    NONE(0,"none", ""),
//    F1(1,"F1", "요청"),
//    F2(2,"F2", "진행중"),
//    F3(3,"F3", "완료"),
//    F4(4,"F4", "실패"),
//    F8(5,"F8", "철회"),
//    F9(6,"F9", "만료"),
    F1(1,"F1", "결제요청"),             //주문생성단계(주문Data에 F1이 있으면 비정상 주문임)
    F2(2,"F2", "입금대기중"),            //무통장(가상계좌)주문 F1 -> F2 변경
    F3(3,"F3", "결제완료"),             //신용카드,간편결제,실시간계좌이체,휴대폰 주문 F1->F3 변경 : 무통장입금완료 F2->F3 변경
    F4(4,"F4", "결제실패"),             //주문생성중 오류 F1->F4 변경
    F8(5,"F8", "결제철회"),             //주문완료 후 고객/Admin에 의한 주문취소 F2->F8 변경, F3->F8 변경
    F9(6,"F9", "만료"),                 //무통장주문 입금만료기간 초과 F2->F9 변경
    ;

    private int code;
    private String codeName;
    private String name;

    PaymentStatus(int code,String codeName,String name){
        this.code = code;
        this.codeName = codeName;
        this.name = name;
    }

    public static PaymentStatus getPaymentType(int code){
        for(PaymentStatus paymentStatus : PaymentStatus.values()){
            if(paymentStatus.code == code){
                return paymentStatus;
            }
        }
        return PaymentStatus.NONE;
    }
    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCodeName() {
        return codeName;
    }
}