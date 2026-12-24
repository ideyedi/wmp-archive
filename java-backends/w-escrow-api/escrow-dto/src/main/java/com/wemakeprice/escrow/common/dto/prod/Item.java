package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 8. 22..
 */
@Data
public class Item {
    @ApiModelProperty(value = "자재번호", required = true, position = 1)
    private String itemNo;
    @ApiModelProperty(value = "구성수량", required = true, position = 2)
    private int itemCount;
    @ApiModelProperty(value = "판매가", required = true, position = 3)
    private long salePrice;
}
