package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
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
public class DiscountCouponValidatorTest {
    @InjectMocks
    private DiscountCouponValidator validator;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    @Test
    public void testExpireCheck() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();

        Map<Integer, String> returnHashMap = new HashMap<>();
        returnHashMap.put(0, "Y");
        given(couponAdaptor.validProdDiscount(any())).willReturn(returnHashMap);

        validator.expireCheck(orderRequest);
    }

    @Test(expected = InvalidRequestParameterException.class)
    public void testExpireCheck_fail() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();

        Map<Integer, String> returnHashMap = new HashMap<>();
        returnHashMap.put(0, "-");
        given(couponAdaptor.validProdDiscount(any())).willReturn(returnHashMap);

        validator.expireCheck(orderRequest);
    }

    @Test
    public void testGetSupportWmp_수수료지원_N() {
        OrderDiscount discount = new OrderDiscount();
        discount.setIsSupportWmp(Constants.N);

        Etc etc = new Etc();

        assertThat(validator.getSupportWmp(discount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetSupportWmp_상품즉시할인대상_파트너수수료부담_N() {
        OrderDiscount discount = new OrderDiscount();
        discount.setIsSupportWmp(Constants.Y);
        discount.setDiscountKind(OrderDiscountType.PROD_DISCOUNT.getCode());

        Etc etc = new Etc();
        etc.setProdDiscountSupportYn(Constants.Y);

        assertThat(validator.getSupportWmp(discount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetSupportWmp_상품즉시할인대상_적용예외_N() {
        OrderDiscount discount = new OrderDiscount();
        discount.setIsSupportWmp(Constants.Y);
        discount.setDiscountKind(OrderDiscountType.PROD_DISCOUNT.getCode());
        discount.setIsSupportWmpExcept(Constants.Y);

        Etc etc = new Etc();

        assertThat(validator.getSupportWmp(discount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetSupportWmp_제휴할인대상_파트너수수료부담_N() {
        OrderDiscount discount = new OrderDiscount();
        discount.setIsSupportWmp(Constants.Y);
        discount.setDiscountKind(OrderDiscountType.AFFI_DISCOUNT.getCode());

        Etc etc = new Etc();
        etc.setAffiDiscountSupportYn(Constants.Y);

        assertThat(validator.getSupportWmp(discount, etc)).isEqualTo(Constants.N);
    }

    @Test
    public void testGetSupportWmp_제휴즉시할인대상_적용예외_N() {
        OrderDiscount discount = new OrderDiscount();
        discount.setIsSupportWmp(Constants.Y);
        discount.setDiscountKind(OrderDiscountType.AFFI_DISCOUNT.getCode());
        discount.setIsSupportWmpExcept(Constants.Y);

        Etc etc = new Etc();

        assertThat(validator.getSupportWmp(discount, etc)).isEqualTo(Constants.N);
    }
}
