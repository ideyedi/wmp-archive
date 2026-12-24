package com.wemakeprice.escrow.common.dto.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by dhyoo on 2017. 6. 30..
 */
@Data
@Api(description = "ESCROW 공통코드 리스트")
public class MngCodeResponse
{
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private List<MngCode> gmcCdList ; //공통코드

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "사용여부", required = true)
    private String useYn ; //사용여부



}
