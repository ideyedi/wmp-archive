package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.*;
import com.wemakeprice.order.api.v1.ordersheet.app.OrderSheetAppDecider;
import com.wemakeprice.order.api.v1.ordersheet.payment.wpay.WonderMidCondition;
import com.wemakeprice.order.api.v1.ordersheet.user.OrderSheetPointDisplayDecider;
import com.wemakeprice.order.util.BooleanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import ua_parser.Client;
import ua_parser.Parser;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50307;
import static com.wemakeprice.order.api.v1.ordersheet.payment.PaymentConstants.*;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Service
@RequiredArgsConstructor
public class OrderSheetPaymentFinder {

    private final WPayFinder wPayFinder;
    private final OrderSheetPaymentPolicyFinder orderSheetPaymentPolicyFinder;
    private final OrderSheetWPayPaymentMethodFinder wPayPaymentMethodFinder;
    private final PaymentMethodAdvantageNoticeFinder paymentMethodAdvantageNoticeFinder;
    private final RefundBankCodeFinder refundBankCodeFinder;

    private final OrderSheetAppDecider orderSheetAppDecider;
    private final OrderSheetPointDecider orderSheetPointDecider;
    private final OrderSheetPointDisplayDecider orderSheetPointDisplayDecider;
    private final OrderSheetCardFreeInterestDecider orderSheetCardFreeInterestDecider;

    private final AvailablePaymentMethodConverter availablePaymentMethodConverter;
    private final WPayPaymentMethodCdMapConverter wPayPaymentMethodCdMapConverter;


    public OrderSheetPaymentResponse find(OrderSheetPaymentRequest request, String userAgent) throws Exception {

        long mid = request.getMid();
        AppInfo appInfo = request.getAppInfo();
        boolean iosAppInReview = orderSheetAppDecider.isIosAppInReview(appInfo.getReviewAppKind(), appInfo.getUserDeviceOsType(), appInfo.getAppOsVersion());
        boolean includeWonder = PaymentUtil.includeWonder(appInfo.getUserAgentType(), mid, request.getUserClassifyType());
        boolean exceptWonder = !includeWonder;

        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderSheetPaymentPolicyFinder.findPaymentPolicyApplyMethod(request, exceptWonder, iosAppInReview);
        orderSheetCardFreeInterestDecider.setFreeInterest(paymentPolicyApplyMethod);

        if (CollectionUtils.isEmpty(paymentPolicyApplyMethod.getPaymentMethod())) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50307, CART_COMMON_VALIDATION_50307.getMessage());
        }

        boolean isDisplayPoint = orderSheetPointDisplayDecider.isDisplayPoint();
        boolean canUsePoint = orderSheetPointDecider.decideCanUsePoint(isDisplayPoint, mid, paymentPolicyApplyMethod.getIsPoint());

        Parser uaParser = new Parser();
        Client parse = uaParser.parse(userAgent);

        WPayPaymentMethodRequest wPayPaymentMethodRequest = new WPayPaymentMethodRequest();
        wPayPaymentMethodRequest.setMid(mid);
        wPayPaymentMethodRequest.setWmpAppName(appInfo.getWmpAppName());
        wPayPaymentMethodRequest.setUserDeviceOsType(appInfo.getUserDeviceOsType());
        wPayPaymentMethodRequest.setUserClassifyType(request.getUserClassifyType());
        wPayPaymentMethodRequest.setAppOsVersion(appInfo.getAppOsVersion());
        wPayPaymentMethodRequest.setUserAgentType(appInfo.getUserAgentType());
        wPayPaymentMethodRequest.setUserDeviceOsMajorVersion(parse.os.major);
        wPayPaymentMethodRequest.setReviewAppKind(appInfo.getReviewAppKind());

        boolean canWPay = wPayPaymentMethodFinder.canWPay(wPayPaymentMethodRequest);
        AvailablePaymentMethodList availablePaymentMethodList = availablePaymentMethodConverter.convert(paymentPolicyApplyMethod.getPaymentMethod(), canWPay);

        OrderSheetPaymentResponse response = new OrderSheetPaymentResponse();
        response.setCanUsePoint(canUsePoint);
        response.setExcludeVBankPaymentMethod(request.isContainNpuRpu());
        response.setAvailablePaymentMethodList(availablePaymentMethodList);

        response.setDefaultPaymentMethod(DEFAULT_PAYMENT_METHOD);
        response.setPriorityPaymentMethods(PRIORITY_PAYMENT_METHODS);

        response.setRefundBankCodes(refundBankCodeFinder.find());
        response.setPaymentMethodAdvantageNotices(paymentMethodAdvantageNoticeFinder.find(Platform.valueOf(request.getPlatform())));
        response.setAdditionalCardInstallmentMonthMap(ADDITIONAL_CARD_INSTALLMENT_MONTH_MAP);

        response.setInstallment(BooleanUtil.convertFromDBCode(paymentPolicyApplyMethod.getIsInstallment()));
        response.setFreeInterest(BooleanUtil.convertFromDBCode(paymentPolicyApplyMethod.getIsFreeInterest()));
        response.setPaymentPolicyType(PaymentPolicyType.findByCode(paymentPolicyApplyMethod.getPpolicyType()));

        response.setWonderMid(wPayFinder.findWonderMid(new WonderMidCondition(
                request.getPlatform(),
                request.getChannelId(),
                request.getProdNoList(),
                request.getLcateList(),
                request.getMcateList(),
                request.getScateList(),
                request.getDcateList()
        )));
        response.setMethodCdWonderCdMap(wPayPaymentMethodCdMapConverter.convert(wPayPaymentMethodFinder.findAllPaymentMethodForWPay()));
        response.setPaymentParentMethodMap(PAYMENT_PARENT_METHOD_MAP);
        response.setNoMemberLimitPriceMap(NO_MEMBER_LIMIT_PRICE_MAP);

        response.setInstallmentMinPrice(INSTALLMENT_MIN_PRICE);
        response.setInterestFreeMinPrice(INTEREST_FREE_MIN_PRICE);
        response.setVrBankMinPrice(VBANK_RBANK_MIN_PRICE);
        response.setWkaoWspyMinPrice(WKAO_WSPY_MIN_PRICE);
        response.setCartDiscountMinPrice(CART_DISCOUNT_MIN_PRICE);
        response.setEasyPaymentListForWPay(wPayPaymentMethodFinder.findWpayEasyPayMethodList(appInfo, request.getAppVersion()));
        response.setParentMethodsForCashReceipt(PARENT_METHODS_FOR_CASH_RECEIPT);
        response.setParentMethodsForRefund(PARENT_METHODS_FOR_REFUND);

        return response;
    }
}
