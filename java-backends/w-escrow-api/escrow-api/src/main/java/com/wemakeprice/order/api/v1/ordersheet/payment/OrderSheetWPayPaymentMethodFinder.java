package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.mapper.order.PaymentMethodMapper;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.WPayPaymentMethodRequest;
import com.wemakeprice.order.api.v1.ordersheet.app.OrderSheetAppDecider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetWPayPaymentMethodFinder {
    private final OrderSheetAppDecider orderSheetAppDecider;
    private final PaymentMethodMapper paymentMethodMapper;

    public List<PaymentMethod> findAllPaymentMethodForWPay() {
        return paymentMethodMapper.selectPaymentMethodsForWPay();
    }

    public boolean canWPay(WPayPaymentMethodRequest request) {
        // 결제수단 위메프페이 탭의 슬라이드 UI가 안드로이드 킷캣에서 동작하지 않기때문에 노출하지 않는다.
        boolean underAosKitkat = orderSheetAppDecider.underAosKitkat(request.getUserDeviceOsType(), request.getUserDeviceOsMajorVersion());
        if (underAosKitkat) {
            return false;
        }

        long mid = request.getMid();
        boolean iosAppInReview = orderSheetAppDecider.isIosAppInReview(request.getReviewAppKind(), request.getUserDeviceOsType(), request.getAppOsVersion());
        if (iosAppInReview) {
            return false;
        }
        return PaymentUtil.includeWonder(request.getUserAgentType(), mid, request.getUserClassifyType());
    }

    public List<String> findWpayEasyPayMethodList(AppInfo appInfo, String appVersion) {
        return filterZeroPayIfIosAppVersionLow(appInfo, appVersion);
    }

    private List<String> filterZeroPayIfIosAppVersionLow(AppInfo appInfo, String appVersion) {
        if (appInfo.getUserAgentType() != UserAgentType.APP) {
            return WpayConstants.WPAY_EASY_PAY_METHOD_LIST;
        }

        if (appInfo.getUserDeviceOsType() != UserDeviceOsType.IOS) {
            return WpayConstants.WPAY_EASY_PAY_METHOD_LIST;
        }

        if (AppPlatformUtils.compareVersion(appVersion, WpayConstants.WMP_APP_IOS_MIN_VERSION_FOR_ZERO_PAY) >= 0) {
            return WpayConstants.WPAY_EASY_PAY_METHOD_LIST;
        }

        log.debug("Filter Zero Pay. IOS WMP App Version : {}", appVersion);
        return WpayConstants.WPAY_EASY_PAY_METHOD_LIST.stream().filter(payment -> !payment.equals(WpayConstants.PayMethod.ZERO_PAY)).collect(Collectors.toList());
    }
}
