package com.wemakeprice.escrow.support.configuration;

import com.wemakeprice.escrow.support.wmember.MembershipKey;
import com.wemakeprice.green.crypto.CryptoUserService;
import com.wemakeprice.green.util.WmpCookieUtils;
import com.wemakeprice.green.util.WmpUriUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
@Slf4j
public class SetMembershipInterceptor implements Interceptor {
    @Autowired
    private CryptoUserService cryptoUserService;

    @NotNull
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request.Builder requestBuilder = chain.request().newBuilder();

        try{
            //VIP 회원인 경우
            String  membershipCookie = WmpCookieUtils.getCookieValue(MembershipKey.COOKIE);

            if (membershipCookie != null){
                requestBuilder.header(MembershipKey.REQUEST_HEADER, WmpUriUtils.encode(cryptoUserService.decryptToken(membershipCookie)));
            }
        }catch(Exception e){
            log.warn("SetMembershipInterceptor VIP header 축출에 실패 하였습니다.",e);
        }

        return chain.proceed(requestBuilder.build());
    }
}
