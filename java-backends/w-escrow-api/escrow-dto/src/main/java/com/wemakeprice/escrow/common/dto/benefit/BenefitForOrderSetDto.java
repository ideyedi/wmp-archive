package com.wemakeprice.escrow.common.dto.benefit;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.green.web.client.header.UserAgentType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel("주문 쿠폰 조회 정보")
@Data
public class BenefitForOrderSetDto {
    @ApiModelProperty(value = "회원번호", required = true, position = 1)
    private long mid;

    @ApiModelProperty(value = "적용시스템(PC/APP/MWEB)", required = false, position = 9)
    private UserAgentType agentType;

    @ApiModelProperty(hidden = true)
    private String isCart = "";

    @ApiModelProperty(hidden = true)
    private String isCard = "";

    @ApiModelProperty(value = "제휴채널ID", required = false, position = 19)
    private Long channelId;

    private List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList;

    @ApiModelProperty(hidden = true)
    private List<String> exceptCommissionProdNoList;

    @ApiModelProperty(hidden = true)
    private List<String> allDealNoList;

    @ApiModelProperty(hidden = true)
    private List<String> allPromoNoList;

    /**
     * 검색용 쿠폰 데이터 조회를 위한 parameter
     **/
    @ApiModelProperty(hidden = true)
    private long startProdNo;

    @ApiModelProperty(hidden = true)
    private long endProdNo;
    /** 검색용 쿠폰 데이터 조회를 위한 parameter **/

    /**
     * 쿠폰/할인 유효성 검사 위한 parameter
     **/
    @ApiModelProperty(value = "발급번호", required = false, position = 3)
    private Long issueNo;

    @ApiModelProperty(value = "쿠폰번호", required = false, position = 5)
    private Integer couponNo;

    @ApiModelProperty(value = "즉시할인번호", required = false, position = 7)
    private Integer discountNo;

    private String directVisitCouponYn;

    /**
     * 쿠폰/할인 유효성 검사 위한 parameter
     **/

    public static BenefitForOrderSetDto create(long mid, int couponNo, long issueNo, int discountNo, List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList) {
        BenefitForOrderSetDto benefitForCouponDto = new BenefitForOrderSetDto();
        benefitForCouponDto.setMid(mid);
        benefitForCouponDto.setCouponNo(couponNo);
        benefitForCouponDto.setIssueNo(issueNo);
        benefitForCouponDto.setDiscountNo(discountNo);
        benefitForCouponDto.setBenefitForOrderByProdSetDtoList(benefitForOrderByProdSetDtoList);
        return benefitForCouponDto;
    }

    public static BenefitForOrderSetDto create(OrderDiscount orderDiscount, List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList) {
        BenefitForOrderSetDto benefitForOrderSetDto = new BenefitForOrderSetDto();
        benefitForOrderSetDto.setIssueNo(orderDiscount.getIssueNo());
        benefitForOrderSetDto.setCouponNo(orderDiscount.getCouponNo());
        benefitForOrderSetDto.setDiscountNo(orderDiscount.getDiscountNo());
        benefitForOrderSetDto.setBenefitForOrderByProdSetDtoList(benefitForOrderByProdSetDtoList);
        return benefitForOrderSetDto;
    }

    public static BenefitForOrderSetDto create(OrderDiscount orderDiscount, BenefitForOrderByProdSetDto benefitForOrderByProdSetDto) {
        return create(orderDiscount, Lists.newArrayList(benefitForOrderByProdSetDto));
    }
}
