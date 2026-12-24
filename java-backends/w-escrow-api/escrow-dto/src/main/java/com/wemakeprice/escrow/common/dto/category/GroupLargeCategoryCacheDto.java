package com.wemakeprice.escrow.common.dto.category;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by hoons on 2017. 9. 22..
 */
@Data
public class GroupLargeCategoryCacheDto {
    @ApiModelProperty(value = "대카테고리 코드")
    private Long lcateCd;

    @ApiModelProperty(value = "대카테고리 명")
    private String lcateNm;

    @ApiModelProperty(value = "중분류코드정보")
    private List<CategoryViewGetDto> mcateList;
}
