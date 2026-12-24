package com.wemakeprice.escrow.common.dto.response;

/**
 * Created by hoons on 2017. 3. 7..
 */
public enum ApiName {

    /** Front API **/
    ALL_CATEGORY("groupCategory/getAllGroupCategoryInfo"),
    ORDER_BANNER_TOSS("/order/banner/toss-line"),

    /** 장바구니-옵션수정조회 Json**/
    ESCROW_SELECT_CART_JSON_OPTION("cart/selectJsonOption"),
    /** 장바구니-로그인사용자 장바구니정보 조회(장바구니번호,sessionId,장바구니상품갯수)**/

    /** 회원 API 시작 2000번대 사용 **/
    /** 회원상세조회 **/
    FIND_USER_DETAIL("find/user/detail"),
    NEW_FIND_USER_DETAIL("common/find/getUserDetailByMid"),
    /** 회원배송지 CUD **/
    USER_SHIP_ADDRESS_CUD("common/shipAddress"),
    /** 회원 패스워드 확인 **/
    USER_PASSWORD_VALID("common/password/checkValidPassword"),
    /** 핸드폰 인증(포인트사용 인증, 첫구매SMS 인증) **/
    SEND_SMSCERT_CODE("common/smsCert/sendSmsCertCode"),
    USER_BY_MID("/common/find/getUserByMid"),
    /** 비회원 가입  */
    ADD_NONUSER("/order/addNonuser"),
    /** 신규 포인트 인증 - 시간검증   */
    POINT_CERTIFICATION("/common/smsCert/verifySuccessTokenByEscrow"),

    /** 본인 인증 후 User 정보 **/
    CERT_USER("escrow/authentication/getUser"),
    /** 본인 인증 업데이트 **/
    CERT_UPDATE("escrow/authentication/result/firstBuyingCase"),
    /** 본인 인증 검증 **/
    CERTIFICATE("escrow/authentication/verifySuccessToken"),
    /** 배송지등록 **/
    COMMON_USER_ADDRESS("common/userAddress"),
    /** 회원상세조회(Master DB) **/
    ORDER_FIND_USER_DETAIL("common/find/getUserDetailByMidForOrder"),
    /** 개인통관고유부호 업데이트* */
    MODIFY_PERSONAL_OVERSEA_NO("modify/personalOverseaNo"),
    /** 환불계좌 정보 및 환불 수단 정보 조회 */
    MODIFY_ACCOUNT_AND_REFUND_TYPE("common/accountAndRefundType/addOrModify"),

    /** user-api) 회원정보 통합버전 **/
    FIND_USER_DETAIL_V2("common/find/user/detail"),
    /** user-api) 배송목록 V2 **/
    USER_SHIP_ADDRESSES_LIST_V2("common/ship/addresses"),

    /** 회원 API 시작 2000번대 종료 **/

    /** 쿠폰 URL 3000번대 사용 시작 **/
    //첫구매,재구매 상품 유효성 체크
    ESCROW_ORDER_PROD_BUY_DATE_CHECK("/getUserBuyDateCheckForOrder"),
    /** 쿠폰 URL 3800번대 사용 종료 **/

    /** 프론트 파트너 API 3900번대 시작 **/
    //직접방문쿠폰 노출 여부
    FRONT_PARTNER_DIRECT_VISIT_COUPON_APPLY_YN("affiliate/getDVApplyYn"),
    /** 프론트 파트너 API 3900번대 종료 **/

    /** //주문완료 4000번대 사용 **/

    ORDER_PROCESSING("orderProcessing/approval"),
    ORDER_MOBILE_PROCESSING("orderProcessing/mobileApproval"),
    VBANK_PROCESS("vbankCertify"),
    BILL_APPROVAL("billApproval"),

    /** PG 분배 정책을 가져온다(by PaymentOrder) */
    PG_DIVISION_POLICY("order/policy/getPgDivisionPolicy"),
    /** 포인트 사용 횟수로 SMS인증필요 여부 */
    NEED_POINT_SMS_AUTHENETICATION("/serviceSupport/getIsNeedSmsAuthentication"),

