package com.wemakeprice.escrow.common.dto.hybrid;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니 저장/삭제/수정 로그")
public class HybridPersonalCartProd extends BaseModel {

    @ApiModelProperty(notes = "상품번호", required = true, position = 1)
    private String prodNo;
    @ApiModelProperty(notes = "옵션번호", required = true, position = 2)
    private String optNo;
    @ApiModelProperty(notes = "수량", required = true, position = 3)
    private String qty;
}
