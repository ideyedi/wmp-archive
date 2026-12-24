package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("선택형옵션정보 > 선택형옵션리스트")
public class OptionSelValue {
    public static final String DOCUMENT_PREFIX = "PROD_SEL_OPT:";

    @ApiModelProperty(value = "옵션번호", required = false, position = 1)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private long optNo;
    @ApiModelProperty(value = "옵션값", required = true, position = 2)
    private String optVal;
    @ApiModelProperty(value = "판매상태 (A:판매중, S:품절)", required = true, position = 3)
    private String saleStatus;
    @ApiModelProperty(value = "우선순위 (Order API에만 드립니다.)", required = true, position = 4)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer priority;
    @ApiModelProperty(value = "재고수량 (Order API에만 드립니다.)", required = true, position = 5)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer stockCount;
    @ApiModelProperty(value = "업체관리코드 (Order API에만 드립니다.)", position = 6)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String sellerOptCd;
    @ApiModelProperty(value = "노출여부 (Y:노출, N:비노출) (Order API에만 드립니다.)", required = true, position = 7)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String dispYn;

    @ApiModelProperty(value = "선택형옵션정보-선택형옵션리스트 child", position = 10)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<OptionSelValue> valueList = new ArrayList<>();

    @ApiModelProperty(value = "자재번호", position = 11)
    private List<Item> itemList;

    @ApiModelProperty(value = "옵션추가가격")
    @JsonAlias("optAddPrice")
    private long optPrice;

    @ApiModelProperty(value = "옵션별 판매가격")
    private long optSalePrice;
}