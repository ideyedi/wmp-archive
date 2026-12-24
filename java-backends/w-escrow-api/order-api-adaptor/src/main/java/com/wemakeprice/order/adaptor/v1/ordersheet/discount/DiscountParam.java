package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Api(description = "장바구니/카드즉시할인 조회")
public class DiscountParam {

    @ApiModelProperty(notes = "상품번호", required = true)
    private long prodNo;
    @ApiModelProperty(value = "대카테고리", required = true)
    private int lcateCd;
    @ApiModelProperty(value = "중카테고리", required = true)
    private int mcateCd;
    @ApiModelProperty(value = "소카테고리", required = true)
    private int scateCd;
    @ApiModelProperty(value = "세카테고리", required = true)
    private int dcateCd;
    @ApiModelProperty(notes = "판매가", required = true)
    private long salePrice;
    @ApiModelProperty(notes = "SUM(주문수량)", required = true)
    private long salePriceQty;

    private Long totalAmount; // 모바일 전용..

    private List<DiscountOpt> discountOpts = new ArrayList<>();

    @JsonIgnore
    public long getTotalOriginPrice() {
        if(totalAmount != null){
            return totalAmount;
        }
        return discountOpts.stream().mapToLong(o -> o.getOptSalePrice() * o.getOptQty()).reduce(0L, Long::sum);
    }

    public static DiscountParam create(long prodNo, int lcateCd, int mcateCd, int scateCd, int dcateCd, long salePrice, long salePriceQty, List<DiscountOpt> discountOpts) {
        DiscountParam param = new DiscountParam();
        param.setProdNo(prodNo);
        param.setLcateCd(lcateCd);
        param.setMcateCd(mcateCd);
        param.setSalePrice(scateCd);
        param.setDcateCd(dcateCd);
        param.setSalePrice(salePrice);
        param.setSalePriceQty(salePriceQty);
        param.setDiscountOpts(discountOpts);
        return param;
    }
}