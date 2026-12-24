package com.wemakeprice.escrow.common.dto.category;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 9. 22..
 */
@Data
public class CategoryViewGetDto {
    @ApiModelProperty(value = "현재 카테고리 코드")
    private Long cateCd;

    @ApiModelProperty(value = "현재 카테고리 명")
    private String cateNm;
}
