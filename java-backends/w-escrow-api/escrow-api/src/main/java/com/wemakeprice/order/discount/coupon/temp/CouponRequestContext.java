package com.wemakeprice.order.discount.coupon.temp;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import com.wemakeprice.order.user.UserClassifyType;
import lombok.Getter;
import lombok.ToString;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@ToString
public class CouponRequestContext {

    @Getter
    private List<DiscountParam> discountParams;

    @Getter
    private long mid;
    @Getter
    private Long affiliateCd;

    private UserAgentType userAgentType;

    private List<String> paymentMethodList;

    private UserClassifyType userClassifyType;

    private CouponRequestContext(List<DiscountParam> discountParams, long mid, Long affiliateCd, UserAgentType userAgentType, List<String> paymentMethodList, UserClassifyType userClassifyType) {
        this.discountParams = discountParams;
        this.mid = mid;
        this.affiliateCd = affiliateCd;
        this.userAgentType = userAgentType;
        this.paymentMethodList = paymentMethodList;
        this.userClassifyType = userClassifyType;
    }

    public static CouponRequestContext create(List<DiscountParam> discountParams, long mid, Long affiliateCd, UserAgentType userAgentType, List<String> paymentMethodList, UserClassifyType userClassifyType) {
        return new CouponRequestContext(discountParams, mid, affiliateCd, userAgentType, paymentMethodList, userClassifyType);
    }

    public static CouponRequestContext create(DiscountRequest discountRequest) {
        UserClassifyType userClassifyType = StringUtils.isNotEmpty(discountRequest.getUserClassifyType()) ? UserClassifyType.valueOf(discountRequest.getUserClassifyType()) : null;
        return new CouponRequestContext(discountRequest.getDiscountParams(), discountRequest.getMid(), discountRequest.getAffiliateCd(), discountRequest.getUserAgentType(), discountRequest.getCardPaymentMethodList(), userClassifyType);
    }

    private List<BenefitForOrderByProdSetDto> getBenefitForOrderByProdSetDtoList() {
        return discountParams.stream()
                .map(p -> BenefitForOrderByProdSetDto.create(p.getProdNo(), p.getLcateCd(), p.getMcateCd(), p.getScateCd(), p.getDcateCd())).collect(Collectors.toList());
    }

    /**
     * 쿠폰,즉시할인 조호를 위한 Param Setting
     */
    public BenefitForOrderSetDto getBenefitForOrderSetDto() {
        BenefitForOrderSetDto benefitForOrderSetDto = new BenefitForOrderSetDto();
        benefitForOrderSetDto.setMid(mid);
        benefitForOrderSetDto.setBenefitForOrderByProdSetDtoList(getBenefitForOrderByProdSetDtoList());
        benefitForOrderSetDto.setChannelId(affiliateCd);
        benefitForOrderSetDto.setAgentType(getUserAgentType());
        return benefitForOrderSetDto;

    }

    public UserClassifyType getUserClassifyType() {
        return userClassifyType;
    }

    public UserAgentType getUserAgentType() {
        return userAgentType;
    }

    public OrderCouponPaymentPolicy getOrderCouponPaymentPolicy() {
        return new OrderCouponPaymentPolicy(paymentMethodList);
    }

    public long getTotalSalePrice(List<Long> productNos) {
        if (CollectionUtils.isEmpty(productNos)) {
            return 0L;
        }

        return getCartDiscountByProductNos(productNos).stream()
                .map(DiscountParam::getTotalOriginPrice)
                .reduce(0L, Long::sum);
    }

    private List<DiscountParam> getCartDiscountByProductNos(List<Long> productNos) {
        return discountParams.stream().filter(c -> productNos.contains(c.getProdNo())).collect(Collectors.toList());
    }

    public static class SalePrice {
        @Getter
        private long salePrice;
        @Getter
        private long discountedSalePrice;

        public static SalePrice of(long salePrice, long discountedSalePrice) {
            SalePrice discount = new SalePrice();
            discount.salePrice = salePrice;
            discount.discountedSalePrice = discountedSalePrice;
            return discount;
        }
    }
}
