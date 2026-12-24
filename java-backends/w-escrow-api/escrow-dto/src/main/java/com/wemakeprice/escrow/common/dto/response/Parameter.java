package com.wemakeprice.escrow.common.dto.response;

import lombok.Data;

/**
 * Created by hoons on 2017. 3. 23..
 */
@Data
public class Parameter {
    private String key;
    private Object value;

    public static Parameter create(String key, Object value){
        Parameter param = new Parameter();
        param.setKey(key);
        param.setValue(value);
        return param;
    }

}