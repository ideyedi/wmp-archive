package com.wemakeprice.escrow.common.dto.stock;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 7. 11..
 */
@Data
public class StockSellData {

    @JsonIgnore
    private long stockSellNo;
    @ApiModelProperty(value = "상품번호", required = true, position = 1)
    @NotNull(message = "상품번호")
    private long prodNo;
    @ApiModelProperty(value = "옵션 리스트 1", required = true, position = 4)
    List<StockOption> optionList; // 수량 변경 정보
}