    /* 2021.09.06 fdeal-api -> coupon-api로 이관 */
    /** 상품번호로 제외수수료 적용 및 딜번호 조회 **/
//    FDEAL_API_EXCEPT_COMMISSION_BY_PROD_NO(5001, "benefit/coupon/getProdInfoExceptCommission"),
    COUPON_API_EXCEPT_COMMISSION_BY_PROD_NO("escrow/coupon/getProdInfoExceptCommission"),
    /** 상품번호로 상품정보 및 딜번호 조회 **/
//    FDEAL_API_DEAL_NO_BY_PROD_NO(5002, "benefit/coupon/getProdInfoForCouponOrder"),
    COUPON_API_DEAL_NO_BY_PROD_NO("escrow/coupon/getProdInfoForCouponOrder"),
    /** 상품번호로 상품정보 조회 */
//    FDEAL_API_PROD_INFO_BY_PROD_NO(5010, "benefit/discount/getProdInfoList"),
    COUPON_API_PROD_INFO_BY_PROD_NO("api/v1/discount/getProdInfoList"),
    /* 021.09.06 fdeal-api -> coupon-api로 이관 */


    /** fdeal-api) 주문대상 상품 조회 V2 **/
    PROD_OPTION_ALL_NEW("order/prod/optionAll"),        // 선택형 전체옵션
    PROD_OPTION_EXCEPT_NEW("order/prod/optionExcept"),  // 선택형 옵션제외
    PROD_OPTION_SELECT_NEW("order/prod/optionSelect"),  // 선택형 일부옵션
    GET_CATEGORIES_BY_PROD_NO_LIST("order/prod/category?prodNoList={prodNoList}"),  // 카테고리 조회 by productIds

    /** 결제정책 **/
    ORDER_PAYMENT_SETTING("order/orderPaymentSetting"),
    DEAL_API_ORDER_PROD_STOCK("product/linkage/setProdSalesCount"),

    /** 파트너 New) front-partner-api 연동 **/
    GET_PARTNER_INFO("partner/mypage/getPartnerInfo"),

    /** 제휴채널 **/
    GET_AFFILIATE_CHANNEL_INFO("affiliate/getChannelInfo"),

    /** 판매업체 선물하기 사용여부 조회 **/
    GET_SELLER_GIFT_ORDER_YN("/external/seller/gift-order-yn"),

    /** 배송가능일 조회 **/
    GET_SHIP_DELIVERY_AVAILABLE_DATE("ship/getDeliveryAvailableDate"),

    /** PG 취소요청 **/
    PG_PAYMENT_WITHDRAW("/withdraw"),

    /** 주문개발팀API **/
    USER_TOTAL_SUMMARY_INFO("/mypage/getUserTotalSummaryInfo"),

    /** 문자(SMS, LMS)발송 */
    SEND_MESSAGE("message/send"),
    /** 메일 발송 */
    SEND_MAIL("mail/send"),
    /** 푸시 발송 */
    SEND_PUSH("message/push/send"),

    /** IOS 심사버전관리 */
    APP_EXAMINATION("app/getAppExamination"),

    /** 환불계좌조화(payment-api) **/
    CHECK_BANK_ACCOUNT("getValidBankAccountPost"),

    /** 주소지역유형 조회 **/
    CHECK_SHIP_AREA_TYPE("v1.0/address/remote/type"),

    /** Analytics MKT **/
    COOKIE_OVEN("/advertisement/{0}/purchase"),

    /** Mars Client **/
    CART_RECOMMENDS("/cart/recommends"),

    /** Ticket Service **/
    TICKET_ISSUE("/ticket/issue"),

    /** Friend Recommend Service **/
    FRIEND_RECOMMEND_ORDER("/friendrecommend/expected/point/accumulation"),
    FRIEND_RECOMMEND_RECEIVE_POLICY("/friendrecommend/receive/policy")
    ;

    private final String path;

    ApiName(String path){
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
