package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
public class OrderSheetPaymentResponse {
    @ApiModelProperty(notes = "카드 할부 사용 여부", required = true)
    public boolean installment;

    @ApiModelProperty(notes = "무이자 지원여부", required = true)
    public boolean freeInterest;

    @ApiModelProperty(notes = "결제정책 구분", required = true)
    private PaymentPolicyType paymentPolicyType;

    @ApiModelProperty(notes = "무통장 결제수단 제외여부")
    private boolean excludeVBankPaymentMethod;  // 기존 필드명 : exceptVBankYn,  OrderSheetProductResponse.isExistsNpuRpuProd 이 true 이면 Y

    @ApiModelProperty(notes = "포인트사용여부", required = true)
    private boolean canUsePoint; // 기존 필드명 : isPoint

    @ApiModelProperty(notes = "사용 가능한 결제수단(모바일)", required = true)
    private AvailablePaymentMethodList availablePaymentMethodList;

    @ApiModelProperty(notes = "기본 결제 수단 ", required = true)
    private ParentMethodCd defaultPaymentMethod;

    @ApiModelProperty(notes = "결제 수단 노출 우선순위", required = true)
    private List<ParentMethodCd> priorityPaymentMethods;

    @ApiModelProperty(notes = "환불코드", required = true)
    private List<RefundBankCodeResponse> refundBankCodes;

    @ApiModelProperty(notes = "결제 수단 혜택", required = true)
    private PaymentMethodAdvantageNoticeResponse paymentMethodAdvantageNotices;

    @ApiModelProperty(notes = "카드사별 할부기간", required = true)
    private Map<String/* methodCd */, AdditionalCardInstallmentMonth> additionalCardInstallmentMonthMap;

    @ApiModelProperty(notes = "사용중인 위메프페이 상점 아이디", required = true)
    private String wonderMid;

    @ApiModelProperty(notes = "결제수단 코드별 원더페이 코드 Map - key: methodCd, value: wonderCd", required = true)
    private Map<String/* methodCd */, String /* wonderCd */> methodCdWonderCdMap;

    @ApiModelProperty(notes = "일반결제 탭 - 결제수단목록", required = true)
    private Map<String, PaymentParentMethod> paymentParentMethodMap;

    @ApiModelProperty(notes = "비회원일 경우 최종결제금액 정책", required = true)
    private Map<String, Integer> noMemberLimitPriceMap;

    @ApiModelProperty(notes = "할부 최저금액", required = true)
    private int installmentMinPrice;

    @ApiModelProperty(notes = "무이자 최저금액", required = true)
    private int interestFreeMinPrice;

    @ApiModelProperty(notes = "장바구니 할인(장바구니쿠폰/카드사할인) 적용 최소 가격", required = true)
    private int cartDiscountMinPrice;

    @ApiModelProperty(notes = "무통장/계좌이체 최소 결제액", required = true)
    private int vrBankMinPrice;

    @ApiModelProperty(notes = "카카오페이/삼성페이 최소 결제액", required = true)
    private int wkaoWspyMinPrice;

    @ApiModelProperty(notes = "위메프페이의 결제수단중 간편결제 하위로 이동할 결제수단 목록", required = true)
    private List<String> easyPaymentListForWPay;

    @ApiModelProperty(notes = "환불이 가능한 결제수단 목록", required = true)
    private List<String> parentMethodsForRefund;

    @ApiModelProperty(notes = "현금영수증이 필요한 결제수단 목록", required = true)
    private List<String> parentMethodsForCashReceipt;
}