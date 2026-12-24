package com.wemakeprice.escrow.common.dto.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 10. 24..
 */
@Data
@Api(description = "우편번호 DTO")
public class Address
{
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "기본주소", required = true)
    private String addr1 ; //기본주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상세주소", required = true)
    private String build ; //상세주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "우편번호", required = true)
    private String zipcode ;//우편번호
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "도로명주소", required = true)
    private String roadName1;

}
