package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static org.assertj.core.api.Assertions.assertThat;


public class OrderSheetDiscountRequestTest {

    @Test
    public void testGetBenefitOrderSetDto() {
        long mid = 900;
        long channelId = 10;
        OrderCouponParam orderCouponParam = new OrderCouponParam();
        orderCouponParam.setMid(mid);
        orderCouponParam.setAffiliateCd(channelId);
        orderCouponParam.setUserAgentType(UserAgentType.APP);
        List<OrderCoupon> items = Lists.newArrayList(
                anOrderCoupon().prodNo(100).lcateCd(1).mcateCd(2).scateCd(3).dcateCd(4).build(),
                anOrderCoupon().prodNo(200).build()
        );

        OrderSheetDiscountRequest request = OrderSheetDiscountRequest.create(
                orderCouponParam,
                items,
                null
        );

        BenefitForOrderSetDto result = request.getBenefitForOrderSetDto();
        assertThat(result.getMid()).isEqualTo(mid);
        assertThat(result.getChannelId()).isEqualTo(channelId);
        assertThat(result.getAgentType()).isEqualTo(UserAgentType.APP);
        assertThat(result.getBenefitForOrderByProdSetDtoList().size()).isEqualTo(2);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(0).getProdNo()).isEqualTo(100);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(0).getLcate()).isEqualTo(1);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(0).getMcate()).isEqualTo(2);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(0).getScate()).isEqualTo(3);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(0).getDcate()).isEqualTo(4);
        assertThat(result.getBenefitForOrderByProdSetDtoList().get(1).getProdNo()).isEqualTo(200);
    }
}