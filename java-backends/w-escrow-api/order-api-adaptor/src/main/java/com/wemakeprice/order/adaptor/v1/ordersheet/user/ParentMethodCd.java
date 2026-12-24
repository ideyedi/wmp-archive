package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.util.ObjectUtils;

@Getter
@RequiredArgsConstructor
public enum ParentMethodCd {
    NONE(0,"%",""),
    CARD(1,"CARD","신용카드"),
    VBANK(2,"VBANK","무통장입금"),
    RBANK(3,"RBANK","실시간 계좌이체"),
    PHONE(4,"PHONE","휴대폰 결제"),
    EASY(5,"EASY","간편결제"),
    FREE(6,"FREE","0원결제"),
    ;

    private final int code;
    private final String name;
    private final String viewName;

    public static ParentMethodCd from(int code){
        for(ParentMethodCd method : ParentMethodCd.values()){
            if(method.code == code){
                return method;
            }
        }
        return ParentMethodCd.NONE;
    }

    public static ParentMethodCd from(String name) {
        if (ObjectUtils.isEmpty(name)) {
            return null;
        } else {
            return ParentMethodCd.valueOf(name);
        }
    }

}