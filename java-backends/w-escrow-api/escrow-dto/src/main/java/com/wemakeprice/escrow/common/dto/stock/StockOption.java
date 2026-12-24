package com.wemakeprice.escrow.common.dto.stock;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 7. 11..
 */
@Data
public class StockOption {
    @ApiModelProperty(value = "옵션번호", required = true, position = 1)
    private long optNo;
    @JsonIgnore
    private Integer sellQty;
    @ApiModelProperty(value = "재고수량", required = true, position = 2)
    private Integer remainQty;
}
