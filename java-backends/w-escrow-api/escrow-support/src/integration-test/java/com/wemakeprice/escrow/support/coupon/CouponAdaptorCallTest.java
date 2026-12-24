package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.dto.BooleanType;
import org.assertj.core.util.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {CouponAdaptor.class})
@Import(RemoteCouponConfiguration.class)
@ActiveProfiles({"restapi", "test"})
public class CouponAdaptorCallTest {
    @Autowired
    private CouponAdaptor couponAdaptor;

    @Test
    @Ignore
    public void testUse() {
        couponAdaptor.use(1L, Lists.newArrayList(new RemoteCouponUse(2, 2L, 330L),
                new RemoteCouponUse(4, 4L, 330L), new RemoteCouponUse(2, 2L, 330L)));
    }

    @Test
    public void testGetCoupons() {
        int couponNo = 3886;
        long issueNo = 5333163L;
        List<RemoteCoupon> result = couponAdaptor.getCoupons(Lists.newArrayList(RemoteCouponRequest.of(couponNo, issueNo)));

        assertThat(result.size()).isEqualTo(1);

        RemoteCoupon coupon = result.get(0);
        assertThat(coupon.getCouponNo()).isEqualTo(couponNo);
        assertThat(coupon.getIssueNo()).isEqualTo(issueNo);
        assertThat(coupon.getApplyType()).isEqualTo(RemoteApplyType.ADD);
        assertThat(coupon.getDiscountType()).isEqualTo(RemoteDiscountCalculateType.RATE);
        assertThat(coupon.getDiscountPrice()).isZero();
        assertThat(coupon.getDiscountRate()).isEqualTo(10);
        assertThat(coupon.getDiscountMax()).isEqualTo(99999990);
        assertThat(coupon.getPurchaseMin()).isEqualTo(1);
        assertThat(coupon.getWmpChargeRate()).isEqualTo(100);
        assertThat(coupon.getSellerChargeRate()).isZero();
        assertThat(coupon.getPaymentMethod()).isEmpty();
        assertThat(coupon.getIsSupportWmp()).isEqualTo(BooleanType.Y);
        assertThat(coupon.getIsSupportWmpExcept()).isEqualTo(BooleanType.N);
        assertThat(coupon.getWpayYn()).isEqualTo(BooleanType.N);
        assertThat(coupon.getFirstBuyLimit()).isEqualTo(RemoteUseRestrictionType.NO_LIMIT);
    }
}
