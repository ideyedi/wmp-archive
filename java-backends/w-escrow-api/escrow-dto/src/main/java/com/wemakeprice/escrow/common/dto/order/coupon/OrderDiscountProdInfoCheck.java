package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "카드사즉시할인대상상품정보")
public class OrderDiscountProdInfoCheck extends BaseModel {

    @ApiModelProperty(value = "대상상품", required = false, position = 4)
    private Long prodNo;
    @ApiModelProperty(value = "대분류", required = false, position = 5)
    private int lcateCd;
    @ApiModelProperty(value = "중분류", required = false, position = 6)
    private int mcateCd;
    @ApiModelProperty(value = "소분류", required = false, position = 7)
    private int scateCd;
    @ApiModelProperty(value = "세분류", required = false, position = 8)
    private int dcateCd;


}
