package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import static java.util.Comparator.comparing;
import static java.util.Comparator.reverseOrder;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DiscountApplication {

    public List<DiscountAppliedProduct> createMaximumDiscountProducts(PaymentMethodDto paymentMethod
            , List<DiscountBundle> discountBundles, CouponDiscountContext context) {

        List<DiscountProduct> discountProducts = new ArrayList<>();
        for (DiscountBundle discountBundle : discountBundles) {
            discountProducts.addAll(discountBundle.getDiscountProducts());
        }

        return discountProducts.stream()
            // 판매가격 높은 순으로 정렬
            .sorted(comparing(DiscountProduct::getTotalSalePrice, reverseOrder()))
            .map(product -> getDiscountsByProduct(paymentMethod, product, context))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    public List<DiscountAppliedBundle> createMaximumDiscountBundles(PaymentMethodDto paymentMethod
            , List<DiscountBundle> discountBundles, CouponDiscountContext context) {

        return discountBundles.stream()
            // 배송비 높은 순으로 정렬
            .sorted(comparing(DiscountBundle::getShipFee, reverseOrder()))
            .map(bundle -> getDiscountsByShipping(paymentMethod, bundle, context))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    public DiscountAppliedCart createMaximumDiscountCart(PaymentMethodDto paymentMethod
        , List<CouponDiscount> cartDiscounts, CouponDiscountContext context, List<DiscountAppliedProduct> discountedProducts) {

        Optional<DiscountAppliedCart> maxCartDiscount = cartDiscounts.stream()
            .map(discount -> getDiscountsByCart(paymentMethod, discount, context, discountedProducts))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .max( // 할인 가격이 높고, 할인 가격이 같다면 남은 유효기간이 짧은게 우선, 유효기간도 같다면 쿠폰번호가 빠른순서
                comparing(DiscountAppliedCart::getTotalDiscountAmt)
                    .thenComparing(DiscountAppliedCart::getValidSecond, reverseOrder())
                    .thenComparing(DiscountAppliedCart::getCouponNoPriority, reverseOrder())
            );

        // 쿠폰 사용 처리
        maxCartDiscount.ifPresent(discountedCart -> context.useCoupon(discountedCart.getCartDiscount()));

        return maxCartDiscount.orElse(null);
    }

    /**
     * 상품에 적용 가능한 가장 높은 할인 케이스를 리턴
     *
     * @param paymentMethod
     * @param discountProduct
     * @param context
     * @return
     */
    private Optional<DiscountAppliedProduct> getDiscountsByProduct(PaymentMethodDto paymentMethod
            , DiscountProduct discountProduct, CouponDiscountContext context) {

        List<DiscountAppliedProduct> productDiscounts = new ArrayList<>();
        Arrays.asList(
                new DirectDiscountApplier(),
                new CouponDiscountApplier(),
                new PartnerDirectDiscountApplier())
            .forEach(applier -> applier.apply(paymentMethod, discountProduct, context)
                .ifPresent(productDiscounts::add));

        Optional<DiscountAppliedProduct> maxProductDiscount = productDiscounts.stream()
            .max(comparing(DiscountAppliedProduct::getApplyPriority));

        if (maxProductDiscount.isPresent()) {
            // 쿠폰 사용 처리
            context.useCoupon(maxProductDiscount.get().getProdBasicDiscount());
            context.useCoupon(maxProductDiscount.get().getProdAddDiscount());

        } else { // 할인되는 쿠폰이 없어도 장바구니 계산을 위해 할인없는 상품 리턴
            maxProductDiscount = Optional.of(DiscountAppliedProduct.create(discountProduct));
        }

        return maxProductDiscount;
    }

    /**
     * 배송정책(번들)에 적용 가능한 가장 할인액이 큰 배송비 쿠폰을 리턴
     *
     * @param paymentMethod
     * @param discountBundle
     * @param context
     * @return
     */
    private Optional<DiscountAppliedBundle> getDiscountsByShipping(PaymentMethodDto paymentMethod
            , DiscountBundle discountBundle, CouponDiscountContext context) {

        List<DiscountAppliedBundle> shippingDiscounts = discountBundle.getCouponShipList().stream()
            .filter(context::isNotUse)
            .filter(paymentMethod::available)
            .map(discount -> DiscountAppliedBundle.create(discountBundle.getBundleKey(), discount))
            .collect(Collectors.toList());

        // 할인 가격이 높고, 할인 가격이 같다면 남은 유효기간이 짧은게 우선, 유효기간도 같다면 쿠폰번호가 빠른순서
        Optional<DiscountAppliedBundle> maxShippingDiscount = shippingDiscounts.stream()
            .max(
                comparing(DiscountAppliedBundle::getTotalDiscountAmt)
                    .thenComparing(DiscountAppliedBundle::getValidSecond, reverseOrder())
                    .thenComparing(DiscountAppliedBundle::getCouponNoPriority, reverseOrder())
            );

        // 쿠폰 사용 처리
        maxShippingDiscount.ifPresent(discountedShipping -> context.useCoupon(discountedShipping.getShippingDiscount()));

        return maxShippingDiscount;
    }

    /**
     * 장바구니 쿠폰 가격 계산
     * 상품총금액 = (상품금액 * 수량) - 상품할인
     * 상품총금액이 500원 미만인 경우 적용대상에서 제외
     * 상품총금액이 최소금액보다 작을 경우 적용대상에서 제외
     *
     * @param paymentMethod
     * @param cartDiscount
     * @param context
     * @param discountedProducts
     * @return
     */
    private Optional<DiscountAppliedCart> getDiscountsByCart(PaymentMethodDto paymentMethod
            , CouponDiscount cartDiscount, CouponDiscountContext context, List<DiscountAppliedProduct> discountedProducts) {

        if (!(context.isNotUse(cartDiscount) && paymentMethod.available(cartDiscount))) {
            return Optional.empty();
        }

        long totalPrice = 0L;
        for (Long prodNo : cartDiscount.getProdNoList()) {
            for (DiscountAppliedProduct discountedProduct : discountedProducts) {
                if (!prodNo.equals(discountedProduct.getProdNo())) {
                    continue;
                }

                long prodPrice = discountedProduct.getTotalSalePrice() - discountedProduct.getTotalDiscountAmt();
                if (prodPrice >= 500) { // 상품 총 금액이 500원 미만일 경우 적용 대상에서 제외
                    totalPrice += prodPrice;
                }
            }
        }

        if (totalPrice < 500 || totalPrice < cartDiscount.getPurchaseMin()) {
            return Optional.empty();
        }
        return Optional.of(DiscountAppliedCart.create(cartDiscount, totalPrice));
    }
}
