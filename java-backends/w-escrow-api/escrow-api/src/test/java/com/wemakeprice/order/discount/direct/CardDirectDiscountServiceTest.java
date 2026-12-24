package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.ProductDiscountRate;
import com.wemakeprice.escrow.common.dto.benefit.discount.ProductDiscountRates;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.builder.cart.CartOptionBuilder;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class CardDirectDiscountServiceTest {
    @InjectMocks
    private CardDirectDiscountService service;

    @Mock
    private DirectDiscountAdaptor directDiscountAdaptor;

    @Test
    public void testGetDiscount() throws Exception {

        DiscountOrderCardGetDto directCard = new DiscountOrderCardGetDto();
        directCard.setProductDiscountRates(ProductDiscountRates.create(Lists.newArrayList(
                ProductDiscountRate.of(1, 10),
                ProductDiscountRate.of(2, 5)
        )));

        DiscountParam param1 = DiscountParam.create(1, 0, 0, 0, 0, 100, 2, Lists.newArrayList(DiscountOpt.create(0,2,100)));
        DiscountParam param2 = DiscountParam.create(2, 0, 0, 0, 0, 1000, 1, Lists.newArrayList(DiscountOpt.create(0,1000,1)));
        DiscountParam param3 = DiscountParam.create(3, 0, 0, 0, 0, 200, 2, Lists.newArrayList(DiscountOpt.create(0,2,200)));

        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);

        given(couponRequestContext.getDiscountParams()).willReturn(Lists.newArrayList(param1, param2, param3));
        given(directDiscountAdaptor.getAvailableCardDiscount(any())).willReturn(Lists.newArrayList(directCard));

        List<DiscountOrderCardGetDto> result = service.getDiscounts(couponRequestContext);

        assertThat(result).containsExactly(directCard);
    }

    @Test
    public void testGetDiscount_적용가능상품없음() throws Exception {

        DiscountOrderCardGetDto directCard = new DiscountOrderCardGetDto();
        directCard.setProductDiscountRates(ProductDiscountRates.create(Lists.newArrayList(
                ProductDiscountRate.of(1, 10),
                ProductDiscountRate.of(2, 5)
        )));

        DiscountParam param1 = DiscountParam.create(10, 0, 0, 0, 0, 100, 2, Lists.newArrayList(DiscountOpt.create(0,2,100)));
        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);
        given(couponRequestContext.getDiscountParams()).willReturn(Lists.newArrayList(param1));
        given(directDiscountAdaptor.getAvailableCardDiscount(any())).willReturn(Lists.newArrayList(directCard));

        List<DiscountOrderCardGetDto> result = service.getDiscounts(couponRequestContext);

        assertThat(result).isEmpty();
    }

    @Test
    public void testGetDiscount_최소할인금액제한() throws Exception {

        DiscountOrderCardGetDto directCard = new DiscountOrderCardGetDto();
        directCard.setPurchaseMin(1500);
        directCard.setProductDiscountRates(ProductDiscountRates.create(Lists.newArrayList(
                ProductDiscountRate.of(1, 10),
                ProductDiscountRate.of(2, 5)
        )));

        DiscountParam param1 = DiscountParam.create(1, 0, 0, 0, 0, 100, 2, Lists.newArrayList(DiscountOpt.create(0,2,100)));
        DiscountParam param2 = DiscountParam.create(2, 0, 0, 0, 0, 1000, 1, Lists.newArrayList(DiscountOpt.create(0,2,100)));
        DiscountParam param3 = DiscountParam.create(3, 0, 0, 0, 0, 200, 2, Lists.newArrayList(DiscountOpt.create(0,2,100)));

        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);
        given(couponRequestContext.getDiscountParams()).willReturn(Lists.newArrayList(param1, param2, param3));

        given(directDiscountAdaptor.getAvailableCardDiscount(any())).willReturn(Lists.newArrayList(directCard));

        List<DiscountOrderCardGetDto> result = service.getDiscounts(couponRequestContext);

        assertThat(result).isEmpty();
    }

    private static CartOption aCartOption(long optSalePrice, int optQty) {
        return CartOptionBuilder.aCartOption().quantity(optQty).optSalePrice(optSalePrice).build();
    }
}