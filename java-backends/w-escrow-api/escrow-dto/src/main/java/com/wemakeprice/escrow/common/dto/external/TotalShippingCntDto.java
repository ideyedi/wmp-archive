package com.wemakeprice.escrow.common.dto.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2017. 8. 25..
 */
@Data
@ApiModel(description = "마이페이지 배송중건수 조회 ParamDto")
public class TotalShippingCntDto {

    @ApiModelProperty(notes = "총 배송중 건수")
    private int totalShippingCnt;

}
