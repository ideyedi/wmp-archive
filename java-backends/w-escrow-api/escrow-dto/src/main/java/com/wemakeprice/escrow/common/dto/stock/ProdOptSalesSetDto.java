package com.wemakeprice.escrow.common.dto.stock;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * Created by hoons on 2017. 7. 11..
 */
@Data
public class ProdOptSalesSetDto {
    @ApiModelProperty(value = "옵션번호", required = true, position = 1)
    @NotNull(message = "옵션번호")
    private long optNo;

    @ApiModelProperty(value = "옵션 판매된수량", required = true, position = 2)
    @NotNull(message = "옵션 판매된수량")
    @Min(value = 0, message = "옵션 판매된수량")
    @Max(value = Long.MAX_VALUE, message = "옵션 판매된수량")
    private long salesCount;

    public static ProdOptSalesSetDto create(long optNo, int salesCount){
        ProdOptSalesSetDto optSalesSetDtoList = new ProdOptSalesSetDto();
        optSalesSetDtoList.setOptNo(optNo);
        optSalesSetDtoList.setSalesCount(salesCount);
        return optSalesSetDtoList;
    }
}
