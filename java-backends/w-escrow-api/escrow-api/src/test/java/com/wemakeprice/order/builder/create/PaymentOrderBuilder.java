package com.wemakeprice.order.builder.create;

import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.Refund;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentOrderBuilder {
    private List<OrderDiscount> orderDiscount;
    private OrderDiscountCart orderDiscountCart;
    private List<Bundle> bundles;
    private Payment payment = new Payment();

    private Long mid = 1L;
    private String utmTerm = "";
    private Long affiliateCd = 1234L;

    private UserAgentType userAgentType;

    private PgMobileSetAuth pgMobileSetAuth;

    private User user;

    private Refund refund;

    public static PaymentOrderBuilder aPaymentOrder() {
        return new PaymentOrderBuilder();
    }

    public PaymentOrder build() {
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setOrderDiscount(orderDiscount);
        paymentOrder.setOrderDiscountCart(orderDiscountCart);
        paymentOrder.setPurchase(new Purchase());
        paymentOrder.getPurchase().setMid(mid);
        paymentOrder.setPayment(payment);
        paymentOrder.setBundleList(bundles);
        paymentOrder.setUtmTerm(utmTerm);
        paymentOrder.setAffiliateCd(affiliateCd);
        paymentOrder.setUserAgentType(userAgentType);
        paymentOrder.setPgMobileSetAuth(pgMobileSetAuth);
        paymentOrder.setUser(user);
        paymentOrder.setRefund(refund);
        return paymentOrder;
    }

    public PaymentOrderBuilder withOrderDiscounts(OrderDiscountBuilder... orderDiscounts) {
        this.orderDiscount = Arrays.stream(orderDiscounts).map(OrderDiscountBuilder::build).collect(Collectors.toList());
        return this;
    }

    public PaymentOrderBuilder withOrderDiscountCart(OrderDiscountCartBuilder orderDiscountCart) {
        this.orderDiscountCart = orderDiscountCart.build();
        return this;
    }

    public PaymentOrderBuilder withMid(long mid) {
        this.mid = mid;
        return this;
    }

    public PaymentOrderBuilder withBundles(BundleBuilder... bundles) {
        this.bundles = Arrays.stream(bundles).map(BundleBuilder::build).collect(Collectors.toList());
        return this;
    }

    public PaymentOrderBuilder withBundles(Bundle... bundles) {
        this.bundles = Lists.newArrayList(bundles);
        return this;
    }

    public PaymentOrderBuilder withPayment(PaymentBuilder payment) {
        this.payment = payment.build();
        return this;
    }

    public PaymentOrderBuilder withUtmTerm(String utmTerm) {
        this.utmTerm = utmTerm;
        return this;
    }

    public PaymentOrderBuilder withUserAgent(UserAgentType userAgent) {
        this.userAgentType = userAgent;
        return this;
    }

    public PaymentOrderBuilder withPgMobileSetAuth(PgMobileSetAuth pgMobileSetAuth) {
        this.pgMobileSetAuth = pgMobileSetAuth;
        return this;
    }

    public PaymentOrderBuilder withUser(User user) {
        this.user = user;
        return this;
    }

    public PaymentOrderBuilder withRefund(Refund refund) {
        this.refund = refund;
        return this;
    }
}
