package com.wemakeprice.escrow.support.configuration;

import com.google.gson.Gson;
import com.wemakeprice.escrow.support.wmember.MembershipKey;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.green.crypto.CryptoUserService;
import com.wemakeprice.green.util.WmpCookieUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Base64;
@Slf4j
public class MembershipHeaderInterceptor extends HandlerInterceptorAdapter {

    @Autowired
    private CryptoUserService cryptoUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            String membershipCookie = WmpCookieUtils.getCookieValue(request, MembershipKey.COOKIE);

            if (membershipCookie != null) {
                Gson gson = new Gson();
                Membership membership = gson.fromJson(cryptoUserService.decryptToken(membershipCookie), Membership.class);
                String encode = Base64.getEncoder().withoutPadding().encodeToString((membership.getGrade().getCode() + "|" + membership.getInnerGrade().getCode()).getBytes());
                response.addHeader(MembershipKey.RESPONSE_HEADER, encode);
            }
        }catch(Exception e){
                log.warn("MembershipHeaderInterceptor.header 축출에 실패 하였습니다.",e);
        }

        return true;
    }
}
