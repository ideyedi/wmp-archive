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
public enum EasyMethodCd {
    NONE(0,"%",""),
    삼성페이(1,"삼성페이","WSPY"),
    페이나우(2,"페이나우","WPNW"),
    페이코(3,"페이코","WPKO"),
    케이페이(4,"케이페이","WKPY"),
    옐로페이(5,"옐로페이","WYPY"),
    페이핀(6,"페이핀","WPPN"),
    위메프페이(7,"위메프페이","WDPY"),
    카카오페이(8,"카카오페이","WKAO"),
    ;
    private int code;
    private String name;
    private String viewName;

    EasyMethodCd(int code, String name, String viewName){
        this.code = code;
        this.name = name;
        this.viewName = viewName;
    }

    public static EasyMethodCd getPaymentMethod(int code){
        for(EasyMethodCd method : EasyMethodCd.values()){
            if(method.code == code){
                return method;
            }
        }
        return EasyMethodCd.NONE;
    }
    public static EasyMethodCd getPaymentMethod(String name){
        for(EasyMethodCd method : EasyMethodCd.values()){
            if(method.code == 0) continue;
            if(method.name.equals(name)){
                return method;
            }
        }
        return EasyMethodCd.NONE;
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

    public static  Map<Integer, List> getPaymentTypes(){
        Map<Integer, List> resultCode = new HashMap<>();

        for(EasyMethodCd parentMethodCd : EasyMethodCd.values()){
            List<String> values = new ArrayList<>();
            if(parentMethodCd.getCode() == 0) continue;
            values.add(parentMethodCd.getName());
            values.add(parentMethodCd.getViewName());
            resultCode.put(parentMethodCd.getCode(), values);
        }
        return resultCode;
    }
}