package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("Order.Basic")
@ApiModel("Order > 기본정보")
public class Basic {
    @ApiModelProperty(value = "상품번호", required = true, position = 1)
    private long prodNo;
    @ApiModelProperty(value = "전시상품명", required = true, position = 2)
    private String prodNm;
    @ApiModelProperty(value = "거래유형 (C:위탁, D:직매입)", required = true, position = 3)
    private String transType;
    @ApiModelProperty(value = "판매유형 (NOR:일반, HDN:히든프라이스, BIZ:비즈몰)", required = true, position = 4)
    private String mallType;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품, M:마트상품)", required = true, position = 5)
    private String prodType;
    @ApiModelProperty(value = "상품진행상태 (A:판매중, S:품절/판매중지, F:판매종료) (품절에 재고개수로직 개발예정)", required = true, position = 6)
    private String saleStatus;
    @ApiModelProperty(value = "파트너ID", required = true, position = 7)
    private String partnerId;
    @ApiModelProperty(value = "파트너이름", required = true, position = 8)
    private String partnerNm;
    @ApiModelProperty(value = "노출여부 (Y:노출, D:상세접근만가능)", required = true, position = 9)
    private String dispYn;  //FIXME enum
    @ApiModelProperty(value = "가격비교 등록여부 (Y:등록, N:미등록)(ifnull = N)", required = true, position = 10)
    private String epYn;
    @ApiModelProperty(value = "대카테고리", required = true, position = 11)
    private Integer lcateCd;
    @ApiModelProperty(value = "중카테고리", required = true, position = 12)
    private Integer mcateCd;
    @ApiModelProperty(value = "소카테고리", required = true, position = 13)
    private Integer scateCd;
    @ApiModelProperty(value = "세카테고리", required = true, position = 14)
    private Integer dcateCd;
    @ApiModelProperty(value = "RPU 상품의 구매 가능 조건일", required = true, position = 15)
    private String unPurchaseDay;
    @ApiModelProperty(value = "전시명", position = 16)
    private String brandDispNm;
    @ApiModelProperty(value = "브랜드명", position = 17)
    private String brandNm;
    @ApiModelProperty(value = "브랜드명(영문)", position = 18)
    private String brandNmEng;
}