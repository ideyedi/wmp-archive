package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("텍스트옵션정보")
public class OptionTxt {
    @ApiModelProperty(value = "사용여부 (Y:사용, N:미사용)", required = true, position = 1)
    private String optUseYn;
    @ApiModelProperty(value = "depth", required = false, position = 2)
    private int optDepth;
    @ApiModelProperty(value = "제목1", required = false, position = 3)
    private String optTitle1;
    @ApiModelProperty(value = "제목2", required = false, position = 4)
    private String optTitle2;
}
