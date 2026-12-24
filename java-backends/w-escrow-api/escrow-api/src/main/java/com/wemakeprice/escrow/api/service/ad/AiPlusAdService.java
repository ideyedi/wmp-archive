package com.wemakeprice.escrow.api.service.ad;

import com.wemakeprice.escrow.common.dto.ad.AiPlusAdRequest;
import com.wemakeprice.escrow.common.dto.ad.AiPlusAdResponse;
import com.wemakeprice.escrow.common.dto.ad.CartRecommendRequest;
import com.wemakeprice.escrow.common.dto.ad.CartRecommendResponse;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.green.cookie.model.CookieName;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class AiPlusAdService {

    private static final String PAGE_CODE = "CART_PERSONAL";
    private static final String TARGET_CODE = "100002";

    private final ResourceClient resourceClient;


    public CartRecommendResponse getCartRecommendDeals(CartRecommendRequest request) {

        // validation check - setGM, userAgent 값 필수
        if (ObjectUtils.isEmpty(request.getSetGM()) || ObjectUtils.isEmpty(request.getUserAgentStr())) {
            return null;
        }

        // setGM 쿠키로 전달
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.COOKIE, CookieName.UNITED_LOGIN_COOKIE + "=" + request.getSetGM());

        // Request param
        String os = this.getPlatformOs(request.getUserAgentStr());
        AiPlusAdRequest marsRequest = AiPlusAdRequest.builder(PAGE_CODE, os)
            .appVersion(request.getAppVersion())
            .targetCode(TARGET_CODE)
            .minQuantity(request.getMinQuantity())
            .maxQuantity(request.getMaxQuantity())
            .build();

        String uri = ApiName.CART_RECOMMENDS.getPath() + marsRequest.makeQueryString();
        try {

            @SuppressWarnings("unchecked")
            ResponseEntity<AiPlusAdResponse> responseEntity = resourceClient.getForResponseEntity(ApiType.MARS_CLIENT.getId()
                , uri, headers, new ParameterizedTypeReference<AiPlusAdResponse>() {});

            return CartRecommendResponse.create(responseEntity.getBody(), request.getPageSize());

        } catch (Exception e) {
            log.error("[AI-Plus] Cart recommends Error. Request:: {}", marsRequest, e);
            return null;
        }
    }

    private String getPlatformOs(String userAgentStr) {
        if (ObjectUtils.isEmpty(userAgentStr)) {
            return "";
        }

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentStr);
        switch (userDeviceInfo.getUserDeviceType()) {
            case PC:
                return "pc";

            case MWEB:
                return "mweb";

            case APP:
            case UNKNOWN:
                return getAppOsType(userDeviceInfo.getUserDeviceOsType());
        }

        return "";
    }

    private String getAppOsType(UserDeviceOsType userDeviceOsType) {
        if (UserDeviceOsType.IOS.equals(userDeviceOsType)) {
            return "iphone";
        } else if (UserDeviceOsType.ANDROID.equals(userDeviceOsType)) {
            return "android";
        }

        return "";
    }
}
