package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "쿠폰즉시할인_유효성체크_대상정보")
public class OrderCouponDiscountCheck extends BaseModel {

    @ApiModelProperty(value = "발급번호", required = false, position = 1)
    private long issueNo;
    @ApiModelProperty(value = "쿠폰번호", required = false, position = 2)
    private int couponNo;
    @ApiModelProperty(value = "즉시할인번호", required = false, position = 3)
    private int discountNo;
    @ApiModelProperty(value = "대상상품", required = false, position = 4)
    private List<Long> prodNoList;
    @ApiModelProperty(value = "대분류", required = false, position = 5)
    private int lcateCd;
    @ApiModelProperty(value = "중분류", required = false, position = 6)
    private int mcateCd;
    @ApiModelProperty(value = "소분류", required = false, position = 7)
    private int scateCd;
    @ApiModelProperty(value = "세분류", required = false, position = 8)
    private int dcateCd;
    @ApiModelProperty(value = "카드사즉시할인 대상상품", required = false, position = 9)
    private List<OrderDiscountProdInfoCheck> orderDiscountProdInfoCheckList;



}
