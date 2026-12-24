package com.wemakeprice.escrow.common.dto.benefit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("주문 쿠폰 조회 상품정보")
public class BenefitForOrderByProdSetDto {
    @ApiModelProperty(value = "상품번호", required = true, position = 1)
    private long prodNo;

    @ApiModelProperty(hidden = true)
    private int lcate;

    @ApiModelProperty(hidden = true)
    private int mcate;

    @ApiModelProperty(hidden = true)
    private int scate;

    @ApiModelProperty(hidden = true)
    private int dcate;

    @ApiModelProperty(hidden = true)
    private String partnerId;

    @ApiModelProperty(hidden = true)
    private String wmpSupportDiscountYn;

    @ApiModelProperty(hidden = true)
    private Long brandNo;

    @ApiModelProperty(hidden = true)
    private List<String> dealNoList;

    @ApiModelProperty(hidden = true)
    private List<String> promoNoList;

    /** 검색용 쿠폰 데이터 조회를 위한 parameter **/
    @ApiModelProperty(hidden = true)
    private String isNotExcept;
    /** 검색용 쿠폰 데이터 조회를 위한 parameter **/

    public static BenefitForOrderByProdSetDto create(long prodNo, int lcate, int mcate, int scate, int dcate){
        BenefitForOrderByProdSetDto benefitForOrderByProdSetDto = new BenefitForOrderByProdSetDto();
        benefitForOrderByProdSetDto.setProdNo(prodNo);
        benefitForOrderByProdSetDto.setLcate(lcate);
        benefitForOrderByProdSetDto.setMcate(mcate);
        benefitForOrderByProdSetDto.setScate(scate);
        benefitForOrderByProdSetDto.setDcate(dcate);
        return benefitForOrderByProdSetDto;
    }

    /**
     * 쿠폰 / 즉시할인 / 장바구니 할인에 대한 유효성 검증을 위하여,
     * 대상상품, 상품카테고리 정보를 Setting 한다.
     */
    public static BenefitForOrderByProdSetDto create(Prod product) {
        return create(product.getBasic().getProdNo(), product.getBasic().getLcateCd(), product.getBasic().getMcateCd(), product.getBasic().getScateCd(), product.getBasic().getDcateCd());
    }

    @JsonIgnore
    public List<Integer> getAllCategoryIds() {
        return Lists.newArrayList(lcate, mcate, scate, dcate);
    }

    public static BenefitForOrderByProdSetDto create(OrderCoupon item) {
        BenefitForOrderByProdSetDto benefitForOrderByProdSetDto = new BenefitForOrderByProdSetDto();
        benefitForOrderByProdSetDto.setProdNo(item.getProdNo());
        benefitForOrderByProdSetDto.setLcate(item.getLcateCd());
        benefitForOrderByProdSetDto.setMcate(item.getMcateCd());
        benefitForOrderByProdSetDto.setScate(item.getScateCd());
        benefitForOrderByProdSetDto.setDcate(item.getDcateCd());
        return benefitForOrderByProdSetDto;
    }
}
