package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class VbankFailListSetDto {
    @ApiModelProperty(notes = "조회 시작 기간", required = true)
    @NotEmpty(message = "조회 시작 기간")
    private String schStartDt;
    @ApiModelProperty(notes = "조회 종료 기간", required = true)
    @NotEmpty(message = "조회 종료 기간")
    private String schEndDt;
    private String schType;
    private String schValue;
}
