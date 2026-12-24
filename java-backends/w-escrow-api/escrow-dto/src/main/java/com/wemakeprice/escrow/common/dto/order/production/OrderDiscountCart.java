package com.wemakeprice.escrow.common.dto.order.production;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.order.coupon.CanBeACoupon;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.COMMNA;

/**
 * Created by hoons on 2017. 7. 5..
 */
@Data
public class OrderDiscountCart implements CanBeACoupon {

    @ApiModelProperty(notes = "장바구니할인 순번", required = true)
    private long orderDiscountCartSeq;
    @ApiModelProperty(notes = "주문 할인번호", required = true)
    private long orderDiscountNo;
    @ApiModelProperty(notes = "구매번호", required = true)
    private long purchaseNo;
    @ApiModelProperty(notes = "주문 번호", required = true)
    private long orderNo;
    @ApiModelProperty(notes = "장바구니할인 적용상품 번호(구분자:,)", required = true)
    private String applyProdNo;
    @ApiModelProperty(notes = "장바구니할인 적용상품별 할인율(구분자:,)", required = true)
    private String applyProdRate;
    @ApiModelProperty(notes = "할인유형(none:사용안함,cart_coupon:장바구니쿠폰,card_discount:카드사즉시할인)", required = true)
    private String discountKind;
    @ApiModelProperty(notes = "할인번호", required = true)
    private Integer discountNo;
    @ApiModelProperty(notes = "쿠폰번호", required = true)
    private Integer couponNo;
    @ApiModelProperty(notes = "발급번호", required = true)
    private Long issueNo;
    @ApiModelProperty(notes = "쿠폰구분코드(RATE:정률,PRICE:정액)", required = true)
    private String discountType;
    public Integer getCouponNo() {
        return couponNo == null ? 0 : couponNo;
    }
    public Integer getDiscountNo() {
        return discountNo == null ? 0 : discountNo;
    }
    public Long getIssueNo() {
        return issueNo == null ? 0 : issueNo;
    }
    public Long getDiscountPrice() {
        return discountPrice == null ? 0 : discountPrice;
    }
    @ApiModelProperty(notes = "할인금액", required = true)
    private Long discountPrice;
    @ApiModelProperty(notes = "상품번호", required = true)
    private String prodNo;
    @ApiModelProperty(notes = "할인율", required = true)
    private String discountRate;
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;

    @JsonIgnore
    public OrderDiscountType getOrderDiscountType() {
        return OrderDiscountType.findByCode(getDiscountKind());
    }

    @JsonIgnore
    public boolean isApplyProductNo(Long applyProductNo) {
        return getApplyProdNos().contains(applyProductNo);
    }

    @JsonIgnore
    public Set<Long> getApplyProdNos() {
        if (getOrderDiscountType() == null) {
            return Collections.emptySet();
        }
        return Arrays.stream(getApplyProdNo().split(COMMNA))
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }

    @JsonIgnore
    @Override
    public boolean isCoupon() {
        OrderDiscountType orderDiscountType = getOrderDiscountType();
        return orderDiscountType != null && orderDiscountType.isCoupon();
    }
}