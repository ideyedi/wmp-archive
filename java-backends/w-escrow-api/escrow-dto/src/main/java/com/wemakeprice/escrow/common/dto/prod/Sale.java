package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;

@Data
@Alias("Order.Sale")
@ApiModel("Order > 판매정보")
public class Sale {
    @ApiModelProperty(value = "부가세 여부 (Y:과세, N:비과세)", required = true, position = 1)
    private String taxYn;
    @ApiModelProperty(value = "판매가격", required = true, position = 2)
    private Long originPrice;
    @ApiModelProperty(value = "정상가격", required = true, position = 3)
    private long salePrice;
    @ApiModelProperty(value = "재고수량", required = true, position = 4)
    private int stockCount;
    @ApiModelProperty(value = "구매제한 > 최소구매수량", required = true, position = 5)
    private int purchaseMinCount;
    @ApiModelProperty(value = "구매제한 > 1인당 구매제한 사용여부 (Y:사용, N:미사용)", required = true, position = 6)
    private String purchaseLimitYn;
    @ApiModelProperty(value = "구매제한 > 타입 (O:1회, P:기간제한)", required = false, position = 7)
    private String purchaseLimitDuration;
    @ApiModelProperty(value = "구매제한 > 일자 - ?일", required = false, position = 8)
    private Integer purchaseLimitDay;
    @ApiModelProperty(value = "구매제한 > 개수 - ?개", required = false, position = 9)
    private Integer purchaseLimitCount;
    @ApiModelProperty(value = "판매된 수량 (개발예정)", required = true, position = 10)
    private int salesCount;
    @ApiModelProperty(value = "수수료 부과 기준 (정률:FR, 정액:FA)", required = true, position = 11)
    private String commissionType;
    @ApiModelProperty(value = "수수료(%) - 수수료부과기준이 정률이 아니면 null", required = false, position = 12)
    private BigDecimal commissionRate;
    @ApiModelProperty(value = "수수료(원) - 수수료부과기준이 정액이 아니면 null", required = false, position = 13)
    private Integer commissionPrice;
    @ApiModelProperty(value = "장바구니 담기 제한(Y:제한설정,N:제한없음)", required = true, position = 14)
    private String basketLimitYn;
    @ApiModelProperty(value = "제휴진입 구매제한 (Y:제한설정, N:제한없음)", required = true, position = 15)
    private String affiPurchaseLimitYn;
}
