package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.COUPON_BUNDLE_KIND_BND;
import static com.wemakeprice.escrow.common.Constants.COUPON_BUNDLE_KIND_PRD;
import static com.wemakeprice.escrow.common.Constants.COUPON_SHIP_TITLE_BND;
import static com.wemakeprice.escrow.common.Constants.COUPON_SHIP_TITLE_PRD;
import static com.wemakeprice.escrow.common.Constants.COUPON_SHIP_TYPE_COND;
import static com.wemakeprice.escrow.common.Constants.PROD_PREPAYMENT_Y;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문서쿠폰정보배송정책")
public class OrderCouponShipNo extends BaseModel {
    @ApiModelProperty(notes = "배송비정책번호", required = true, position = 1)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "배송유형에 따른 상품가격(PRD:상품가격,BND:묶음상품가격)", required = true, position = 2)
    private long shipSalePrice;
    @ApiModelProperty(notes = "배송비", required = true, position = 3)
    private long shipFee;
    @ApiModelProperty(value = "배송종류 (COND:조건부, FIXED:유료, FREE:무료)", required = true, position = 4)
    private String shipType;
    @ApiModelProperty(value = "무료배송비조건금액", required = true, position = 5)
    private long freeCondition;

    @ApiModelProperty(value = "배송비대상 상품정보(일반상품:상품번호,묶음상품:상품번호_상품번호 방식)", required = true, position = 7)
    private String shipProdNo;
    @ApiModelProperty(value = "선결제여부(Y:선결제,N:착불)", required = true, position = 8)
    private String prepaymentYn;
    @ApiModelProperty(value = "차등수량원배송비", required = true, position = 9)
    private long diffShipFee;
    @ApiModelProperty(value = "차등수량여부(Y:사용,N:미사용)", required = true, position = 10)
    private String diffYn;
    @ApiModelProperty(value = "배송관련하여 Front에서 사용하는 Seq", required = true, position = 11)
    private int shipNoSeq;

    @ApiModelProperty(value = "할인,쿠폰 List정보", required = true, position = 12)
    private List<OrderCoupon> orderCouponList;
    @ApiModelProperty(value = "배송쿠폰정보 List정보", required = true, position = 13)
    private List<CouponOrderGetDto> couponShipList;

    public void setOrderCouponList(List<OrderCoupon> orderCouponList) {
        this.orderCouponList = orderCouponList;
    }

    @ApiModelProperty(notes = "배송유형(상품:PRD,묶음:BND)", required = true, position = 2)
    public String getBundleKind() {
        return isBundle() ? COUPON_BUNDLE_KIND_BND : COUPON_BUNDLE_KIND_PRD;
    }

    @ApiModelProperty(value = "배송비 문구 노출 배송유형(PRD:배송비, BND:묶음배송비)", required = true, position = 11)
    public String getShipTitle() {
        return isBundle() ? COUPON_SHIP_TITLE_BND : COUPON_SHIP_TITLE_PRD;
    }

    private boolean isBundle() {
        return orderCouponList.size() > 1;
    }

    @ApiModelProperty(value = "배송비노출여부", required = true, position = 6)
    public boolean isShipFeeDisplayFlag() {
        if (!PROD_PREPAYMENT_Y.equals(prepaymentYn)) {
            return false;
        }
        if (Constants.COUPON_SHIP_TYPE_FIXED.equals(getShipType())) {
            return true;
        }

        if (COUPON_SHIP_TYPE_COND.equals(getShipType()) && getFreeCondition() > getShipSalePrice()) {
            return true;
        }

        return false;
    }
}
