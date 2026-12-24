package com.wemakeprice.escrow.common.dto.admin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by hoons on 2017. 3. 17..
 */

//@JsonSerialize(using = PaymentTypeSeializer.class)
//@JsonDeserialize(using = PaymentTypeDeseializer.class)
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

    ParentMethodCd(int code, String name, String viewName) {
        this.code = code;
        this.name = name;
        this.viewName = viewName;
    }

    public static ParentMethodCd getPaymentMethod(int code) {
        for (ParentMethodCd method : ParentMethodCd.values()) {
            if (method.code == code) {
                return method;
            }
        }
        return ParentMethodCd.NONE;
    }

    public static ParentMethodCd getPaymentMethod(String name) {
        for (ParentMethodCd method : ParentMethodCd.values()) {
            if (method.code != 0 && method.name.equals(name)) {
                return method;
            }
        }
        return ParentMethodCd.NONE;
    }

    public String getName() {
        return name;
    }

    public int getCode() {
        return code;
    }

    public String getViewName() {
        return viewName;
    }

    public static  Map<Integer, List<String>> getPaymentTypes() {
        Map<Integer, List<String>> resultCode = new HashMap<>();

        for (ParentMethodCd parentMethodCd : ParentMethodCd.values()) {
            if (parentMethodCd.getCode() == 0) {
                continue;
            }

            List<String> values = new ArrayList<>();
            values.add(parentMethodCd.getName());
            values.add(parentMethodCd.getViewName());
            resultCode.put(parentMethodCd.getCode(), values);
        }
        return resultCode;
    }
}
