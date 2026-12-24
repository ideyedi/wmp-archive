package com.wemakeprice.escrow.common.dto.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * Created by we on 2017. 8. 25..
 */
@Data
@ApiModel(description = "마이페이지 배송중 건수 조회 API to API 전용 ParamDto")
public class TotalShippingCntByMidParamDto {

    @ApiModelProperty(notes = "회원번호", required = true)
    @NotNull(message = "회원번호는 필수값입니다.")
    private Long mid;  /* 회원번호 */

}
