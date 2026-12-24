package com.wemakeprice.escrow.common.dto.notification;

/**
 * Message & Mail Constants
 */
public final class NotificationConstants {

    private NotificationConstants() {}

    /*************** Common Constants ***************/

    /** 서비스명 */
    public static final String SERVICE_ESCROW_API     = "escrow-api";
    public static final String SERVICE_ESCROW_MOBILE  = "escrow-mobile";
    public static final String SERVICE_ESCROW_WEB     = "escrow-web";

    /*************** Message Constants ***************/

    // 상품명 길이
    public static final int MESSAGE_PROD_NAME_LENGTH            = 20;   // 최대 20자리

    /** 발송구조 */
    public static final String SEND_FORMAT_NOW    = "NOW";    // 즉시
    public static final String SEND_FORMAT_RES    = "RES";    // 예약

    /** 채널구분( E :에스크로 기획팀 ) */
    public static final String MESSAGE_CHANNEL_E  = "E";      // 에스크로 푸시 "E"로 고정

    /** 푸시구분 ( 1: 정보성, 2: 광고성 ) */
    public static final Integer MESSAGE_PUSH_1    = 1;       // 에스크로 푸시 "1"로 고정
}
