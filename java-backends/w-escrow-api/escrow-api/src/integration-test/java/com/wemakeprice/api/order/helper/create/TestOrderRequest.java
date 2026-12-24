package com.wemakeprice.api.order.helper.create;

import com.wemakeprice.api.order.helper.create.fixture.*;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.certicate.Certicate;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.*;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;
import java.util.Objects;

public class TestOrderRequest {
    private CartResponse orderSheet;
    private PaymentSeed paymentSeed;
    private Payment payment;
    private PaymentUser paymentUser;
    private Purchase purchase;
    private List<Bundle> bundles;
    private Shipping shipping;
    private ShippingAddress shippingAddress;
    private List<OrderDiscount> orderDiscounts;
    private OrderDiscountCart orderDiscountCart;
    private JoinNonuserParam joinNonuserParam;
    private CartHeader cartHeader;
    private PointCertification pointCertification;
    private CartPathSeed cartPathSeed;
    private UserAgentType userAgentType;
    private UserDeviceOsType userDeviceOsType;
    private MemberCashReceipt memberCashReceipt;
    private Refund refund;
    private Certicate certicate;
    private RecentlyMemberMethod recentlyMemberMethod;
    private PgSetAuth pgSetAuth;

    //for assertion testing
    @Getter
    private long payAmount;

    @Builder
    public TestOrderRequest(CartResponse orderSheet,
                            PaymentSeed paymentSeed,
                            Payment payment,
                            PaymentUser paymentUser,
                            Purchase purchase,
                            List<Bundle> bundles,
                            Shipping shipping,
                            ShippingAddress shippingAddress,
                            List<OrderDiscount> orderDiscounts,
                            OrderDiscountCart orderDiscountCart,
                            JoinNonuserParam joinNonuserParam,
                            CartHeader cartHeader,
                            PointCertification pointCertification,
                            CartPathSeed cartPathSeed,
                            UserAgentType userAgentType,
                            UserDeviceOsType userDeviceOsType,
                            MemberCashReceipt memberCashReceipt,
                            Refund refund,
                            Certicate certicate,
                            RecentlyMemberMethod recentlyMemberMethod,
                            PgSetAuth pgSetAuth) {
        this.orderSheet = orderSheet;
        this.payAmount = TestOrderSheetHelper.calculatePayAmount(orderSheet);

        this.paymentSeed = ObjectUtils.defaultIfNull(paymentSeed, PaymentSeedFixture.from(orderSheet));
        this.payment = ObjectUtils.defaultIfNull(payment, PaymentFixture.free());
        this.purchase = ObjectUtils.defaultIfNull(purchase, PurchaseFixture.from(orderSheet));
        this.bundles = ObjectUtils.defaultIfNull(bundles, BundleFixture.basic(orderSheet));
        this.shipping = ObjectUtils.defaultIfNull(shipping, ShippingFixture.basic());
        this.shippingAddress = ObjectUtils.defaultIfNull(shippingAddress, ShippingAddressFixture.basic());
        this.orderDiscounts = ObjectUtils.defaultIfNull(orderDiscounts, OrderDiscountFixture.from(orderSheet));
        this.orderDiscountCart = ObjectUtils.defaultIfNull(orderDiscountCart, OrderDiscountCartFixture.none());
        this.joinNonuserParam = ObjectUtils.defaultIfNull(joinNonuserParam, JoinNonuserParamFixture.joinedUser());
        this.cartHeader = ObjectUtils.defaultIfNull(cartHeader, CartHeaderFixture.from(orderSheet));
        this.pointCertification = ObjectUtils.defaultIfNull(pointCertification, PointCertificationFixture.basic());
        this.cartPathSeed = ObjectUtils.defaultIfNull(cartPathSeed, CartPathSeedFixture.from(orderSheet));
        this.userAgentType = ObjectUtils.defaultIfNull(userAgentType, UserAgentType.PC);
        this.userDeviceOsType = ObjectUtils.defaultIfNull(userDeviceOsType, UserDeviceOsType.MAC_OS_X);
        this.memberCashReceipt = ObjectUtils.defaultIfNull(memberCashReceipt, MemberCashReceiptFixture.none());
        this.refund = ObjectUtils.defaultIfNull(refund, RefundFixture.point());
        this.certicate = ObjectUtils.defaultIfNull(certicate, CerticateFixture.basic());
        this.recentlyMemberMethod = ObjectUtils.defaultIfNull(recentlyMemberMethod, RecentlyMemberMethodFixture.basic());
        this.paymentUser = ObjectUtils.defaultIfNull(paymentUser, PaymentUserFixture.basic());
        this.pgSetAuth = ObjectUtils.defaultIfNull(pgSetAuth, null);

        //escrow-web에서 넣어줌.
        if (Objects.nonNull(this.pgSetAuth) && !ParentMethodCd.VBANK.equals(payment.getParentMethodCd())) {
            this.payment.setPgKind(this.pgSetAuth.getPgKind());
            this.payment.setPgMid(this.pgSetAuth.getPgMid());
        }

        //휴대폰 결제일때
        if (Objects.nonNull(this.pgSetAuth) && "31".equals(this.pgSetAuth.getParentMethodCd())) {
            this.pgSetAuth.setProdNm(this.bundles.get(0).getOrderProdList().get(0).getProdNm());
            this.pgSetAuth.setProductAmt(Long.toString(this.payAmount));
            this.pgSetAuth.setPurchaseNm(this.paymentUser.getPurchaseName());
            this.pgSetAuth.setPurchaseEmail(this.paymentUser.getPurchaseEmail());
        }
    }

    public static TestOrderRequest.TestOrderRequestBuilder anOrderRequest(CartResponse orderSheet) {
        return TestOrderRequest.builder().orderSheet(orderSheet);
    }

    public PaymentOrder toPaymentOrder() {
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentSeed(paymentSeed);
        paymentOrder.setPayment(payment);
        paymentOrder.setPurchase(purchase);
        paymentOrder.setBundleList(bundles);
        paymentOrder.setShipping(shipping);
        paymentOrder.setShippingAddress(shippingAddress);
        paymentOrder.setOrderDiscount(orderDiscounts);
        paymentOrder.setOrderDiscountCart(orderDiscountCart);
        paymentOrder.setJoinNonuserParam(joinNonuserParam);
        paymentOrder.setCartHeader(cartHeader);
        paymentOrder.setPointCertification(pointCertification);
        paymentOrder.setCartPathSeed(cartPathSeed);
        paymentOrder.setUserAgentType(userAgentType);
        paymentOrder.setUserDeviceOsType(userDeviceOsType);
        paymentOrder.setMemberCashReceipt(memberCashReceipt);
        paymentOrder.setRefund(refund);
        paymentOrder.setCerticate(certicate);
        paymentOrder.setRecentlyMemberMethod(recentlyMemberMethod);
        paymentOrder.setPaymentUser(paymentUser);
        paymentOrder.setPgSetAuth(pgSetAuth);
        return paymentOrder;
    }

    public long getMid() {
        return orderSheet.getMid();
    }
}
