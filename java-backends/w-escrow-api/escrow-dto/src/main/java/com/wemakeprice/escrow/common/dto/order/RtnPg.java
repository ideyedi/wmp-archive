package com.wemakeprice.escrow.common.dto.order;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 7. 6..
 */
@Data
@Api(description = "셋팅될 pg")
public class RtnPg {

    @ApiModelProperty(notes = "상점ID", required = true, position = 1)
    private String mid;
    @ApiModelProperty(notes = "퍼센트", required = true, position = 2)
    private double rate;
    @ApiModelProperty(notes = "PG종류", required = true, position = 3)
    private String pgKind;

    public RtnPg(String mid, double rate, String pgKind){
        this.mid = mid;
        this.rate = rate;
        this.pgKind = pgKind;
    }
}
