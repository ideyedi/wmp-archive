package com.wemakeprice.escrow.common.dto.hybrid;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.green.web.client.header.UserAgentType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "융합 상품정보 제공")
public class HybridOrderProd extends BaseModel {

    @ApiModelProperty(notes = "주문번호", required = true, position = 1)
    private String orderNo;
    @ApiModelProperty(notes = "상품번호", required = true, position = 2)
    private String prodNo;
    @ApiModelProperty(notes = "상품명", required = true, position = 3)
    private String prodNm;
    @ApiModelProperty(notes = "상품가격", required = true, position = 4)
    private String salePrice;
    @ApiModelProperty(notes = "상품구매수량", required = true, position = 5)
    private String prodQty;
    @ApiModelProperty(notes = "쿠폰/즉시할인금액", required = true, position = 6)
    private String prodDiscountPrice;
    @ApiModelProperty(notes = "플랫폼(PC,MWEB,APP)", required = true, position = 7)
    private UserAgentType platform;
    @ApiModelProperty(notes = "상품옵션정보", required = true, position = 8)
    private List<HybridOrderOpt> hybridOrderOptList;
    @ApiModelProperty(notes = "제휴매체코드", required = true, position = 9)
    private String affiliateCd;
    @ApiModelProperty(notes = "딜번호", required = true, position = 10)
    private String dealNo;
    @ApiModelProperty(notes = "카테고리명", required = true, position = 11)
    private String categoryName;
    @ApiModelProperty(notes = "브랜드코드", required = true, position = 12)
    private Long brandNo;
}