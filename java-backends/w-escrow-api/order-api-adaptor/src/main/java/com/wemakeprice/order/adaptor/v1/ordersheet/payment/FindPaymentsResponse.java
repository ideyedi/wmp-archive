package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentMethodAdvantageNotice;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailablePaymentMethodList;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.PaymentParentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.AdditionalCardInstallmentMonth;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.policy.PaymentPolicyType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.refund.RefundBankCode;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class FindPaymentsResponse {

    /**
     * 결제수단
     */
    @Schema(description = "결제정책 구분", required = true)
    private final PaymentPolicyType paymentPolicyType;

    @Schema(description = "사용 가능한 결제수단 (모바일)", required = true)
    private final AvailablePaymentMethodList availablePaymentMethodList;

    @Schema(description = "결제수단 혜택", required = true)
    private final PaymentMethodAdvantageNotice paymentMethodAdvantageNotices;

    /**
     * 카드
     */
    @Schema(description = "카드할부 사용여부", required = true)
    public final boolean installment;

    @Schema(description = "무이자 지원여부", required = true)
    public final boolean freeInterest;

    @Schema(description = "포인트 사용여부", required = true)
    private final boolean canUsePoint; // 기존 필드명 : isPoint

    @Schema(description = "카드사별 할부기간 - key : methodCd", required = true)
    private final Map<String, AdditionalCardInstallmentMonth> additionalCardInstallmentMonthMap;

    /**
     * 환불/현금영수증
     */
    @Schema(description = "환불코드", required = true)
    private final List<RefundBankCode> refundBankCodes;

    @Schema(description = "환불이 가능한 결제수단 목록", required = true)
    private final List<String> parentMethodsForRefund;

    @Schema(description = "현금영수증이 필요한 결제수단 목록", required = true)
    private final List<String> parentMethodsForCashReceipt;

    /**
     * 위메프페이
     */
    @Schema(description = "사용중인 위메프페이 상점아이디", required = true)
    private final String wonderMid;

    @Schema(description = "결제수단 코드별 원더페이 코드 Map - key: methodCd, value: wonderCd", required = true)
    private final Map<String, String> methodCdWonderCdMap;

    @Schema(description = "위메프페이 사용여부", required = true)
    private final boolean useWPay;

    /**
     * 금액
     */
    @Schema(description = "비회원일 경우 최종결제금액 정책", required = true)
    private final Map<String, Integer> noMemberLimitPriceMap;

    /**
     * 프론트 노출
     */
    @Deprecated // TODO: 결제수단 노출방식 개선 이후 삭제, 프론트에서 더이상 사용하지 않음
    @Schema(description = "결제수단 노출 우선순위", required = true)
    private final List<ParentMethodCd> priorityPaymentMethods;

    @Schema(description = "결제수단 목록", required = true)
    private Map<String, PaymentParentMethod> paymentParentMethodMap;

    @Schema(description = "위메프페이를 통해 결제되는 결제수단", required = true)
    private final Map<String, Integer> wpayEasyPaymentMap;

    @Builder
    public FindPaymentsResponse(
        PaymentPolicyType paymentPolicyType,
        AvailablePaymentMethodList availablePaymentMethodList,
        PaymentMethodAdvantageNotice paymentMethodAdvantageNotices, boolean installment, boolean freeInterest,
        boolean canUsePoint,
        Map<String, AdditionalCardInstallmentMonth> additionalCardInstallmentMonthMap,
        List<RefundBankCode> refundBankCodes, List<String> parentMethodsForRefund,
        List<String> parentMethodsForCashReceipt, String wonderMid,
        Map<String, String> methodCdWonderCdMap, boolean useWPay,
        Map<String, Integer> noMemberLimitPriceMap,
        List<ParentMethodCd> priorityPaymentMethods,
        Map<String, PaymentParentMethod> paymentParentMethodMap,
        Map<String, Integer> wpayEasyPaymentMap) {
        this.paymentPolicyType = paymentPolicyType;
        this.availablePaymentMethodList = availablePaymentMethodList;
        this.paymentMethodAdvantageNotices = paymentMethodAdvantageNotices;
        this.installment = installment;
        this.freeInterest = freeInterest;
        this.canUsePoint = canUsePoint;
        this.additionalCardInstallmentMonthMap = additionalCardInstallmentMonthMap;
        this.refundBankCodes = refundBankCodes;
        this.parentMethodsForRefund = parentMethodsForRefund;
        this.parentMethodsForCashReceipt = parentMethodsForCashReceipt;
        this.wonderMid = wonderMid;
        this.methodCdWonderCdMap = methodCdWonderCdMap;
        this.useWPay = useWPay;
        this.noMemberLimitPriceMap = noMemberLimitPriceMap;
        this.priorityPaymentMethods = priorityPaymentMethods;
        this.paymentParentMethodMap = paymentParentMethodMap;
        this.wpayEasyPaymentMap = wpayEasyPaymentMap;
    }
}