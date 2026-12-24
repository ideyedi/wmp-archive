package com.wemakeprice.order.api.v1.ordersheet.payment.policy;

import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;

/**
 * 위메프페이를 통해 결제되는 결제수단 정책
 */
public enum WPayEasyPaymentMethodDisplayPolicy {

    KKAO(1),
    NPAY(1),
    TOSS(1),
    CHAI(2),
    ZERO(2);

    @Getter
    private final int depth;

    WPayEasyPaymentMethodDisplayPolicy(int depth) {
        this.depth = depth;
    }

    private static final Map<String, Integer> POLICY_MAP = Collections.unmodifiableMap(Arrays.stream(values())
        .collect(Collectors.toMap(WPayEasyPaymentMethodDisplayPolicy::name, WPayEasyPaymentMethodDisplayPolicy::getDepth)));
    public static final String WMP_APP_IOS_MIN_VERSION_FOR_ZERO_PAY = "5.42.0";

    // iOS 버전이 낮으면 제로페이 제외
    public static Map<String, Integer> getPolicyMap(AppInfo appInfo) {
        if (appInfo.getUserAgentType() != UserAgentType.APP) {
            return POLICY_MAP;
        }

        if (appInfo.getUserDeviceOsType() != UserDeviceOsType.IOS) {
            return POLICY_MAP;
        }

        if (AppPlatformUtils.compareVersion(appInfo.getAppVersion(), WMP_APP_IOS_MIN_VERSION_FOR_ZERO_PAY) >= 0) {
            return POLICY_MAP;
        }

    return POLICY_MAP.entrySet().stream()
        .filter(e -> !e.getKey().equals(ZERO.name()))
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}