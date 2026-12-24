package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@Builder
public class DiscountProduct {
    @ApiModelProperty(notes = "상품번호")
    private long prodNo;
    @ApiModelProperty(notes = "상품명")
    private String prodNm;
    @ApiModelProperty(value = "썸네일이미지(70x70)")
    private String imgUrl;
    @ApiModelProperty(notes = "판매가")
    private long salePrice;
    @ApiModelProperty(notes = "SUM(주문수량)")
    private long salePriceQty;
    @ApiModelProperty(notes = "상품유형")
    private ProductType productType;
    @ApiModelProperty(value = "대카테고리")
    private int lcateCd;
    @ApiModelProperty(value = "중카테고리")
    private int mcateCd;
    @ApiModelProperty(value = "소카테고리")
    private int scateCd;
    @ApiModelProperty(value = "세카테고리")
    private int dcateCd;
    @ApiModelProperty(value = "파트너ID")
    private String partnerId;

    // 할인 정보
    @ApiModelProperty(value = "상품기본쿠폰정보")
    private List<CouponDiscount> couponProdBasicList;
    @ApiModelProperty(value = "상품추가쿠폰정보")
    private List<CouponDiscount> couponProdAddList;
    @ApiModelProperty(value = "즉시할인(상품,제휴)")
    private List<DirectDiscount> directProdList;

    @ApiModelProperty(value = "판매가 * SUM(주문수량)")
    public long getTotalSalePrice() {
        if (CollectionUtils.isEmpty(discountOptList)) {
            return salePrice * salePriceQty;
        }

        return discountOptList.stream().map(opt -> opt.getOptSalePrice() * opt.getOptQty())
                .reduce(0L, Long::sum);
    }

    public List<CouponDiscount> getCouponProdBasicList() {
        return couponProdBasicList == null ? Collections.emptyList() : couponProdBasicList;
    }

    public List<CouponDiscount> getCouponProdAddList() {
        return couponProdAddList == null ? Collections.emptyList() : couponProdAddList;
    }

    @ApiModelProperty(value = "옵션")
    private List<DiscountOpt> discountOptList;
}
