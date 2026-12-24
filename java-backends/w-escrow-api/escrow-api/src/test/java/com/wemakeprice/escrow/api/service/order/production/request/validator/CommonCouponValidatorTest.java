package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.dto.BooleanType;
import com.wemakeprice.order.discount.coupon.Coupon;
import com.wemakeprice.order.user.UserClassifyType;
import org.junit.Before;
import org.junit.Test;

import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CommonCouponValidatorTest {
    private CommonCouponValidator validator = new CommonCouponValidator();

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testValidate_정상_쿠폰의결제수단과_주문의결제수단동일() {
        String paymentMethod = "any";
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withPaymentMethodCd(paymentMethod)
                .withCoupons(coupon(paymentMethod))
                .build();

        validator.validate(request);
    }

    @Test
    public void testValidate_정상_결제요청_원더페이_쿠폰_카드() {
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withCoupons(coupon("CARD"))
                .withPaymentMethodCd(EasyPaymentMethodCd.WDPY.getCode())
                .build();

        validator.validate(request);
    }

    @Test
    public void testValidate_정상_원더페이쿠폰() {
        String paymentMethod = "any";

        Coupon coupon = coupon(paymentMethod);
        coupon.setWpayYn(BooleanType.Y);

        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withPaymentMethodCd(EasyPaymentMethodCd.WDPY.getCode())
                .withCoupons(coupon)
                .build();

        validator.validate(request);
    }

    @Test
    public void testValidate_실패_원더페이쿠폰() {
        String paymentMethod = "any";

        Coupon coupon = coupon(paymentMethod);
        coupon.setWpayYn(BooleanType.Y);

        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withPaymentMethodCd("card")
                .withCoupons(coupon)
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5240.getMessage());
    }

    @Test
    public void testValidate_실패_원더페이쿠폰_사업자() {
        String paymentMethod = EasyPaymentMethodCd.WDPY.getCode();
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withUser(anUser().userClassify(UserClassifyType.BUSINESS).build())
                .withPaymentMethodCd("paymentMethod")
                .withCoupons(coupon(paymentMethod))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5205.getMessage());
    }

    @Test
    public void testValidate_실패_쿠폰사용() {
        String paymentMethod = "any";
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withPaymentMethodCd(paymentMethod)
                .withCoupons(usedCoupon(paymentMethod))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.NOT_COUPON_USE.getMessage());
    }

    @Test
    public void testValidate_실패_결제요청_원더페이_쿠폰_삼성페이() {
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withCoupons(coupon(EasyPaymentMethodCd.WSPY.getCode()))
                .withPaymentMethodCd(EasyPaymentMethodCd.WDPY.getCode())
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5051.getMessage());
    }


    private Coupon usedCoupon(String paymentMethod) {
        return aCoupon(paymentMethod, true);
    }

    private Coupon coupon(String paymentMethod) {
        return aCoupon(paymentMethod, false);
    }

    private Coupon aCoupon(String paymentMethod, boolean used) {
        RemoteCoupon coupon = new RemoteCoupon();
        coupon.setPaymentMethod(paymentMethod);
        coupon.setIsCouponUse(used ? BooleanType.Y : BooleanType.N);
        return Coupon.create(coupon);
    }
}