package com.wemakeprice.order.api.v1.ordersheet.payment;

import static com.wemakeprice.escrow.common.Constants.FREE_INTEREST_USE;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50307;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.common.CommonMngCodeService;
import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.api.service.order.PaymentAdvantageService;
import com.wemakeprice.escrow.api.service.order.SlaveMasterService;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayAffiliateCard;
import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.FindPaymentsRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.FindPaymentsResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentAdvantage;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage.PaymentMethodAdvantageNotice;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailablePaymentMethodList;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.policy.PaymentPolicyType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.refund.RefundBankCode;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import com.wemakeprice.order.api.v1.ordersheet.payment.advantage.PaymentAdvantageConverter;
import com.wemakeprice.order.api.v1.ordersheet.payment.advantage.PaymentAdvantageCreator;
import com.wemakeprice.order.api.v1.ordersheet.payment.method.AvailablePaymentMethodsCreator;
import com.wemakeprice.order.api.v1.ordersheet.payment.method.card.AdditionalCardInstallmentMonthPolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.CashReceiptParentMethodDisplayPolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.NoMemberLimitPricePolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.ParentMethodDisplayPolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.PriorityParentMethodDisplayPolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.RefundParentMethodDisplayPolicy;
import com.wemakeprice.order.api.v1.ordersheet.payment.policy.WPayEasyPaymentMethodDisplayPolicy;
import com.wemakeprice.order.api.v1.ordersheet.user.OrderSheetPointDisplayDecider;
import com.wemakeprice.order.util.BooleanUtil;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetPaymentService {

    private final OrderPolicyService orderPolicyService;
    private final CommonMngCodeService commonMngCodeService;
    private final SlaveMasterService slaveMasterService;
    private final PaymentAdvantageService paymentAdvantageService;
    private final OrderSheetAppService orderSheetAppService;
    private final OrderSheetWPayService orderSheetWPayService;

    private final AvailablePaymentMethodsCreator availablePaymentMethodsCreator;
    private final PaymentAdvantageCreator paymentAdvantageCreator;
    private final PaymentAdvantageConverter paymentAdvantageConverter;

    private final OrderSheetPointDisplayDecider orderSheetPointDisplayDecider;
    private final OrderSheetPointDecider orderSheetPointDecider;

    public FindPaymentsResponse findPayments(FindPaymentsRequest request, AppInfo appInfo) throws Exception {
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = this.getPaymentPolicyApplyMethod(request, appInfo);

        // 결제정책 구분
        PaymentPolicyType paymentPolicyType = PaymentPolicyType.findByCode(paymentPolicyApplyMethod.getPpolicyType());

        // 위메프페이 사용여부
        boolean useWPay = orderSheetWPayService.useWPay(appInfo, request.getMid(), request.getUserClassifyType(), paymentPolicyApplyMethod.getPaymentMethod());

        // 사용가능한 결제수단 조회
        AvailablePaymentMethodList availablePaymentMethodList = availablePaymentMethodsCreator.fromAvailablePaymentMethodList(paymentPolicyApplyMethod.getPaymentMethod(), useWPay);

        // 결제수단별 혜택정보 조회
        PaymentMethodAdvantageNotice paymentMethodAdvantageNotices = this.getPaymentMethodAdvantageNotices(request.getPlatform());

        // 카드 할부 사용 여부 조회
        boolean installment = BooleanUtil.convertFromDBCode(paymentPolicyApplyMethod.getIsInstallment());

        // 무이자 지원여부 조회
        boolean freeInterest = BooleanUtil.convertFromDBCode(paymentPolicyApplyMethod.getIsFreeInterest());

        // 포인트 사용여부 조회
        boolean isDisplayPoint = orderSheetPointDisplayDecider.isDisplayPoint();
        boolean canUsePoint = orderSheetPointDecider.decideCanUsePoint(isDisplayPoint, request.getMid(), paymentPolicyApplyMethod.getIsPoint());

        // 환불은행코드 조회
        List<RefundBankCode> refundBankCodes = this.getRefundBankCodes();

        // 위메프페이 토큰 조회하기위해 위메프페이용 mid 조회
        String wonderMid = orderSheetWPayService.findWonderMid(request, appInfo.getChannelId());

        // methodCdWonderCdMap 조회
        Map<String, String> methodCdWonderCdMap = orderSheetWPayService.findMethodCdWonderCdMap();

        // 위메프페이를 통해 결제되는 결제수단
        Map<String, Integer> wpayEasyPaymentMap = WPayEasyPaymentMethodDisplayPolicy.getPolicyMap(appInfo);

        return FindPaymentsResponse.builder()
            .paymentPolicyType(paymentPolicyType)
            .availablePaymentMethodList(availablePaymentMethodList)
            .paymentMethodAdvantageNotices(paymentMethodAdvantageNotices)
            .installment(installment)
            .freeInterest(freeInterest)
            .canUsePoint(canUsePoint)
            .additionalCardInstallmentMonthMap(AdditionalCardInstallmentMonthPolicy.getPolicyMap())
            .refundBankCodes(refundBankCodes)
            .parentMethodsForRefund(RefundParentMethodDisplayPolicy.getPolicyList())
            .parentMethodsForCashReceipt(CashReceiptParentMethodDisplayPolicy.getPolicyList())
            .wonderMid(wonderMid)
            .methodCdWonderCdMap(methodCdWonderCdMap)
            .useWPay(useWPay)
            .noMemberLimitPriceMap(NoMemberLimitPricePolicy.getPolicyMap())
            .priorityPaymentMethods(PriorityParentMethodDisplayPolicy.getPolicyList())
            .paymentParentMethodMap(ParentMethodDisplayPolicy.getPolicyMap())
            .wpayEasyPaymentMap(wpayEasyPaymentMap)
            .build();
    }

    private PaymentPolicyApplyMethod getPaymentPolicyApplyMethod(FindPaymentsRequest request, AppInfo appInfo) {
        boolean iosAppInReview = orderSheetAppService.isIosAppInReview(appInfo.getReviewAppKind(), appInfo.getUserDeviceOsType(), appInfo.getAppOsVersion());
        boolean includeWonder = PaymentUtil.includeWonder(appInfo.getUserAgentType(), request.getMid(), request.getUserClassifyType());

        PaymentPolicyMethodResponse paymentPolicyMethodResponse = PaymentPolicyMethodResponse.builder()
            .prodNoList(request.getProdNoList())
            .lcateList(request.getLcateList())
            .mcateList(request.getMcateList())
            .scateList(request.getScateList())
            .dcateList(request.getDcateList())
            .exceptVBankYn(request.isContainNpuRpu() ? "Y" : "N")
            .channelId(appInfo.getChannelId())
            .platform(appInfo.getUserAgentType() == UserAgentType.PC ? "PC" : "모바일")
            .existsIos(iosAppInReview ? "Y" : "N")
            .excludeWonder(includeWonder ? "N" : "Y")
            .build();

        /**
         * TODO: 결제수단 노출방식 개선 이후 payments -> payment 로 교체할때 V1 으로 변경
         *       운영 배포시 기존 주문서에서 위메프페이 제휴카드 비노출 처리되야해서 추가함
         */
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderPolicyService.selectPaymentPolicyApplyMethodListV2(paymentPolicyMethodResponse);
        return this.setCardFreeInterest(paymentPolicyApplyMethod);
    }

    private PaymentPolicyApplyMethod setCardFreeInterest(PaymentPolicyApplyMethod paymentPolicyApplyMethod) {
        if (paymentPolicyApplyMethod == null || CollectionUtils.isEmpty(paymentPolicyApplyMethod.getPaymentMethod())) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50307, CART_COMMON_VALIDATION_50307.getMessage());
        }

        // 무이자 지원하지 않으면 리턴
        if (!FREE_INTEREST_USE.equals(paymentPolicyApplyMethod.getIsFreeInterest())) {
            return paymentPolicyApplyMethod;
        }

        boolean hasCardMethod = paymentPolicyApplyMethod.getPaymentMethod().stream()
            .anyMatch(p -> p.getParentMethodCd().equals(ParentMethodCd.CARD.getName()));

        // 신용카드 결제수단이 없으면 리턴
        if (!hasCardMethod) {
            return paymentPolicyApplyMethod;
        }

        String regDate = DateTimeUtils.getCurrentYyyymm() + "01";
        List<CardFreeInterest> cardFreeInterestList = slaveMasterService.getAllCardFreeInterest(regDate);

        // 신용카드 무이자할부 정보가 존재하면 설정
        paymentPolicyApplyMethod.getPaymentMethod().stream()
            .filter(p -> p.getParentMethodCd().equals(ParentMethodCd.CARD.getName()))
            .forEach(p -> {
                for (CardFreeInterest cardFreeInterest : cardFreeInterestList) {
                    // 무이자할부개월수가 존재하면 설정 (위메프페이 제휴카드일 경우 카드사 기본 카드코드로 조회)
                    if (WPayAffiliateCard.getDefaultCardCode(p.getMethodCd()).equals(cardFreeInterest.getMethodCd())) {
                        p.setWmpCardFree(cardFreeInterest.getWmpInterset());
                        break;
                    }
                }
            });

        return paymentPolicyApplyMethod;
    }

    private PaymentMethodAdvantageNotice getPaymentMethodAdvantageNotices(String platformStr) throws Exception {
        Platform platform = Platform.valueOf(platformStr);
        List<com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage> oriPaymentAdvantages = paymentAdvantageService.selectPaymentAdvantage(platform.name());
        List<PaymentAdvantage> paymentAdvantages = paymentAdvantageConverter.toPaymentAdvantages(oriPaymentAdvantages);
        return paymentAdvantageCreator.fromPaymentMethodAdvantageNotice(paymentAdvantages);
    }

    private List<RefundBankCode> getRefundBankCodes() {
        List<MngCode> mngCodes = commonMngCodeService.selectMngCodeByGmcCd(MngCode.createBank());
        if (CollectionUtils.isEmpty(mngCodes)) {
            return Collections.emptyList();
        }

        return mngCodes.stream()
            .map(mngCode -> RefundBankCode.builder()
                .wBankCode(mngCode.getMcCd())
                .bankName(mngCode.getMcNm())
                .priority(mngCode.getPriority())
                .oldBankCode(mngCode.getRef1())
                .bankCode(mngCode.getRef2())
                .build()
            )
            .collect(Collectors.toList());
    }
}
