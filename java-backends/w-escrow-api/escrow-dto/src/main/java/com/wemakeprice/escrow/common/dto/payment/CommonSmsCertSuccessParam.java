package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by hoons on 2017. 8. 8..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class CommonSmsCertSuccessParam extends BaseModel {
    String mobile;
    String smsCertCode;
    String smsSuccessToken;
    boolean isVerifySuccessToken;

    public static CommonSmsCertSuccessParam create(String mobile, String smsCertCode, String smsSuccessToken){
        CommonSmsCertSuccessParam commonSmsCertSuccessParam = new CommonSmsCertSuccessParam();
        commonSmsCertSuccessParam.setMobile(mobile);
        commonSmsCertSuccessParam.setSmsCertCode(smsCertCode);
        commonSmsCertSuccessParam.setSmsSuccessToken(smsSuccessToken);
        return commonSmsCertSuccessParam;
    }
}
