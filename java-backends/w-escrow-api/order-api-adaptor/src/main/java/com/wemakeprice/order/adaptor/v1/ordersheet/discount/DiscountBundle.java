package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.ObjectUtils;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@Builder
public class DiscountBundle {
    @ApiModelProperty(value = "묶음상품 index (모바일 주문서에서 사용)")
    private int bundleKey;
    @ApiModelProperty(value = "상품할인정보")
    private List<DiscountProduct> discountProducts;
    @ApiModelProperty(value = "배송비할인정보")
    private List<CouponDiscount> couponShipList;
    @ApiModelProperty(notes = "배송비정책번호")
    private String shipPolicyNo;
    @ApiModelProperty(value = "배송비대상 상품정보(일반상품:상품번호,묶음상품:상품번호_상품번호 방식)")
    private String shipProdNo;
    @ApiModelProperty(value = "배송유형(PRD:상품별, BND:묶음배송)")
    private String bundleKind;
    @ApiModelProperty(value = "묶음상품금액")
    private long shipSalePrice;
    @ApiModelProperty(notes = "배송비")
    private long shipFee;
    @ApiModelProperty(value = "배송종류 (COND:조건부, FIXED:유료, FREE:무료)")
    private String shipType;
    @ApiModelProperty(value = "무료배송비조건금액")
    private long freeCondition;
    @ApiModelProperty(value = "선결제여부(Y:선결제,N:착불)")
    private String prepaymentYn;
    @ApiModelProperty(value = "차등설정(Y/N)")
    private String diffYn;
    @ApiModelProperty(value = "차등개수")
    private int diffCount;
    @ApiModelProperty(value = "차등부과 배송비")
    private long diffShipFee;

    public void addDiscountProducts(List<DiscountProduct> products) {
        if (ObjectUtils.isEmpty(discountProducts)) {
            discountProducts = products;
        } else {
            discountProducts.addAll(products);
        }
    }

    public List<DiscountProduct> getDiscountProducts() {
        return discountProducts == null ? Collections.emptyList() : discountProducts;
    }

    public List<CouponDiscount> getCouponShipList() {
        return couponShipList == null ? Collections.emptyList() : couponShipList;
    }

}
