package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.external.ExternalService;
import com.wemakeprice.escrow.common.dto.external.AppExamination;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import ua_parser.Client;
import ua_parser.Parser;

@Service
@RequiredArgsConstructor
public class OrderSheetAppService {

    private final ExternalService externalService;

    /**
     * IOS APP 이 앱스토어에서 심사중인지 여부
     */
    public boolean isIosAppInReview(int reviewAppKind, UserDeviceOsType userDeviceOsType, String appOsVersion) {
        if (userDeviceOsType != UserDeviceOsType.IOS || StringUtils.isEmpty(appOsVersion)) {
            return false;
        }

        AppExamination appExamination = externalService.getAppExamination(reviewAppKind);

        return appExamination != null
            && "Y".equals(appExamination.getUseYn())
            && appOsVersion.equals(appExamination.getAppVer());
    }

    public boolean underAosKitkat(UserDeviceOsType userDeviceOsType, String userDeviceOsMajorVersionStr) {
        if (userDeviceOsType != UserDeviceOsType.ANDROID || StringUtils.isBlank(userDeviceOsMajorVersionStr)) {
            return false;
        }

        try {
            int userDeviceOsMajorVersion = Integer.parseInt(userDeviceOsMajorVersionStr);
            return userDeviceOsMajorVersion <= 4;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // TODO: 결제수단 노출방식 개선 후 삭제 예정
    public boolean canWPay(AppInfo appInfo, Long mid, UserClassifyType userClassifyType) throws IOException {
        Parser uaParser = new Parser();
        Client parse = uaParser.parse(appInfo.getUserAgentStr());
        boolean underAosKitkat = this.underAosKitkat(appInfo.getUserDeviceOsType(), parse.os.major);
        boolean iosAppInReview = this.isIosAppInReview(appInfo.getReviewAppKind(), appInfo.getUserDeviceOsType(), appInfo.getAppOsVersion());

        if (underAosKitkat || iosAppInReview) {
            return false;
        }

        return PaymentUtil.includeWonder(appInfo.getUserAgentType(), mid, userClassifyType);
    }
}
