package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.google.common.collect.ImmutableList;

import java.util.List;

import static com.wemakeprice.order.api.v1.ordersheet.payment.WpayConstants.PayMethod.*;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
public class WpayConstants {
    private WpayConstants() {}

    public static class PayMethod {
        private PayMethod() {}

        public static final String TOSS = "TOSS";
        public static final String CHAI = "CHAI";
        public static final String ZERO_PAY = "ZERO";
        public static final String KAKAO_PAY = "KKAO";
        public static final String NAVER_PAY = "NPAY";
    }

    /**
     *
     */
    public static final String WMP_APP_IOS_MIN_VERSION_FOR_ZERO_PAY = "5.42.0";

    /**
     * 위메프페이의 결제수단중 간편결제 하위로 이동할 결제수단 목록
     */
    public static final List<String> WPAY_EASY_PAY_METHOD_LIST = ImmutableList.of(NAVER_PAY, KAKAO_PAY, CHAI, TOSS, ZERO_PAY);
}
