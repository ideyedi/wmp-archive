package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.green.web.client.header.UserAgentType;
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
@Api(description = "쿠폰유효성체크(Front용)")
public class OrderCouponDiscountCheckParam extends BaseModel {

    @ApiModelProperty(notes = "상품쿠폰유효성대상", required = false)
    private List<OrderCouponDiscountCheck> prodCouponCheck;
    @ApiModelProperty(notes = "배송비쿠폰유효성대상", required = false)
    private List<OrderCouponDiscountCheck> shipCouponCheck;
    @ApiModelProperty(notes = "상품/즉시할인유효성대상", required = false)
    private List<OrderCouponDiscountCheck> discountCheck;
    @ApiModelProperty(notes = "장바구니쿠폰유효성대상", required = false)
    private List<OrderCouponDiscountCheck> cartCouponCheck;
    @ApiModelProperty(notes = "카드사즉시할인유효성대상", required = false)
    private List<OrderCouponDiscountCheck> cardDiscountCheck;


    private long mid;
    private Long affiliateCd;
    private UserAgentType userAgentType;
    private String platform;

}
