package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 9. 14..
 */
@Data
@Api(description = "결제수단")
public class PaymentMethodTree {
    @ApiModelProperty(notes = "결제수단코드")
    private String methodCd;
    @ApiModelProperty(notes = "결제수단명")
    private String methodName;
    @ApiModelProperty(notes = "부모 코드")
    private String parentCd;
    @ApiModelProperty(notes = "현재 뎁스")
    private String depth;

}