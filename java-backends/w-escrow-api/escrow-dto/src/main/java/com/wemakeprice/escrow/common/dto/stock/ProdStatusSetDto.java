package com.wemakeprice.escrow.common.dto.stock;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Created by hoons on 2017. 7. 11..
 */
@Data
public class ProdStatusSetDto {
    @ApiModelProperty(value = "상품번호", required = true, position = 1)
    @NotNull(message = "상품번호")
    private long prodNo;

    @ApiModelProperty(value = "상품 판매된수량", required = true, position = 2)
    @NotNull(message = "상품 판매된수량")
    @Min(value = 0, message = "상품 판매된수량")
    @Max(value = Long.MAX_VALUE, message = "상품 판매된수량")
    private long salesCount;

    @ApiModelProperty(value = "옵션 판매된수량 리스트", required = true, position = 3)
    @NotNull(message = "옵션 판매된수량 리스트")
    private List<ProdOptSalesSetDto> optSalesSetDtoList;

    public static ProdStatusSetDto create(long prodNo, int salesCount, List<ProdOptSalesSetDto> optSalesList){
        ProdStatusSetDto prodStatusSetDto = new ProdStatusSetDto();
        prodStatusSetDto.setProdNo(prodNo);
        prodStatusSetDto.setSalesCount(salesCount);
        prodStatusSetDto.setOptSalesSetDtoList(optSalesList);
        return prodStatusSetDto;
    }
}
