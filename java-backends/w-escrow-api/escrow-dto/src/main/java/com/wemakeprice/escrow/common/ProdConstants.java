package com.wemakeprice.escrow.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Prod Constants
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProdConstants {

    /* 문화비 소득공제관련 도서상품 ISBN */
    public static final String ISBN = "ISBN";

    /* ISBN 유형 ISBN10 */
    public static final String ISBN_TYPE_10 = "ISBN10";

    /* ISBN 유형 ISBN13 */
    public static final String ISBN_TYPE_13 = "ISBN13";

    /* 상품 주문체크 유형 문화대상만 존재여부 */
    public static final String PROD_ORDER_CHECK_TYPE_ONLY_CULTURE = "culture_prod_only";

    /* 상품 주문체크 유형 문화대상포함 존재여부 */
    public static final String PROD_ORDER_CHECK_TYPE_WITH_CULTURE = "culture_prod_with";

    /* 판매유형 */
    // @deprecated - use MallType enum
    public static final String ORDER_PROD_MALL_TYPE_NOR = "NOR";    // 일반
    public static final String ORDER_PROD_MALL_TYPE_BIZ = "BIZ";    // 비즈물
    public static final String ORDER_PROD_MALL_TYPE_NPU = "NPU";    // 첫구매 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP1 = "RP1";    // 재구매 30일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP2 = "RP2";    // 재구매 60일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP3 = "RP3";    // 재구매 90일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP4 = "RP4";    // 재구매 180일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP5 = "RP5";    // 재구매 365일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP6 = "RP6";    // 재구매 7일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP7 = "RP7";    // 재구매 14일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_RP8 = "RP8";    // 재구매 21일 전용상품
    public static final String ORDER_PROD_MALL_TYPE_ICP = "ICP";    // 본인인증 상품

    /* 상품유형 */
    // @deprecated - use ProductType
    public static final String ORDER_PROD_PROD_TYPE_N   = "N";      // 새상품
    public static final String ORDER_PROD_PROD_TYPE_U   = "U";      // 중고
    public static final String ORDER_PROD_PROD_TYPE_R   = "R";      // 리퍼
    public static final String ORDER_PROD_PROD_TYPE_B   = "B";      // 반품(리세일)
    public static final String ORDER_PROD_PROD_TYPE_O   = "O";      // 주문제작
    public static final String ORDER_PROD_PROD_TYPE_E   = "E";      // E티켓
    public static final String ORDER_PROD_PROD_TYPE_L   = "L";      // 지역상품
    public static final String ORDER_PROD_PROD_TYPE_M   = "M";      // 마트상품

    /* 거래유형 */
    // deprecated - use TransType
    public static final String ORDER_PROD_TRANS_TYPE_C  = "C";      // 위탁
    public static final String ORDER_PROD_TRANS_TYPE_D  = "D";      // 직매입

    /* 배송비 정책 */
    public static final String ORDER_PROD_SHIP_POLICY_NOSHIP = "noship"; // 배송없음

    /* e티켓 구매제한 건수 */
    public static final int E_TICKET_PROD_PURCHASE_LIMIT_COUNT = 30;

    /* 배송가능지역 */
    public static final String ORDER_PROD_SHIP_TYPE_WHOLE = "WHOLE";    // 전국
    public static final String ORDER_PROD_SHIP_TYPE_NO_MOUNTAIN_ISLAND = "NO_MOUNTAIN_ISLAND";    // 도서산간제외

    /* 티켓 연동유형 */
    // deprecated - use TicketLinkType enum
    public static final String ORDER_PROD_TICKET_LINK_TYPE_INTERNAL = "INTERNAL";   // 티켓유형(내부티켓)
    public static final String ORDER_PROD_TICKET_LINK_TYPE_PARTNER = "PARTNER";     // 티켓유형(외부티켓)
    public static final String ORDER_PROD_TICKET_LINK_TYPE_DIRECT = "DIRECT";       // 티켓유형(직접연동)
    public static final String ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL = "EXTERNAL";   // 티켓유형(외부연동)

    /* 티켓 유효기간 */
    // deprecated = use TicketValidPeriodType enum
    public static final String ORDER_PROD_TICKET_VALID_PERIOD_PERIOD = "PERIOD";    // 티켓유효기간(기간)
    public static final String ORDER_PROD_TICKET_VALID_PERIOD_DATE = "DATE";        // 티켓유효기간(구매일)
}
