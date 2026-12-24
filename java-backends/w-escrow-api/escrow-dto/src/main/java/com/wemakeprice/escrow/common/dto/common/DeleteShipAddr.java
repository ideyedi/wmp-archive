package com.wemakeprice.escrow.common.dto.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 6. 30..
 */
@Data
@Api(description = "배송지 삭제")
public class DeleteShipAddr
{
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주소지번호", required = true)
    private String mshipAddrSeq ;//주소지번호
}
