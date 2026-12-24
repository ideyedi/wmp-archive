package com.wemakeprice.escrow.common.dto.payment;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.green.web.client.header.UserAgentType;

import java.util.Arrays;
import java.util.List;

/**
 * Created by hoons on 2017. 4. 21..
 */
public enum Platform {
    NONE(0, ImmutableList.of(UserAgentType.UNKNOWN )),
    PC(1,ImmutableList.of(UserAgentType.PC)),
    MOBILE(2,ImmutableList.of(UserAgentType.MWEB,UserAgentType.APP)),
    MAPP(3,ImmutableList.of(UserAgentType.APP))
    ;

    private int code;
    private List<UserAgentType> userAgentTypeList;

    public int getCode() {
        return code;
    }

    Platform(int code,List<UserAgentType> userAgentTypeList){
        this.code = code;
        this.userAgentTypeList=userAgentTypeList;
    }
    public static String findByUserAgentType(String userAgentType) {
        return Arrays.stream(Platform.values())
                .filter(p->p.hasUserAgentType(userAgentType))
                .findFirst()
                .orElse(PC).name();
    }
    public boolean hasUserAgentType(String userAgentType) {
        return userAgentTypeList.stream()
                .anyMatch(p->p.name().equals(userAgentType));
    }
}
