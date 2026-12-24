package com.wemakeprice.escrow.common.dto.order.production;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.order.coupon.CanBeACoupon;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.UNDERLINE;

/**
 * Created by hoons on 2017. 4. 21..
 */
@Data
public class OrderDiscount implements CanBeACoupon {

    @ApiModelProperty(notes = "주문 할인번호", required = true)
    private Long orderDiscountNo;
    @ApiModelProperty(notes = "구매번호", required = true)
    private Long purchaseNo;
    @ApiModelProperty(notes = "묶음 번호", required = true)
    private Long bundleNo;
    @ApiModelProperty(notes = "주문 번호", required = true)
    private Long orderNo;
    @ApiModelProperty(notes = "상품 번호", required = true)
    private Long prodNo;
    @ApiModelProperty(notes = "배송정책번호(_가 있으면 배송비즉시할인적용)", required = true)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "배송비쿠폰 적용 상품번호(구분자:_)", required = true)
    private String shipProdNo;
    @ApiModelProperty(notes = "고객 아이디", required = true)
    private Long mid;
    @ApiModelProperty(notes = "할인유형(prod_coupon:상품쿠폰,ship_coupon:배송비쿠폰,prod_discount:상품즉시할인,affi_discount:제휴즉시할인)", required = true)
    private String discountKind;
    @ApiModelProperty(notes = "할인 번호", required = true)
    private Integer discountNo;
    @ApiModelProperty(notes = "쿠폰번호 ( discount_kind 가 _coupon 인 경우)", required = true)
    private Integer couponNo;
    @ApiModelProperty(notes = "쿠폰 발급 번호", required = true)
    private Long issueNo;
    @ApiModelProperty(notes = "적용 유형", required = true)
    private String applyType;
    @ApiModelProperty(notes = "쿠폰구분코드(RATE:정률, PRICE:정액)", required = true)
    private String discountType;
    @ApiModelProperty(notes = "할인율", required = true)
    private int discountRate;
    @ApiModelProperty(notes = "할인 금액", required = true)
    private Long discountPrice;
    @ApiModelProperty(notes = "최대할인금액", required = true)
    private int discountMax;
    @ApiModelProperty(notes = "최소구매금액", required = true)
    private int purchaseMin;
    @ApiModelProperty(notes = "위메프부담율", required = true)
    private int wmpChargeRate;
    @ApiModelProperty(notes = "위메프부담가격", required = true)
    private int wmpChargePrice;
    @ApiModelProperty(notes = "판매자 부담율", required = true)
    private int sellerChargeRate;
    @ApiModelProperty(notes = "판매자부담가격", required = true)
    private int sellerChargePrice;
    @ApiModelProperty(notes = "카드사 부담율", required = true)
    private int cardChargeRate;
    @ApiModelProperty(notes = "카드사 부담가격", required = true)
    private int cardChargePrice;
    @ApiModelProperty(notes = "기타부담율", required = true)
    private int etcChargeRate;
    @ApiModelProperty(notes = "기타 부담 가격", required = true)
    private int etcChargePrice;
    @ApiModelProperty(notes = "등록 일시")
    private String regDt;
    @ApiModelProperty(notes = "위메프지원여부(Y:지원,N:미지원)")
    private String isSupportWmp;
    @ApiModelProperty(notes = "진행주체(ADMIN, PARTNER)")
    private String provider;
    @ApiModelProperty(notes = "위메프 지원할인 적용제외 여부(Y:제외함,N:제외안함)")
    private String isSupportWmpExcept;
    @ApiModelProperty(notes = "정액 할인 금액")
    private Long discountUnitPrice;

    public String getIsSupportWmp() {
        return EscrowStringUtils.NVL(isSupportWmp, N);
    }

    public String getIsSupportWmpExcept() {
        return EscrowStringUtils.NVL(isSupportWmpExcept, N);
    }

    @JsonIgnore
    public OrderDiscountType getOrderDiscountType() {
        return OrderDiscountType.findByCode(getDiscountKind());
    }

    @JsonIgnore
    public boolean isSupportWmpExcept() {
        return Constants.isTrue(isSupportWmpExcept);
    }

    @JsonIgnore
    public List<Long> getTargetProductNos() {
        if(getOrderDiscountType() != OrderDiscountType.SHIP_COUPON) {
            return prodNo == null ? ImmutableList.of() : ImmutableList.of(prodNo);
        }
        return Arrays.stream(getShipProdNo().split(UNDERLINE)).map(Long::parseLong).collect(Collectors.toList());
    }

    @JsonIgnore
    public boolean isTargetProduct(Long productNo) {
        return getTargetProductNos().contains(productNo);
    }

    @JsonIgnore
    @Override
    public boolean isCoupon() {
        return getOrderDiscountType().isCoupon();
    }
}
