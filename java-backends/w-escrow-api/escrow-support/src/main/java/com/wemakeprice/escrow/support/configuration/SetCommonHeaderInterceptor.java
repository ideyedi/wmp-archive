package com.wemakeprice.escrow.support.configuration;

import com.google.gson.Gson;
import com.wemakeprice.escrow.support.wmember.MembershipKey;
import com.wemakeprice.green.cookie.UserAgentParser;
import com.wemakeprice.green.cookie.WmpCartCookies;
import com.wemakeprice.green.cookie.model.CookieName;
import com.wemakeprice.green.crypto.CryptoUserService;
import com.wemakeprice.green.filter.config.WmpAttributeNames;
import com.wemakeprice.green.front.model.AppInfo;
import com.wemakeprice.green.util.WmpCookieUtils;
import com.wemakeprice.green.util.WmpServletUtils;
import com.wemakeprice.green.util.WmpUriUtils;
import com.wemakeprice.green.web.client.header.LoginDto;
import com.wemakeprice.green.web.client.header.NonUserDto;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Optional;

@Slf4j
public class SetCommonHeaderInterceptor implements Interceptor {

    @Autowired
    private CryptoUserService cryptoUserService;

    @NotNull
    @Override
    public Response intercept(Chain chain) throws IOException {

        HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        LoginDto loginDto = (LoginDto) httpRequest.getAttribute(WmpAttributeNames.LOGIN_INFO);
        Long mid = loginDto != null ? loginDto.getMid() : null;
        Gson gson = new Gson();

        String userAgent = httpRequest.getHeader("User-Agent");
        String userAgentType = UserAgentParser.getUserAgentType(userAgent).name();
        String version = Optional.ofNullable(UserAgentParser.getAppInfo(httpRequest))
                                    .map(AppInfo::getVersion)
                                    .orElse("");

        Request.Builder requestBuilder = chain.request().newBuilder();
        requestBuilder.header(WmpHeaderKey.USER_AGENT, userAgent);
        requestBuilder.header(WmpHeaderKey.USER_AGENT_TYPE, userAgentType);
        requestBuilder.header(WmpHeaderKey.MOBILE_APP_VERSION, version);

        if (mid != null) {
            requestBuilder.header(WmpHeaderKey.MID, String.valueOf(mid));
        }

        String loginJson = loginDto != null ? gson.toJson(loginDto) : null;
        if (!StringUtils.isEmpty(loginJson)) {
            requestBuilder.header(WmpHeaderKey.LOGIN_USER_INFO, WmpUriUtils.encode(loginJson));
        }

        // 제휴채널
        String affiliateInfo = WmpCookieUtils.getCookieValue(CookieName.AFFILIATE_COOKIE);
        if (!StringUtils.isEmpty(affiliateInfo)) {
            requestBuilder.header(WmpHeaderKey.AFFILIATE_INFO, affiliateInfo);
        }

        // 제휴채널 매출코드
        String affiliateExtraNo = WmpCookieUtils.getCookieValue(CookieName.AFFILIATE_EXTRA_NO_COOKIE);
        if (!StringUtils.isEmpty(affiliateExtraNo)) {
            requestBuilder.header(WmpHeaderKey.AFFILIATE_EXTRA_NO, affiliateExtraNo);
        }

        // 장바구니 정보
        String cartInfo = WmpCookieUtils.getCookieValue(CookieName.CART_COOKIE);
        if (StringUtils.isEmpty(cartInfo)) {
            // 쿠키가 없을 경우 기본 쿠키 생성 후 전달.
            requestBuilder.header(WmpHeaderKey.CART_INFO, WmpUriUtils.encode(gson.toJson(WmpCartCookies.getDefaultCartHeader())));
        } else {
            // 쿠키가 있을 경우 그대로 전달.
            requestBuilder.header(WmpHeaderKey.CART_INFO, cartInfo);
        }

        // 비회원일 경우 비회원 정보와 비회원 Mid 를 헤더에 세팅.
        NonUserDto nonUserDto = (NonUserDto) WmpServletUtils.getAttributeFromRequest(WmpAttributeNames.NON_USER_LOGIN_INFO);
        if (nonUserDto != null) {
            requestBuilder.header(WmpHeaderKey.NON_USER_INFO, WmpUriUtils.encode(gson.toJson(nonUserDto)));
            requestBuilder.header(WmpHeaderKey.NON_USER_MID, String.valueOf(nonUserDto.getMid()));
        }

        try{
            //VIP 회원인 경우
            String  membershipCookie = WmpCookieUtils.getCookieValue(MembershipKey.COOKIE);

            if (membershipCookie != null){
                requestBuilder.header(MembershipKey.REQUEST_HEADER, WmpUriUtils.encode(cryptoUserService.decryptToken(membershipCookie)));
            }
        }catch(Exception e){
            log.warn("SetCommonHeaderInterceptor VIP header 축출에 실패 하였습니다.",e);
        }

        return chain.proceed(requestBuilder.build());
    }

}
