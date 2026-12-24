package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import io.swagger.annotations.Api;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Created by we on 2017- 2- 14.
 */
@ToString
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@Api(description = "장바구니쿠폰/카드사즉시할인")
public class CouponDirectDiscountResponse extends BaseModel {

    // 장바구니쿠폰 정보
    private List<CouponOrderCartGetDto> couponCartOrderGetDtoList;

    // 카드사즉시할인 정보
    @Deprecated
    private List<DiscountOrderCardGetDto> discountOrderCardGetDtoList;
}
