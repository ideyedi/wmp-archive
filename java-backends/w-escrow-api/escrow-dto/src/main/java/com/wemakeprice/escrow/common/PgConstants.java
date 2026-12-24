package com.wemakeprice.escrow.common;

public final class PgConstants {
    /** COMMON **/
    public static final String PC = "P";
    public static final String MOBILE = "M";

    public static final String CARD = "CARD";
    public static final String VBANK = "VBANK";
    public static final String RBANK = "RBANK";
    public static final String PHONE = "PHONE";
    public static final String EASY = "EASY";
    public static final String ISP = "ISP";
    public static final String V3D = "V3D";
    public static final String ALL = "ALL";
    public static final String PART = "PART";
    public static final String BEFORE = "BEFORE";

    public static final String CURRENCY = "WON";
    public static final String CURRENCY_NUM = "410";
    public static final String CHARSET_UTF_8 = "UTF-8";
    public static final String CHARSET_EUC_KR = "EUC-KR";
    public static final String DATA_FORMAT = "JSON";
    public static final String ALL_WITHDRAW = "Cancel";

    /** INICIS **/
    public static final String INICIS_TEST_MID = "INIpayTest";
    public static final String INICIS_LANGUAGEVIEW = "ko";
    public static final String INICIS_PAYVIEWTYPE = "overlay";    //overlay, popup
    public static final String INICIS_VERSION = "1.0";
    public static final String INICIS_ISP = "onlyisp";
    public static final String INICIS_V3D = "onlyacard";
    public static final String INICIS_RBANK = "onlydbank";
    public static final String INICIS_HPP = "onlyhpp";
    public static final String INICIS_SITEID = "wmk";
    public static final String INICIS_SUB_IP = "203.0.113.3";
    public static final String INICIS_VBANK_TYPE = "formpay";
    public static final String INICIS_CRYPTO = "execure";
    public static final String INICIS_KEY_PASS = "1111";

    /** LGU **/
    public static final String LGU_TEST_MID = "L0000";
    public static final String LGU_TXNAME = "PaymentByKey";
    public static final String LGU_PROCESSTYPE = "TWOTR";
    public static final String LGU_VERSION = "JSP_Non-ActiveX_Standard";
    public static final String LGU_WINDOW_VER = "2.5";
    public static final String LGU_WINDOW_TYPE = "iframe";
    public static final String LGU_VBANK_TXNAME = "CyberAccount";
    public static final String LGU_VBANK_METHOD = "ASSIGN"; //ASSIGN:할당, CHANGE:변경
    public static final String LGU_CUSTOM_SKIN = "wemakeprice";
    public static final String LGU_PART_WITHDRAW = "PartialCancel";

    public static final String LGU_MOBILE_VERSION = "JSP_Non-ActiveX_SmartXPay";
    public static final String LGU_MOBILE_WINDOW_TYPE = "submit";
    public static final String LGU_MOBILE_CUSTOM_SKIN = "SMART_XPAY2";

    /** KCP **/
    public static final String KCP_STD = "std";
    public static final String KCP_HUB = "hub";
    public static final String KCP_TEST_MID_T = "T0000";
    public static final String KCP_TEST_MID_K = "K0000";
    public static final String KCP_REQ_TX = "pay";
    public static final String KCP_TAX_FLAG = "TG03";
    public static final String KCP_ENC_TYPE = "NO";
    public static final String KCP_SITE_MIDX = "PGNW";
    public static final String KCP_EXPIRY_YY = "79";
    public static final String KCP_EXPIRY_MM = "12";
    public static final String KCP_CHARSET = "1";   //0:EUC-KR, 1:UTF-8
    public static final String KCP_ALL_WITHDRAW = "STSC";
    public static final String KCP_PART_WITHDRAW = "STPC";
    public static final String KCP_NONTXDATA = "ordr_data";

    public static final String KCP_PAY_TRAN_CD = "00100000";
    public static final String KCP_WITHDRAW_TRAN_CD = "00200000";
    public static final String KCP_ISP_TX_TYPE = "11221000";
    public static final String KCP_V3D_TX_TYPE = "11321000";
    public static final String KCP_VBANK_TX_TYPE = "41100000";

    public static final String KCP_MOBILE_MEDIA_TYPE = "MC02";

    public static final boolean KCP_G_CONF_SERVER    = false;        //스마트폰 SOAP 통신 설정 (TEST: false, REAL: true)
    public static final String KCP_G_CONF_LOG_LEVEL = "3";
    public static final String KCP_G_CONF_GW_PORT   = "8090";        // 포트번호(변경불가)
    public static final int    KCP_G_CONF_TX_MODE   = 0;             // 변경불가
    public static final String KCP_MODULE_TYPE      = "01";          // 변경불가

    public static final String BILL_PG_MID = "INItestbil";
}
