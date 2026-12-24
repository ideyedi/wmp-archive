package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.Constants;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static org.assertj.core.api.Assertions.assertThat;

public class OrderCouponBundleTest {
    @Test
    public void testBundle() {
        List<OrderCoupon> target = Lists.newArrayList(anOrderCoupon().prodNo(1).shipPolicyNo("100").shipFee(2000).build());

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getOrderCouponShipNoList().size()).isEqualTo(1);
        assertThat(result.getOrderCouponShipNoList().get(0).getShipProdNo()).isEqualTo("1");
        assertThat(result.getOrderCouponShipNoList().get(0).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_PRD);
        assertThat(result.getOrderCouponShipNoList().get(0).getOrderCouponList().get(0).getProdSeq()).isEqualTo(1);
        assertThat(result.getTotDlvAmt()).isEqualTo(2000);
        assertThat(result.getShipNoList()).containsExactly("100");
    }

    @Test
    public void testBundle_2개의_다른번들() {
        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().prodNo(1).shipPolicyNo("100").shipFee(2000).build(),
                anOrderCoupon().prodNo(2).shipPolicyNo("200").shipFee(4000).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getOrderCouponShipNoList().size()).isEqualTo(2);
        assertThat(result.getOrderCouponShipNoList().get(0).getOrderCouponList().get(0).getProdSeq()).isEqualTo(1);
        assertThat(result.getOrderCouponShipNoList().get(1).getOrderCouponList().get(0).getProdSeq()).isEqualTo(2);
        assertThat(result.getTotDlvAmt()).isEqualTo(6000);
        assertThat(result.getShipNoList()).containsExactly("100", "200");
    }

    @Test
    public void testBundle_2개의_다른번들_배송비후불() {
        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().prepaymentN().shipPolicyNo("100").shipFee(2000).build(),
                anOrderCoupon().shipPolicyNo("200").shipFee(4000).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getTotDlvAmt()).isEqualTo(4000);
    }

    @Test
    public void testBundle_동일번들() {
        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().bundle().shipPolicyNo("100").prodNo(900).shipFee(2000).build(),
                anOrderCoupon().bundle().shipPolicyNo("100").prodNo(901).shipFee(4000).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getOrderCouponShipNoList().size()).isEqualTo(1);
        assertThat(result.getOrderCouponShipNoList().get(0).getShipProdNo()).isEqualTo("900_901");
        assertThat(result.getOrderCouponShipNoList().get(0).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_BND);
        assertThat(result.getOrderCouponShipNoList().get(0).isShipFeeDisplayFlag()).isTrue();
        //동일번들이라면 배송비 금액이 같은것으로 생각되며, 현재 코드에는 첫번째 배송비 금액이 대표배송비
        assertThat(result.getTotDlvAmt()).isEqualTo(2000);
        assertThat(result.getShipNoList()).containsExactly("100");
    }

    @Test
    public void testBundle_동일번들_무료조건충족() {
        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().bundle().shipPolicyNo("100")
                        .shipType(Constants.COUPON_SHIP_TYPE_COND)
                        .freeCondition(11000)
                        .salePrice(10000)
                        .shipFee(2000).build(),
                anOrderCoupon().bundle().shipPolicyNo("100")
                        .salePrice(2000)
                        .shipFee(4000).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getOrderCouponShipNoList().size()).isEqualTo(1);
        assertThat(result.getOrderCouponShipNoList().get(0).isShipFeeDisplayFlag()).isFalse();
        //동일번들이라면 배송비 금액이 같은것으로 생각되며, 현재 코드에는 첫번째 배송비 금액이 대표배송비
        assertThat(result.getTotDlvAmt()).isEqualTo(0);
    }

    @Test
    public void testBundle_복합번들() {
        List<OrderCoupon> target = Lists.newArrayList(
                anOrderCoupon().bundle().shipPolicyNo("100").prodNo(900).shipFee(2000).build(),
                anOrderCoupon().bundle().shipPolicyNo("100").prodNo(901).shipFee(4000).build(),
                anOrderCoupon().shipPolicyNo("NO").prodNo(902).shipFee(1000).build(),
                anOrderCoupon().shipPolicyNo("NO").prodNo(903).shipFee(1000).build(),
                anOrderCoupon().bundle().shipPolicyNo("200").prodNo(904).shipFee(1000).build(),
                anOrderCoupon().bundle().shipPolicyNo("300").prodNo(905).shipFee(1000).build(),
                anOrderCoupon().bundle().shipPolicyNo("200").prodNo(906).shipFee(1000).build(),
                anOrderCoupon().shipPolicyNo("400").prodNo(907).shipFee(3000).build()
        );

        OrderCouponBundle result = OrderCouponBundle.create(target);
        assertThat(result.getOrderCouponShipNoList().size()).isEqualTo(6);
        assertThat(result.getOrderCouponShipNoList().get(0).getShipPolicyNo()).isEqualTo("100");
        assertThat(result.getOrderCouponShipNoList().get(0).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_BND);
        assertThat(result.getOrderCouponShipNoList().get(0).getOrderCouponList()).containsExactly(target.get(0), target.get(1));

        assertThat(result.getOrderCouponShipNoList().get(1).getShipPolicyNo()).isEqualTo("NO");
        assertThat(result.getOrderCouponShipNoList().get(2).getShipPolicyNo()).isEqualTo("NO");

        assertThat(result.getOrderCouponShipNoList().get(3).getShipPolicyNo()).isEqualTo("200");
        assertThat(result.getOrderCouponShipNoList().get(3).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_BND);
        assertThat(result.getOrderCouponShipNoList().get(3).getOrderCouponList()).containsExactly(target.get(4), target.get(6));

        assertThat(result.getOrderCouponShipNoList().get(4).getShipPolicyNo()).isEqualTo("300");
        assertThat(result.getOrderCouponShipNoList().get(4).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_PRD);
        assertThat(result.getOrderCouponShipNoList().get(4).getOrderCouponList()).containsExactly(target.get(5));

        assertThat(result.getOrderCouponShipNoList().get(5).getShipPolicyNo()).isEqualTo("400");
        assertThat(result.getOrderCouponShipNoList().get(5).getBundleKind()).isEqualTo(Constants.COUPON_BUNDLE_KIND_PRD);
        assertThat(result.getOrderCouponShipNoList().get(5).getOrderCouponList()).containsExactly(target.get(7));

        assertThat(result.getTotDlvAmt()).isEqualTo(9000);
        assertThat(result.getShipNoList()).containsExactly("100", "NO", "NO", "200", "300", "400");
    }

    @Test
    public void testEmpty() {
        OrderCouponBundle bundle = OrderCouponBundle.create(Collections.emptyList());
        assertThat(bundle.getOrderCouponShipNoList()).isEmpty();
        assertThat(bundle.getTotDlvAmt()).isZero();
        assertThat(bundle.getShipNoList()).isEmpty();

        assertThat(bundle.getProdNos()).isEmpty();
    }
}