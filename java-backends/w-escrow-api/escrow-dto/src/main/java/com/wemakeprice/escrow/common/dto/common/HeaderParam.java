package com.wemakeprice.escrow.common.dto.common;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by hoons on 2017. 8. 24..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class HeaderParam extends BaseModel {
    Object AssistCommon;
    String headerType;
    String sideType;

    public void setAssistCommon(Object AssistCommon) {
        this.AssistCommon = AssistCommon;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public void setSideType(String sideType) {
        this.sideType = sideType;
    }

    public static HeaderParam create(Object AssistCommon, String headerType, String sideType){
        HeaderParam headerParam = new HeaderParam();
        headerParam.setAssistCommon(AssistCommon);
        headerParam.setHeaderType(headerType);
        headerParam.setSideType(sideType);

        return headerParam;
    }
}
