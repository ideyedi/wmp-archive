package com.wemakeprice.escrow.common.dto.admin;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@ApiModel(description = "PG 관리 > 위메프 승인내역 , PG 승인내역 조회 Dto")
public class PgPaymentCompareReq {

    @ApiModelProperty(notes = "조회조건" , required = true)
    @NotEmpty(message = "조회조건")
    private String schType;

    @ApiModelProperty(notes = "검색어", required = true)
    @NotEmpty(message = "검색어")
    private String schValue;


}
