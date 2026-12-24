package com.wemakeprice.escrow.api.service.order.production.request;

import com.google.common.base.MoreObjects;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPrice;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.order.create.PurchaseStep;
import com.wemakeprice.order.discount.coupon.Coupon;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.realtime.WmpPartnerPriceCreator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Delegate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
@Setter
public class OrderRequest {
    @Delegate
    private PaymentOrder paymentOrder;

    private Products products;

    private PurchaseProdType purchaseProdType;

    private List<WmpPartnerPrice> wmpPartnerPriceList;

    private List<Coupon> couponInfoCheckList;

    private final TotalOrderPrice totalOrderPrice = new TotalOrderPrice(); //주문금액 검증용

    private String wasOrderDt;

    private PurchaseStep purchaseStep = new PurchaseStep();

    private Membership membership;

    private String appNm;

    private boolean pgApproved = false;

    public static OrderRequest create(PaymentOrder paymentOrder, List<Prod> productList, PurchaseProdType purchaseProdType
            , List<Coupon> couponInfoCheckList, Membership membership) {

        Products products = Products.create(productList);

        OrderRequest result = new OrderRequest();
        result.paymentOrder = paymentOrder;
        result.products = products;
        result.purchaseProdType = purchaseProdType;
        result.couponInfoCheckList = couponInfoCheckList;
        result.membership = membership;
        result.appNm = OrderLogicUtil.getAppName();

        /** 실시간 가격 체크 가격정보 세팅 **/
        result.wmpPartnerPriceList = WmpPartnerPriceCreator.from(paymentOrder, products);
        result.wasOrderDt = DateTimeUtils.getToday();   //주문일시 was 시간 purchase.order_dt 에 저장함.
        return result;
    }

    public long getTotalProductCouponPrice() {
        return getTotalPrice(getProductCoupons());
    }

    public long getTotalShipCouponPrice() {
        return getTotalPrice(getShipCoupons());
    }

    public long getDiscountPrice() {
        return getTotalPrice(getDiscountCoupons());
    }

    private long getTotalPrice(List<OrderDiscount> orderDiscounts) {
        return orderDiscounts.stream()
                .map(OrderDiscount::getDiscountPrice)
                .reduce(0L, Long::sum);
    }

    public List<OrderDiscount> getProductCoupons() {
        return getCouponsWithPredicate(d -> d.getOrderDiscountType() == OrderDiscountType.PROD_COUPON);
    }

    public List<OrderDiscount> getShipCoupons() {
        return getCouponsWithPredicate(d -> d.getOrderDiscountType() == OrderDiscountType.SHIP_COUPON);
    }

    public List<OrderDiscount> getDiscountCoupons() {
        return getCouponsWithPredicate(d -> d.getOrderDiscountType().isDiscount());
    }


    private List<OrderDiscount> getCouponsWithPredicate(Predicate<OrderDiscount> predicate) {
        return paymentOrder.getOrderDiscount().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public Map<Long, OrderProd> getOrderProdListMap() {
        return paymentOrder.getBundleList().stream()
                .flatMap(p -> p.getOrderProdList().stream())
                .collect(Collectors.toMap(OrderProd::getProdNo, Function.identity()));
    }

    public OrderProd getTargetOrderProd(OrderDiscount orderDiscount) {
        return getTargetOrderProd(orderDiscount.getProdNo());
    }

    public OrderProd getTargetOrderProd(Long productNo) {
        return getOrderProdListMap().get(productNo);
    }

    public Bundle getTargetBundle(String shipPolicyNo) {
        return getBundleList().stream().filter(p -> p.getShipPolicyNo().equals(shipPolicyNo)).findFirst().orElse(null);
    }

    public boolean isCartLimit() {
        return products.isCartLimit();
    }

    public boolean isContainNpuRpuProduct() {
        return products.isContainNpuRpuProduct();
    }

    public long getMid() {
        return getUser().getMid();
    }

    public Map<Long, Prod> getProdMapApi() {
        return products.map();
    }

    public Prod getProduct(Long productNo) {
        return products.get(productNo);
    }

    public Coupon getCouponInfoCheck(OrderDiscount orderDiscount) {
        return couponInfoCheckList.stream()
                .filter(c -> c.getCouponNo() == orderDiscount.getCouponNo() && c.getIssueNo() == orderDiscount.getIssueNo())
                .findFirst().orElseThrow(() -> new InvalidRequestParameterException(EscrowApiResult.NOT_COUPON_USE, EscrowApiResult.NOT_COUPON_USE.getMessage()));
    }

    public Coupon getCoupon(OrderDiscountCart orderDiscountCart) {
        return couponInfoCheckList.stream()
                .filter(c -> c.getCouponNo() == orderDiscountCart.getCouponNo() && c.getIssueNo() == orderDiscountCart.getIssueNo())
                .findFirst().orElseThrow(() -> new InvalidRequestParameterException(EscrowApiResult.NOT_COUPON_USE, EscrowApiResult.NOT_COUPON_USE.getMessage()));
    }

    private List<OrderDiscount> getTargetOrderDiscount(OrderProd orderProd) {
        return getCouponsWithPredicate(d -> d.isTargetProduct(orderProd.getProdNo()));
    }

    public boolean isDirectVisitCouponUsed(OrderProd orderProd) {
        Optional<Coupon> cartCoupon = getProductApplyCartCoupon(orderProd.getProdNo());
        if (cartCoupon.isPresent() && cartCoupon.get().isDirectVisit()) {
            return true;
        }

        List<OrderDiscount> targetOrderDiscount = getTargetOrderDiscount(orderProd);
        return targetOrderDiscount.stream()
                .filter(d -> !d.getOrderDiscountType().isDiscount())
                .anyMatch(d -> getCouponInfoCheck(d).isDirectVisit());
    }

    private Optional<Coupon> getProductApplyCartCoupon(Long productNo) {
        if (!getOrderDiscountCart().isApplyProductNo(productNo) || getOrderDiscountCart().getOrderDiscountType().isDiscount()) {
            return Optional.empty();
        }

        return Optional.of(getCoupon(getOrderDiscountCart()));
    }

    public List<OrderProd> getOrderProds() {
        return getPaymentOrder().getBundleList().stream()
                .flatMap(o -> o.getOrderProdList().stream())
                .collect(Collectors.toList());
    }

    public void addStep(PurchaseStep.Step step) {
        purchaseStep.addStep(step);
    }

    public boolean isProcessed(PurchaseStep.Step step) {
        return purchaseStep.isProcessed(step);
    }

    public boolean isNotExpProduct() {
        return !products.isContainExpProduct();
    }

    public boolean isWStyleApp() {
        return WmpAppName.W_Style.equals(this.appNm);
    }

    @Override
    public String toString(){
        return MoreObjects.toStringHelper(this)
                .add("purchaseProdType", purchaseProdType)
                .add("orderDiscount", paymentOrder.getOrderDiscount())
                .add("orderDiscountCart", paymentOrder.getOrderDiscountCart())
                .add("bundles", paymentOrder.getBundleList())
                .toString();
    }
}
