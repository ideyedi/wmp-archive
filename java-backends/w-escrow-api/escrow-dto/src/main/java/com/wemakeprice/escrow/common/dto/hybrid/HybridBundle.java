package com.wemakeprice.escrow.common.dto.hybrid;

import com.wemakeprice.escrow.common.dto.BaseModel;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "융합 상품정보 제공")
public class HybridBundle extends BaseModel {

    @ApiModelProperty(notes = "번들번호", required = true, position = 1)
    private String bundleNo;
    @ApiModelProperty(notes = "배송가격(배송비에서 할인금액을 제외한 금액)", required = true, position = 2)
    private String shipPrice;
    @ApiModelProperty(notes = "배송비 할인금액", required = true, position = 2)
    private String discountPrice;
}