package com.wemakeprice.escrow.common.dto.stock;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProdSalesSumSetDto {
    private long prodNo;
    private long salesCount;

    public static ProdSalesSumSetDto create(long prodNo, int salesCount) {
        ProdSalesSumSetDto prodSalesSumSetDto = new ProdSalesSumSetDto();
        prodSalesSumSetDto.setProdNo(prodNo);
        prodSalesSumSetDto.setSalesCount(salesCount);
        return prodSalesSumSetDto;
    }
}
