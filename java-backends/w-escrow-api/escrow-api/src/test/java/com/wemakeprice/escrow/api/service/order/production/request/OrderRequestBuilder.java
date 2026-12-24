package com.wemakeprice.escrow.api.service.order.production.request;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.builder.UserBuilder;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType;
import com.wemakeprice.order.discount.coupon.Coupon;
import com.wemakeprice.order.user.UserClassifyType;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class OrderRequestBuilder {
    private PaymentOrder paymentOrder = new PaymentOrder();

    private User user = new User();

    private List<OrderDiscount> orderDiscounts = ImmutableList.of();

    private ParentMethodCd parentMethodCd = ParentMethodCd.FREE;

    private UserAgentType userAgentType = UserAgentType.MWEB;

    private List<Prod> products = Lists.newArrayList();

    private List<Bundle> bundleList = Lists.newArrayList();

    private Payment payment = new Payment();

    private PaymentSeed paymentSeed = new PaymentSeed();

    private Purchase purchase = new Purchase();

    private JoinNonuserParam joinNonuserParam = new JoinNonuserParam();

    private List<Coupon> coupons = Lists.newArrayList();

    private PurchaseProdType purchaseProdType = new PurchaseProdType();

    public OrderRequest build() {
        paymentOrder.setUserAgentType(userAgentType);
        if (user.getMid() == null) {
            user.setMid(1231L);
        }
        paymentOrder.setUser(user);
        payment.setCashReceiptUsage(CashReceiptType.CashReceiptUsageType.RP.name());
        payment.setCashReceiptType(CashReceiptType.M.name());
        paymentOrder.setOrderDiscount(orderDiscounts);
        paymentOrder.setPayment(payment);
        paymentOrder.setPaymentSeed(paymentSeed);
        paymentOrder.setBundleList(bundleList);
        paymentOrder.setJoinNonuserParam(joinNonuserParam);
        paymentOrder.setPurchase(purchase);
        return OrderRequest.create(paymentOrder, products, purchaseProdType, coupons, new Membership());
    }

    public static OrderRequestBuilder anOrderRequest() {
        return new OrderRequestBuilder();
    }

    public OrderRequestBuilder withPaymentParentMethod(ParentMethodCd parentMethodCd) {
        payment.setParentMethodCd(parentMethodCd);
        return this;
    }

    public OrderRequestBuilder withPaymentMethodCd(String paymentMethodCd) {
        payment.setMethodCd(paymentMethodCd);
        return this;
    }

    public OrderRequestBuilder withProducts(Prod... products) {
        this.products = Lists.newArrayList(products);
        return this;
    }

    public OrderRequestBuilder withProducts(ProductBuilder... products) {
        this.products = Arrays.stream(products).map(ProductBuilder::build).collect(Collectors.toList());
        return this;
    }

    public OrderRequestBuilder withBundles(BundleBuilder... bundles) {
        this.bundleList = Arrays.stream(bundles).map(BundleBuilder::build).collect(Collectors.toList());
        return this;
    }

    public OrderRequestBuilder withUserAgentType(UserAgentType userAgentType) {
        this.userAgentType = userAgentType;
        return this;
    }

    public OrderRequestBuilder withOrderDiscount(OrderDiscount... orderDiscounts) {
        this.orderDiscounts = Lists.newArrayList(orderDiscounts);
        return this;
    }

    public OrderRequestBuilder withCoupons(Coupon... coupons) {
        this.coupons = Lists.newArrayList(coupons);
        return this;
    }

    public OrderRequestBuilder withUserClassify(UserClassifyType userClassify) {
        user.setUserClassify(userClassify.getCode());
        return this;
    }

    public OrderRequestBuilder withUser(UserBuilder user) {
        this.user = user.build();
        return this;
    }

    public OrderRequestBuilder withMid(long mid) {
        this.user.setMid(mid);
        return this;
    }

    public OrderRequestBuilder withUser(User user) {
        this.user = user;
        return this;
    }

    public OrderRequestBuilder withPayment(Payment payment) {
        this.payment = payment;
        return this;
    }

    public OrderRequestBuilder withPurchase(Purchase purchase) {
        this.purchase = purchase;
        return this;
    }

    public OrderRequestBuilder withJoinNonuserParam(JoinNonuserParam joinNonuserParam) {
        this.joinNonuserParam = joinNonuserParam;
        return this;
    }
}