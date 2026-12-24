package com.wemakeprice.escrow.common.dto.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 6. 30..
 */
@Data
@Api(description = "ESCROW 공통코드")
public class MngCode
{
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private String gmcCd ; //공통코드
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상세코드", required = true)
    private String mcCd ; //상세코드
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상세코드명", required = true)
    private String mcNm; //상세코드명
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "우선순위", required = true)
    private int priority ;//우선순위
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "사용여부", required = true)
    private String useYn ;//사용여부
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private String ref1 ;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private String ref2 ;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private String ref3 ;

    public static MngCode createBank(){
        MngCode mngCode = new MngCode();
        mngCode.setGmcCd("bank");
        mngCode.setUseYn("Y");
        return mngCode;
    }
}
