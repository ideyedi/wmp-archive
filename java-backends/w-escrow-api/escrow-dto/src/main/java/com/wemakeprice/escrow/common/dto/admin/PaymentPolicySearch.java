package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 5. 2..
 */
@Data
@Api(description = "결제정책 - 검색 파라미터")
public class PaymentPolicySearch {
    @ApiModelProperty(notes = "적욜 기간 구분값(apply, reg, chg)")
    private String dateGbn;
    @ApiModelProperty(notes = "검색 시작일")
    private String startDt;
    @ApiModelProperty(notes = "검색 종료일")
    private String endDt;
    @ApiModelProperty(notes = "검색 등록/수정자")
    private String searchName;
    @ApiModelProperty(notes = "검색어 구분(prod, No, Nm)")
    private String searchTextGbn;
    @ApiModelProperty(notes = "검색어")
    private String searchText;
    @ApiModelProperty(notes = "카테고리 분류")
    private String prodGbn;
    @ApiModelProperty(notes = "카테고리코드")
    private String prodText;
    @ApiModelProperty(notes = "활성여부(Y, N, '')")
    private String useYn;

}


