package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.HashMap;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;

@RunWith(MockitoJUnitRunner.class)
public class ProductCouponValidatorTest {
    @InjectMocks
    private ProductCouponValidator validator;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    @Test
    public void testValidation_expire_정상() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().withOrderDiscount(new OrderDiscount()).build();

        Map<Long, String> couponResponse = new HashMap<>();
        couponResponse.put(0L, Constants.Y);


        given(couponAdaptor.validateProdCoupon(any())).willReturn(couponResponse);

        validator.expireCheck(orderRequest);
    }

    @Test(expected = InvalidRequestParameterException.class)
    public void testValidation_expire_response_없음() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();

        given(couponAdaptor.validateProdCoupon(any())).willReturn(Collections.emptyMap());

        validator.expireCheck(orderRequest);
    }

    @Test(expected = InvalidRequestParameterException.class)
    public void testValidation_expire_response_N() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();

        Map<Long, String> couponResponse = new HashMap<>();
        couponResponse.put(0L, "1");
        given(couponAdaptor.validateProdCoupon(any())).willReturn(couponResponse);

        validator.expireCheck(orderRequest);
    }

    @Test
    public void testGetIsSupportWmp_Y_파트너지원_Y() {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setIsSupportWmp(Constants.Y);

        Etc etc = new Etc();
        etc.setCouponDiscountSupportYn(Constants.Y);

        assertThat(validator.getIsSupportWmp(orderDiscount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetIsSupportWmp_Y_wmp예외_Y() {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setIsSupportWmp(Constants.Y);
        orderDiscount.setIsSupportWmpExcept(Constants.Y);

        Etc etc = new Etc();
        etc.setCouponDiscountSupportYn(Constants.N);

        assertThat(validator.getIsSupportWmp(orderDiscount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetIsSupportWmp() {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setIsSupportWmp(Constants.Y);

        Etc etc = new Etc();
        etc.setCouponDiscountSupportYn(Constants.N);

        assertThat(validator.getIsSupportWmp(orderDiscount, etc)).isEqualTo(Constants.Y);
    }
}
