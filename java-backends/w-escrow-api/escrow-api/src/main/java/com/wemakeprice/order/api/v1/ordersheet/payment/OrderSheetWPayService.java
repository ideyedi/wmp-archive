package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.config.properties.WPayProperties;
import com.wemakeprice.escrow.api.mapper.order.PaymentMethodMapper;
import com.wemakeprice.escrow.api.mapper.order.PolicyMapper;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.FindPaymentsRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import com.wemakeprice.order.api.v1.ordersheet.payment.wpay.MethodCdWonderCdMapConverter;
import com.wemakeprice.order.api.v1.ordersheet.payment.wpay.WonderMidCondition;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import ua_parser.Client;
import ua_parser.Parser;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetWPayService {

    private final WPayProperties wPayProperties;

    private final OrderSheetAppService orderSheetAppService;

    private final PaymentMethodMapper paymentMethodMapper;
    private final PolicyMapper policyMapper;

    private final MethodCdWonderCdMapConverter methodCdWonderCdMapConverter;

    public Map<String, String> findMethodCdWonderCdMap() {
        List<PaymentMethod> paymentMethods = paymentMethodMapper.selectPaymentMethodsForWPay();
        return methodCdWonderCdMapConverter.toMap(paymentMethods);
    }

    /**
     * 주문서 진입 - 위메프페이 API 호출시 사용할 상점ID 를 조회한다.
     */
    public String findWonderMid(WonderMidCondition wonderMidCondition) {
        try {
            String wonderId = policyMapper.selectWonderMid(wonderMidCondition);

            return Optional.ofNullable(wonderId)
                .filter(StringUtils::isNotBlank)
                .orElse(wPayProperties.getDefaultServiceId());
        } catch (Exception e) {
            log.warn("WonderMidCondition : {}", wonderMidCondition, e);
            return wPayProperties.getDefaultServiceId();
        }
    }

    public String findWonderMid(FindPaymentsRequest request, Long channelId) {
        WonderMidCondition wonderMidCondition = WonderMidCondition.of(
            request.getPlatform(),
            channelId,
            request.getProdNoList(),
            request.getLcateList(),
            request.getMcateList(),
            request.getScateList(),
            request.getDcateList()
        );
        return this.findWonderMid(wonderMidCondition);
    }

    public boolean useWPay(AppInfo appInfo, Long mid, UserClassifyType userClassifyType, List<PaymentMethod> paymentMethods) throws IOException {
        if (CollectionUtils.isEmpty(paymentMethods)) {
            return false;
        }

        Parser uaParser = new Parser();
        Client parse = uaParser.parse(appInfo.getUserAgentStr());
        boolean underAosKitkat = orderSheetAppService.underAosKitkat(appInfo.getUserDeviceOsType(), parse.os.major);
        boolean iosAppInReview = orderSheetAppService.isIosAppInReview(appInfo.getReviewAppKind(), appInfo.getUserDeviceOsType(), appInfo.getAppOsVersion());

        if (underAosKitkat || iosAppInReview) {
            return false;
        }

        boolean includeWonder = PaymentUtil.includeWonder(appInfo.getUserAgentType(), mid, userClassifyType);

        if (!includeWonder) {
            return false;
        }

        return paymentMethods.stream()
            .anyMatch(method -> ParentMethodCd.EASY.getName().equals(method.getParentMethodCd()) && EasyPaymentMethodCd.isWonderPay(method.getMethodCd()));
    }
}