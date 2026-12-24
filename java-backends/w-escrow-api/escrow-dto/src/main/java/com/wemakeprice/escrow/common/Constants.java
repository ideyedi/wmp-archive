package com.wemakeprice.escrow.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Created by escrow on 2017. 1. 31..
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {

    // @deprecated - use Delimiter enum
    public static final String SPACE = " ";
    public static final String COMMNA = ",";
    public static final String EMPTY_STRING = "";
    public static final String UNDERLINE = "_";
    public static final String QUESTION = "?";
    public static final String SLASH = "/";

    public static final String CONDITION_TYPE_A = "A";
    public static final String CONDITION_TYPE_B = "B";
    public static final String CONDITION_TYPE_C = "C";
    public static final String CONDITION_TYPE_D = "allD";

    public static final String Y = "Y";
    public static final String N = "N";
    public static final String P = "P";
    public static final String O = "O";
    public static final String D = "D";
    public static final String RESULT_MSG_SUCCESS = "SUCCESS";
    public static final String RESULT_MSG_FAIL = "FAIL";
    public static final int RESULT_CODE_SUCCESS = 200;
    public static final String PG_RESULT_CODE_SUCCESS = "0000";

    /**
     * ADMIN 사용 Constant
     **/
    public static final String ADMIN_PG_DIVISION_PLATFORM_MOBILE = "모바일";

    // 장바구니 상수선언
    public static final String CART_SELECTION_Y = "Y";
    public static final String CART_SELECTION_N = "N";
    public static final String SHIP_BUNDLE_KIND = "BND";
    public static final int CART_SESSION_ID_LENGTH = 32;

    // Url connection
    public static final String URL_BASIC = "http://";
    public static final String URL_HTTPS = "https://";

    // 장바구니 메세지
    public static final String CART_SAVE = "장바구니 저장중 오류가 발생하였습니다.";

    //상품 상수선언
    public static final String PROD_OPT_USE_Y = "Y";
    public static final String PROD_OPT_USE_N = "N";
    public static final String PROD_TXT_Y = "Y";                //텍스트옵션 사용
    public static final int PROD_OPT_DEPTH_0 = 0;
    public static final int PROD_OPT_DEPTH_1 = 1;
    public static final int PROD_OPT_DEPTH_2 = 2;
    public static final int PROD_TXT_DEPTH_1 = 1;
    public static final int PROD_TXT_DEPTH_2 = 2;

    public static final String PROD_DISP_YN_Y = "Y";            //상품 노출여부 : 노출
    public static final String PROD_DISP_YN_D = "D";            //상품 노출여부 : 비노출-상세접근만가능
    public static final String PROD_DISP_YN_N = "N";            //상품 노출여부 : 비노출-상세접근불가

    public static final String PROD_DIFF_Y = "Y";               //배송비 수량별 차등부과 여부
    public static final String PROD_SHIP_METHOD_OA = "OA";      //배송방법(해외구매대행) (2017.11.24 상품배송방법 변경으로 미사용처리 삭제예정)
    public static final String PROD_SHIP_METHOD_OP = "OP";      //배송방법(해외구매대행-택배배송)
    public static final String PROD_SHIP_METHOD_OD = "OD";      //배송방법(해외구매대행-직접배송)
    public static final String PROD_SHIP_METHOD_KP = "KP";      //배송방법(택배배송)
    public static final String PROD_SHIP_METHOD_KD = "KD";      //배송방법(직접배송)
    public static final String PROD_SHIP_METHOD_TI = "TI";      //e-Ticket발급
    public static final String PROD_SHIP_METHOD_LT = "LT";      //지역상품 Ticket발급
    public static final String PROD_SHIP_METHOD_NN = "NN";      //배송없음
    public static final String PROD_BASKET_LIMIT_Y = "Y";       //장바구니 담기 제한 (Y:제한설정)
    public static final String PROD_BASKET_LIMIT_N = "N";       //장바구니 담기 제한 (N:제한없음)
    public static final String PROD_PURCHASE_LIMIT_Y = "Y";     // 구매제한 (Y:구매제한사용)

    public static final String PROD_PREPAYMENT_Y = "Y";         //선결제여부(선불)
    public static final String PROD_COMMISSION_TYPE_FR = "FR";       //정률
    public static final String PROD_COMMISSION_TYPE_FA = "FA";       //정액
    public static final String PROD_AFFI_PURCHASELIMIT_Y = "Y";      //제휴진입 구매제한 (Y:제한설정)

    public static final String PROD_ADULT_IMAGE_PC = "//internal.example.com/images/resources_v2/front/common/adult_30.png";        //PC 19금 이미지 URL
    public static final String PROD_ADULT_IMAGE_MOBILE = "//internal.example.com/images/resources_v2/mobile/common/img_prd_adult_120.png";    //모바일 19금 이미지 URL

    public static final String OPTION_SALE_STATUS_A = "A";      //옵션판매상태 : 판매중
    public static final String OPTION_SALE_STATUS_S = "S";      //옵션판매상태 : 품절
    public static final String OPTION_DISP_YN_N = "N";            //옵션 노출여부 : 비노출

    //회원상태
    public static final String USER_STATUS_Y = "Y";             //비회원
    public static final int USER_CLASSIFY_10 = 10;     //개인회원
    public static final int USER_TYPE_3 = 3;           //업체.셀러
    public static final int USER_TYPE_6 = 6;           //비회원

    public static final int USER_RESTRICT_PURCHASE = 2; //블랙컨슈머 - 구매제한

    //쿠폰,즉시할인
    public static final String COUPON_DISCOUNT_TYPE_PRICE = "PRICE";            //할인방법 : 정액
    public static final String COUPON_DISCOUNT_TYPE_RATE = "RATE";              //할인방법 : 정률
    public static final String COUPON_TYPE_PROD = "PROD";           //쿠폰할인종류 : 상품, 즉시할인 : 상품
    public static final String COUPON_TYPE_SHIP = "SHIP";           //쿠폰할인종류 : 배송
    public static final String COUPON_TYPE_CART = "CART";           //쿠폰할인종류 : 장바구니
    public static final String COUPON_TYPE_AFFI = "AFFI";           //즉시할인 : 제휴
    public static final String COUPON_TYPE_CARD = "CARD";           //즉시할인 : 카드
    public static final String COUPON_APPLY_TYPE_BASIC = "BASIC";   //쿠폰할인적용방식 : 기본할인
    public static final String COUPON_APPLY_TYPE_ADD = "ADD";       //쿠폰할인적용방식 : 추가할인
    public static final String COUPON_BUNDLE_KIND_BND = "BND";
    public static final String COUPON_BUNDLE_KIND_PRD = "PRD";
    public static final String COUPON_SRCH_TYPE_NOTCART = "NOTCART";
    public static final String COUPON_SRCH_TYPE_CART = "CART";
    public static final String COUPON_SHIP_TYPE_FREE = "FREE";
    public static final String COUPON_SHIP_TYPE_COND = "COND";
    public static final String COUPON_SHIP_TYPE_FIXED = "FIXED";
    public static final String DIRECT_SRCH_TYPE_CARD = "CARD";          //카드사즉시할인 대상
    public static final String DIRECT_SRCH_TYPE_NOCARD = "NOCARD";      //카드사즉시할인 제외 대상
    public static final String COUPON_SHIP_TITLE_PRD = "배송비";
    public static final String COUPON_SHIP_TITLE_BND = "묶음배송비";
    public static final String COUPON_DISCOUNT_PROVIDER_PARTNER = "PARTNER";
    /**
     * Coupon NPU/RPU 구매이력 체크 오류코드
     */
    // @deprecate - use CouponPurchaseErrorType enum
    public static final String COUPON_NPU_RPU_SUCCESS_CODE = "0000"; // 정상
    public static final String COUPON_NPU_RPU_ERROR_CODE_6602 = "6602"; // NPU 구매이력이 있는경우
    public static final String COUPON_NPU_RPU_ERROR_CODE_6603 = "6603"; // NPU 재가입후 6개월 경과하지 않은경우
    public static final String COUPON_NPU_RPU_ERROR_CODE_6604 = "6604"; // RPU 구매이력이 없는경우
    public static final String COUPON_NPU_RPU_ERROR_CODE_6605 = "6605"; // RPU 비구매 기간동안 구매이력이 있는경우

    public static final int CART_DISCOUNT_APPLY_PRICE = 500;        // 장바구니 할인(장바구니쿠폰/카드사할인) 적용 최소 가격

    // Order
    // @deprecated - use OrderDiscountType enum
    public static final String CARD_DISCOUNT = "card_discount";
    public static final String CART_COUPON = "cart_coupon";
    public static final String SHIP_DISCOUNT = "ship_discount";
    public static final String SHIP_COUPON = "ship_coupon";
    public static final String COUPON = "coupon";
    public static final String DISCOUNT = "discount";
    public static final String PROD_DISCOUNT = "prod_discount";
    public static final String PROD_COUPON = "prod_coupon";
    public static final String AFFI_DISCOUNT = "affi_discount";
    public static final String WDS = "WDS";

    public static final String POINT_ADAPTER_USE = "";
    public static final String POINT_ADAPTER_CANCEL = "배송 2.0 포인트 취소";
    public static final String D1 = "D1";   // 주문확인전(결제완료)
    public static final String D2 = "D2";   // 주문확인(상품준비중)
    public static final String NONE = "none";
    public static final String BATCH = "batch";
    public static final String STOCK_STATUS_S0 = "S0";      //재고 가차감
    public static final String STOCK_STATUS_S3 = "S3";      //재고 구매완료
    public static final String STOCK_STATUS_S7 = "S7";      //무통장입금취소(고객,어드민)
    public static final String STOCK_STATUS_S8 = "S8";      //재고 구매실패(무통장입금만료)
    public static final String STOCK_STATUS_S9 = "S9";      //재고 구매실패(PG/정합성 등)

    public static final String CASH_RECEIPT_TYPE_M = "M";        //현금영수증 휴대폰
    public static final String CASH_RECEIPT_TYPE_C = "C";        //현금영수증 카드번호
    public static final String CASH_RECEIPT_TYPE_P = "P";        //현금영수증 주민등록번호 (현재 미사용)
    public static final String CASH_RECEIPT_TYPE_V = "V";        //현금영수증 사업자번호
    public static final String PAYMENT_POLICY_PLATFORM_PC = "PC";           //결제정책 PC
    public static final String PAYMENT_POLICY_PLATFORM_MOBILE = ADMIN_PG_DIVISION_PLATFORM_MOBILE;   //결제정책 모바일

    public static final String DEVICE_TYPE_PC = "P";          //PC
    public static final String DEVICE_TYPE_MOBILE = "M";      //MOBILE
    public static final String ORDER_BANNER_EVENT_LINK = "P";   //링크타입: 이벤트
    public static final String ORDER_BANNER_URL_LINK = "U";     //링크타입: URL
    public static final String ORDER_BANNER_NO_LINK = "N";      //링크타입:없음

    //현금 영수증
    public static final String ISSUE_TYPE_LGU = "L";
    public static final String ISSUE_TYPE_SETTLEBANK = "S";

    //환불수단
    public static final String REFUND_TYPE_ACCOUNT = "ACCOUNT";
    public static final String REFUND_TYPE_POINT = "POINT";

    //number
    public static final int ZERO = 0;
    public static final int ONE = 1;
    public static final int TWO = 2;

    //setting
    public static final String JSON = "JSON";
    public static final String UTF8 = "UTF-8";

    // profiles
    public static final String PROFILES_STG = "stg";
    public static final String PROFILES_PROD = "prod";

    // VBANK Manage Status
    public static final String PAY_VBANK_PROCESS_STATUS_READY = "R";
    public static final String PAY_VBANK_PROCESS_STATUS_SUCESS = "S";
    public static final String PAY_VBANK_PROCESS_STATUS_CANCEL = "C";
    public static final String PAY_VBANK_PROCESS_STATUS_FAIL = "F";

    // PaymentVbankManage request type
    public static final String PAYMENT_TYPE_COMPLETE = "complete";
    public static final String PAYMENT_TYPE_CANCEL = "cancel";

    public static final String ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE = "VBankComplete";
    public static final String ORD_PAY_PROCESS_TYPE_VBANKCANCEL = "VBankCancel";

    //쿠폰/즉시할인 할인금액 분배
    public static final String WMP_RATE = "WMP_RATE";
    public static final String SELLER_RATE = "SELLER_RATE";
    public static final String CARD_RATE = "CARD_RATE";

    public static final String KOR = "KOR";
    public static final String ENG = "ENG";
    public static final String NUM = "NUM";
    public static final String SPC_1 = "SPC_1";
    public static final String SPC_2 = "SPC_2";
    public static final String SPC_3 = "SPC_3";

    // 한글
    public static final String KOR_FORMAT = "ㄱ-ㅎㅏ-ㅣ가-힣";
    public static final String KOR_PATTERN = "^[ㄱ-ㅎㅏ-ㅣ가-힣]*$";

    // 영문
    public static final String ENG_FORMAT = "a-zA-Z";
    public static final String ENG_PATTERN = "^[a-zA-Z]*$";

    // 숫자
    public static final String NUM_FORMAT = "0-9";
    public static final String NUM_PATTERN = "^[0-9]*$";

    // 특수문자[/ & ']
    public static final String SPC_1_FORMAT = "\\/\\&\\'";
    public static final String SPC_1_PATTERN = "^[\\/\\&\\']*$";

    // 특수문자[- _ / ? ! ~ ( ) & % [ ] + ! * - , . ·]
    public static final String SPC_2_FORMAT = "-_/!~&%,·\\.\\?\\(\\)\\[\\]\\+\\*";
    public static final String SPC_2_PATTERN = "^[-_/!~&%,·\\.\\?\\(\\)\\[\\]\\+\\*]*$";

    // 특수문자[~ ! @ # $ % ^ & * \ " ' + = ` | ( ) [ ] : ; - _ ※ ☆ ★ ○ ● ◎ △ ▲ ▽ ▼ → ← ↑ ↓ ↔ ◁ ◀ ▷ ▶ ♡ ♥ ? / , ·]
    public static final String SPC_3_FORMAT = " ~!@#%&\\\\\\\"`\\'=:;\\-_※☆★○●◎△▲▽▼→←↑↓↔◁◀▷▶♡♥,·₩￦\\.\\+\\*\\?\\^\\$\\<\\>\\[\\]\\{\\}\\(\\)\\|\\/";
    public static final String SPC_3_PATTERN = "^[~!@#%&\\\\\\\"`\\'=:;\\-_※☆★○●◎△▲▽▼→←↑↓↔◁◀▷▶♡♥,·₩￦\\.\\+\\*\\?\\^\\$\\<\\>\\[\\]\\{\\}\\(\\)\\|\\/]*$";

    // [ESCROW-778] 배송지 상세주소 입력가능문자 체크 제거 (운영 중 이슈 발생 시, 입력불가문자를 추가할 예정)
    public static final String LIMIT_SPC = "";
    public static final String LIMIT_SPC_PATTERN = ".*[" + LIMIT_SPC + "].*";

    // 주문시간 설정(60분)
    public static final int CART_PATH_SEED_INTERVAL_MINUTE = -60;

    // Marketing Script 추가 시 추가
    public static final String FACEBOOK = "facebook";

    // 무통장 입금확인 대기상태 존재할경우
    public static final String RESULT_MSG_VBANK_COMPLETE_READY = "VBANK_COMPLETE_READY";
    // 무통장 입금확인 대기상태 존재하여 입금확인 처리된 경우
    public static final String RESULT_MSG_VBANK_COMPLETE_SUCCESS = "VBANK_COMPLETE_SUCCESS";
    // 무통장 결제상태 주문취소
    public static final String RESULT_MSG_VBANK_STATUS_CANCEL = "VBANK_STATUS_CANCEL";
    // 무통장 결제상태 입금만료
    public static final String RESULT_MSG_VBANK_STATUS_EXPIRED = "VBANK_STATUS_EXPIRED";

    // 원더페이코드
    public static final String WDPY = "WDPY";
    // claim 배치 chgID
    public static final String CLAIM_BATCH = "claim_batch";
    /* 주문 유형 */
    public static final String ORDER_TYPE_NORMAL = "NORMAL"; // 일반
    public static final String ORDER_TYPE_MART = "MART";     // 마트

    /* 배송상태 상태값 추가 */
    public static final String SHIP_STATUS_NN = "NN";   // 대기
    public static final String SHIP_STATUS_N1 = "N1";   // 공동구매 진행중
    public static final String SHIP_STATUS_N2 = "N2";   // 공동구매 성공
    public static final String SHIP_STATUS_D1 = "D1";   // 주문확인전(결제완료)
    public static final String SHIP_STATUS_D2 = "D2";   // 주문확인(상품준비중)
    public static final String SHIP_STATUS_D3 = "D3";   // 배송중
    public static final String SHIP_STATUS_D4 = "D4";   // 배송완료

    /* purchase.AppNm */
    public static final String ORDER_SHROT_APP_NM_WMP = "WMP";

    /* LogInfo */
    public static final boolean LOG_PRINT_ERR = true;

    /* 위메프 주소 정보 */
    public static final String WMP_COMPANY_ADDR1 = "서울특별시 강남구 삼성동 168-6";
    public static final String WMP_COMPANY_ADDR2 = "위메프 빌딩";
    public static final String WMP_COMPANY_ROADADDR1 = "서울특별시 강남구 영동대로 502 (삼성동)";
    public static final String WMP_COMPANY_ROADADDR2 = "위메프 빌딩";
    public static final String WMP_COMPANY_ZIPCODE = "06173";

    /* 마이페이지 등록자ID(현재 티켓 주문정보 등록시 사용) */
    public static final String REG_ID_MYPAGE = "mypage";

    /* 최근 배송메세지(직접입력) 코드 **/
    public static final String DIRECT_SHIP_MESSAGE_CD = "SHIP00";

    /* 무이자 지원여부(1:지원,0:미지원) **/
    public static final String FREE_INTEREST_USE = "1";
    public static final String FREE_INTEREST_NO_USE = "0";

    /* 배송 지역 유형 */
    public static final String SHIP_AREA_TYPE_NORMAL = "NORMAL";    // 일반
    public static final String SHIP_AREA_TYPE_JEJU = "JEJU";      // 제주
    public static final String SHIP_AREA_TYPE_REMOTE = "REMOTE";    // 도서산간

    /* 배송 지역 유형 응답코드 */
    public static final String RESPONSE_STATUS_A000 = "A000";    // 정상
    public static final String RESPONSE_STATUS_A001 = "A001";    // 결과없음

    /* 신우편번호 길이(도서산간 구우편번호 제한시 사용) */
    public static final int ZIPCODE_LENGTH = 5;

    /* 지역상품 데이터적재시 일괄 수량 1개로 고정시 사용 */
    public static final int LOCAL_PROD_QTY = 1;

    /* 지역상품 분리된 데이터 중복키 제외 키 */
    public static final String EXCEPT_DUP_KEY_OPT_STOCK_BUY_NO = "OPT_STOCK_BUY_NO";   // 옵션List - 구매재고번호 기준(By BundleList)

    /* 상품정보 배송정보 배송방법-택배배송 택배사코드 */
    public static final String PARCEL_COMPANY_CD_D044 = "D044"; // LG전자 물류

    public static boolean isTrue(String flag) {
        return Constants.Y.equals(flag);
    }

    public static boolean isFalse(String flag) {
        return !isTrue(flag);
    }

    public static String toYN(boolean bool) {
        return bool ? Y : N;
    }
}
