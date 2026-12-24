package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("상품 조회 - 일부옵션 > 파라미터")
public class ProdOptParam {
    @ApiModelProperty(value = "회원타입(MEMBER:회원,NONMEMBER:비회원)", required = true, position = 1)
    private String userType;
    @ApiModelProperty(value = "상품번호", required = true, position = 2)
    private long prodNo;
    @ApiModelProperty(value = "옵션번호 리스트", required = true, position = 3)
    private List<Long> optNoList;
}
