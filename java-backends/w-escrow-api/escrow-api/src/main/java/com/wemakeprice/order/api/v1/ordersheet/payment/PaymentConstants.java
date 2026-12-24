package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.AdditionalCardInstallmentMonth;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentParentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;

import java.util.List;
import java.util.Map;

import static com.wemakeprice.order.api.v1.ordersheet.payment.PaymentConstants.PayMethod.*;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
public class PaymentConstants {
    private PaymentConstants() {}

    public static class PayMethod {
        private PayMethod() {}

        public static final String CARD = "CARD";
        public static final String V_BANK = "VBANK";
        public static final String R_BANK = "RBANK";
        public static final String KAKAO_PAY = "KAKAO";
        public static final String MOBILE = "PHONE";
        public static final String EASY_PAY = "EASY";
    }

    /**
     * 일반 결제 탭
     * 기본 결제 수단 : 신용카드  (저장된 결제수단이 있는 경우, 해당 결제수단이 디폴트가 됨)
     */
    public static final ParentMethodCd DEFAULT_PAYMENT_METHOD = ParentMethodCd.CARD;

    /**
     * 일반 결제 탭
     * 비노출 처리된 결제수단으로 인해, 저장/디폴트 결제수단을 노출할 수 없을 경우, 우선순위에 따라 디폴트 노출함
     * (신용카드>무통장입금>실시간>휴대폰결제>간편결제)
     */
    public static final List<ParentMethodCd> PRIORITY_PAYMENT_METHODS = ImmutableList.of(
        ParentMethodCd.CARD, ParentMethodCd.VBANK, ParentMethodCd.RBANK, ParentMethodCd.PHONE, ParentMethodCd.EASY);

    /**
     * 일반 결제 탭
     * 할부 정보
     */
    public static final Map<String, AdditionalCardInstallmentMonth> ADDITIONAL_CARD_INSTALLMENT_MONTH_MAP = ImmutableMap.<String, AdditionalCardInstallmentMonth>builder()
        .put("W160", AdditionalCardInstallmentMonth.of(0, new int[]{24}))  // 삼성카드 : 24개월
        .put("W170", AdditionalCardInstallmentMonth.of(0, new int[]{18}))      // 현대카드 : 18개월
        .put("W040", AdditionalCardInstallmentMonth.of(300000, new int[]{24}))  // BC카드 : 30만원 이상 24개월
        .put("W010", AdditionalCardInstallmentMonth.of(0, new int[]{18}))  // 국민카드 : 18개월
        .put("W050", AdditionalCardInstallmentMonth.of(0, new int[] {22, 23, 24})) // 하나카드 : 22,23,24개월
        .build();

    /**
     * 일반 결제 탭
     * 노출 버튼 제어
     * 카카오페이의 경우 AvailablePaymentMethodList.kakaoPay로 프론트에서 노출 제어
     */
    public static final Map<String, PaymentParentMethod> PAYMENT_PARENT_METHOD_MAP = ImmutableMap.<String, PaymentParentMethod>builder()
        .put(CARD, PaymentParentMethod.of(CARD, "신용카드", 1))
        .put(KAKAO_PAY, PaymentParentMethod.of(KAKAO_PAY, "카카오페이", 2))
        .put(V_BANK, PaymentParentMethod.of(V_BANK, "무통장입금", 3))
        .put(R_BANK, PaymentParentMethod.of(R_BANK, "실시간계좌이체", 4))
        .put(MOBILE, PaymentParentMethod.of(MOBILE, "휴대폰결제", 5))
        .put(EASY_PAY, PaymentParentMethod.of(EASY_PAY, "간편결제", 6))
        .build();

    /**
     * 비회원일 경우 최종결제금액 정책
     */
    public static final Map<String, Integer> NO_MEMBER_LIMIT_PRICE_MAP = ImmutableMap.<String, Integer>builder()
        .put(CARD, 500000)
        .put(V_BANK, 500000)
        .put(R_BANK, 1000000)
        .put(MOBILE, 300000)
        .put(EASY_PAY, 500000)
        .put(KAKAO_PAY, 500000)
        .build();

    /**
     *  할부 최저금액
     */
    public static final int INSTALLMENT_MIN_PRICE = 50000;
    /**
     * 무이자 최저금액
     */
    public static final int INTEREST_FREE_MIN_PRICE = 10000;

    /**
     * 장바구니 할인(장바구니쿠폰/카드사할인) 적용 최소 가격
     */
    public static final int CART_DISCOUNT_MIN_PRICE = 500;

    /**
     * 무통장/계좌이체 최소 결제액
     */
    public static final int VBANK_RBANK_MIN_PRICE = 200;
    /**
     * 카카오페이/삼성페이 최소 결제액
     */
    public static final int WKAO_WSPY_MIN_PRICE = 100;

    /**
     * 환불이 가능한 결제수단
     */
    public static final List<String> PARENT_METHODS_FOR_REFUND = ImmutableList.of(V_BANK, MOBILE);

    /**
     * 현금영수증이 필요한 결제수단
     */
    public static final List<String> PARENT_METHODS_FOR_CASH_RECEIPT = ImmutableList.of(V_BANK, R_BANK);
}
