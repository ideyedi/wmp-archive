package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.CouponTypePolicy;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.support.dto.BooleanType;
import com.wemakeprice.order.discount.DiscountCalculateType;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;

import static com.wemakeprice.escrow.common.Constants.COUPON_SHIP_TYPE_COND;
import static com.wemakeprice.escrow.common.Constants.COUPON_SHIP_TYPE_FREE;
import static org.assertj.core.api.Assertions.assertThat;


public class CouponOrderGetDtoCalculatorTest {

    @Test
    public void test_calculate_product_rate() {
        long totalSalePrice = 1000;
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponType(CouponTypePolicy.PROD.getCode());
        coupon.setDiscountType(DiscountCalculateType.RATE.getCode());
        coupon.setDiscountRate(10);

        OrderCoupon order = new OrderCoupon();
        order.setSalePrice(totalSalePrice);
        order.setSalePriceQty(1);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(100);
    }

    @Test
    public void test_calculate_product_최소조건미만() {
        long totalSalePrice = 1000;
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponType(CouponTypePolicy.PROD.getCode());
        coupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        coupon.setPurchaseMin(1001);
        coupon.setDiscountPrice(200);

        OrderCoupon order = new OrderCoupon();
        order.setSalePrice(totalSalePrice);
        order.setSalePriceQty(1);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_product_할인액이_상품조건보다_크다() {
        long totalSalePrice = 1000;
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponType(CouponTypePolicy.PROD.getCode());
        coupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        coupon.setDiscountPrice(1001);

        OrderCoupon order = new OrderCoupon();
        order.setSalePrice(totalSalePrice);
        order.setSalePriceQty(1);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship() {
        int shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(2000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(2000);
    }

    @Test
    public void test_calculate_ship_최소조건허용안됨() {
        int shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(2000);
        coupon.setPurchaseMin(2000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_선결제아님() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(1000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_할인금액이_배송비보다큼() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(2001);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_무료() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(1000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());
        order.setShipType(COUPON_SHIP_TYPE_FREE);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_조건부무료() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(1000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());
        order.setShipType(COUPON_SHIP_TYPE_COND);
        order.setShipSalePrice(3000);
        order.setFreeCondition(2000);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_조건부무료_아님() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(1000);

        OrderCoupon order = new OrderCoupon();
        order.setShipFee(shipFee);
        order.setPrepaymentYn(BooleanType.Y.getCode());
        order.setShipSalePrice(10000);
        order.setFreeCondition(15000);

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(1000);
    }

    @Test
    public void test_calculate_ship_차등부과() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(1000);

        OrderCoupon order = new OrderCoupon();
        order.setDiffYn(BooleanType.Y.getCode());
        order.setDiffShipFee(shipFee);
        order.setShipFee(1500);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(1000);
    }

    @Test
    public void test_calculate_ship_차등부과_할인액이_기본배송비보다크다() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(2001);

        OrderCoupon order = new OrderCoupon();
        order.setDiffYn(BooleanType.Y.getCode());
        order.setDiffShipFee(shipFee);
        order.setShipFee(3000);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @Test
    public void test_calculate_ship_차등부과_할인액이_실제배송비보다크다() {
        long shipFee = 2000;
        CouponOrderGetDto coupon = shipPriceCoupon(3001);

        OrderCoupon order = new OrderCoupon();
        order.setDiffYn(BooleanType.Y.getCode());
        order.setDiffShipFee(shipFee);
        order.setShipFee(3000);
        order.setPrepaymentYn(BooleanType.Y.getCode());

        long result = CouponOrderGetDtoCalculator.calculate(coupon, order);
        assertThat(result).isEqualTo(0);
    }

    @NotNull
    private CouponOrderGetDto shipPriceCoupon(int discountPrice) {
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponType(CouponTypePolicy.SHIP.getCode());
        coupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        coupon.setDiscountPrice(discountPrice);
        return coupon;
    }
}