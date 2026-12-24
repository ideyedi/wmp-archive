package com.wemakeprice.escrow.common.dto.hybrid;

import com.wemakeprice.escrow.common.dto.BaseModel;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "융합 옵션정보 제공")
public class HybridOrderOpt extends BaseModel {

    @ApiModelProperty(notes = "옵션번호", required = true, position = 1)
    private String optNo;
    @ApiModelProperty(notes = "옵션구매수량", required = true, position = 2)
    private String qty;
}