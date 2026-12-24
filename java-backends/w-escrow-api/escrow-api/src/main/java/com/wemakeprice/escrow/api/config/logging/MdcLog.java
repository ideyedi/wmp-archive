package com.wemakeprice.escrow.api.config.logging;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import lombok.Getter;

import javax.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;

public enum MdcLog {

    MID_KEY("mid") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.MID);
        }
    },
    CART_NO_KEY("cartNo") {
        @Override
        public String getValue(HttpServletRequest request) {
            String cartInfo = request.getHeader(WmpHeaderKey.CART_INFO);
            return Optional.ofNullable(WmpHeaders.getCart(cartInfo))
                    .map(CartHeader::getCartNo)
                    .map(cartNo -> Long.toString(cartNo))
                    .orElse(null);
        }
    },
    NON_USER_KEY("nonUser") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.NON_USER_INFO);
        }
    },
    APP_OS_KEY("appOs") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.MOBILE_OS_TYPE);
        }
    },
    APP_VERSION_KEY("appVersion") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.MOBILE_APP_VERSION);
        }
    },
    USER_AGENT_TYPE_KEY("userAgentType") {
        @Override
        public String getValue(HttpServletRequest request) {
            String userAgentType = request.getHeader(WmpHeaderKey.USER_AGENT_TYPE);
            UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentType);
            UserDeviceOsType userDeviceOsType = userDeviceInfo.getUserDeviceOsType();
            return userDeviceOsType == UserDeviceOsType.UNKNOWN ? null : userDeviceOsType.toString();
        }
    },
    USER_AGENT_KEY("userAgent") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.USER_AGENT);
        }
    },
    CLIENT_IP_KEY("clientIp") {
        @Override
        public String getValue(HttpServletRequest request) {
            String clientIp = WmpHeaders.getClientIp(request);
            return StringUtils.defaultIfBlank(clientIp, "");
        }
    },
    AFFILIATE_CD_KEY("affiliateCd") {
        @Override
        public String getValue(HttpServletRequest request) {
            String affiliateInfo = request.getHeader(WmpHeaderKey.AFFILIATE_INFO);
            return Optional.ofNullable(WmpHeaders.getAffiliate(affiliateInfo))
                    .map(AffiliateHeader::getChannelId)
                    .map(affiliateCd -> Long.toString(affiliateCd))
                    .orElse(null);
        }
    },
    AFFILIATE_EXTRA_NO_KEY("affiliateExtraNo") {
        @Override
        public String getValue(HttpServletRequest request) {
            return request.getHeader(WmpHeaderKey.AFFILIATE_EXTRA_NO);
        }
    };

    @Getter
    private final String key;

    @Getter
    private final String logKey;

    private static final MdcLog[] VALUES = MdcLog.values();

    private static final String APPLICATION_NAME = "escrow-api";

    public abstract String getValue(HttpServletRequest request);

    MdcLog(String key) {
        this.key = key;
        this.logKey = APPLICATION_NAME + "." + this.key;
    }

    public static MdcLog[] getValues() {
        return VALUES;
    }
}
