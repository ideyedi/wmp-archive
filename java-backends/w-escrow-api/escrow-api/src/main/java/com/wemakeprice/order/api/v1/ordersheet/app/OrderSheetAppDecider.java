package com.wemakeprice.order.api.v1.ordersheet.app;

import com.wemakeprice.escrow.api.service.external.ExternalService;
import com.wemakeprice.escrow.common.dto.external.AppExamination;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.Y;

@Deprecated // 결제수단 노출방식 개선 후 삭제 예정
@Component
@RequiredArgsConstructor
public class OrderSheetAppDecider {
    private final ExternalService externalService;

    /**
     * IOS APP 이 앱스토어에서 심사중인지 여부
     */
    public boolean isIosAppInReview(int reviewAppKind, UserDeviceOsType userDeviceOsType, String appOsVersion) {
        if (userDeviceOsType == UserDeviceOsType.IOS && StringUtils.isNotEmpty(appOsVersion)) {
            AppExamination appExamination = externalService.getAppExamination(reviewAppKind);
            if (EscrowStringUtils.isNotEmpty(appExamination)) {
                return Y.equals(appExamination.getUseYn()) && appOsVersion.equals(appExamination.getAppVer());
            }
        }
        return false;
    }


    public boolean underAosKitkat(UserDeviceOsType userDeviceOsType, String userDeviceOsMajorVersionStr) {
        if (userDeviceOsType == UserDeviceOsType.ANDROID && StringUtils.isNotBlank(userDeviceOsMajorVersionStr)) {
            try {
                int userDeviceOsMajorVersion = Integer.parseInt(userDeviceOsMajorVersionStr);
                if (userDeviceOsMajorVersion <= 4) {
                    return true;
                }
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }
}
