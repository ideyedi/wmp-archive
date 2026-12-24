package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("옵션정보")
public class Option {
    @ApiModelProperty(value = "선택형옵션정보", required = false, position = 1)
    private OptionSel sel = new OptionSel();
    @ApiModelProperty(value = "텍스트옵션정보", required = false, position = 2)
    private OptionTxt txt = new OptionTxt();

    public boolean isTextOption() {
        return "Y".equals(txt.getOptUseYn());
    }
}
