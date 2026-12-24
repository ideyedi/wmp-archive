package com.wemakeprice.api.order.helper.create.builder;

import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.BundleKind;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class BundleBuilder {
    private long bundleNo;
    private long purchaseNo;
    private long bundlePrice;
    private long originalShipPrice;
    private long discountPrice;
    private long shipPrice;
    private long addShipPrice;
    private String shipArea;
    private String shipAreaType;
    private String shipPolicyNo;
    private String bundleKind;
    private String shipMethod;
    private String prepaymentYn;
    private String shipType;
    private long shipFee;
    private long addShipFee;
    private int freeCondition;
    private int releaseDay;
    private Integer releaseTime;
    private String holidayExceptionYn;
    private String diffYn;
    private int diffCount;
    private long claimShipFee;
    private String regDt;
    private String chgDt;
    private List<OrderProd> orderProdList;
    private Shipping shipping;
    private ShippingAddress shippingAddress;

    private BundleBuilder() {
    }

    public static BundleBuilder aBundle() {
        return new BundleBuilder();
    }

    public BundleBuilder withCartShipPolicyNo(long cartNo, CartShipPolicyNo cartShipPolicyNo) {
        if (Objects.isNull(cartShipPolicyNo)) {
            return this;
        }

        this.shipPolicyNo = cartShipPolicyNo.getShipPolicyNo();
        this.prepaymentYn = cartShipPolicyNo.getPrepaymentYn();
        this.freeCondition = (int) cartShipPolicyNo.getFreeCondition();
        this.prepaymentYn = cartShipPolicyNo.getPrepaymentYn();

        List<Cart> cartList = cartShipPolicyNo.getCartList();
        if (CollectionUtils.isEmpty(cartList)) {
            return this;
        }

        this.shipFee = cartList.stream()
                .map(Cart::getShip)
                .mapToLong(Ship::getShipFee)
                .sum();

        this.orderProdList = cartList.stream()
                .map(cart -> {
                    OrderProd item = new OrderProd();
                    BeanUtils.copyProperties(cart, item);
                    item.setProdQty(cart.getQty());
                    item.setPurchaseMinCount(cart.getPurchaseMinCount());
                    item.setProdPrice(cart.getProdSalePrice());

                    List<CartOption> cartOption1 = cart.getCartOption();
                    if (CollectionUtils.isNotEmpty(cartOption1)) {
                        List<OrderOpt> options = cart.getCartOption().stream()
                                .map(cartOption -> {
                                    OrderOpt orderOpt = new OrderOpt();
                                    BeanUtils.copyProperties(cartOption, orderOpt);
                                    orderOpt.setSopt1Title(cartOption.getTopt1Title());
                                    orderOpt.setSopt2Title(cartOption.getTopt2Title());
                                    orderOpt.setOptQty(cartOption.getQty());
                                    orderOpt.setCartNo(cartNo);
                                    return orderOpt;
                                })
                                .collect(Collectors.toList());

                        item.setOrderOpt(options);
                    }


                    Optional.ofNullable(cart.getShip())
                            .ifPresent(ship -> {
                                this.shipMethod = ship.getShipMethod();
                                this.shipFee = ship.getShipFee();
                                this.shipType = ship.getShipType();
                                this.shipPolicyNo = ship.getShipPolicyNo();
                                this.diffYn = ship.getDiffYn();
                                this.diffCount = ship.getDiffCount();
                            });

                    List<DiscountOrderGetDto> directProdList = cart.getDirectProdList();
                    if (CollectionUtils.isNotEmpty(directProdList)) {
                        item.setDiscountPrice(directProdList.stream()
                                .mapToInt(DiscountOrderGetDto::getDiscountPrice)
                                .sum());
                    }

                    return item;
                })
                .collect(Collectors.toList());
        return this;
    }

    public BundleBuilder withBundleNo(long bundleNo) {
        this.bundleNo = bundleNo;
        return this;
    }

    public BundleBuilder withPurchaseNo(long purchaseNo) {
        this.purchaseNo = purchaseNo;
        return this;
    }

    public BundleBuilder withBundlePrice(long bundlePrice) {
        this.bundlePrice = bundlePrice;
        return this;
    }

    public BundleBuilder withOriginalShipPrice(long originalShipPrice) {
        this.originalShipPrice = originalShipPrice;
        return this;
    }

    public BundleBuilder withDiscountPrice(long discountPrice) {
        this.discountPrice = discountPrice;
        return this;
    }

    public BundleBuilder withShipPrice(long shipPrice) {
        this.shipPrice = shipPrice;
        return this;
    }

    public BundleBuilder withAddShipPrice(long addShipPrice) {
        this.addShipPrice = addShipPrice;
        return this;
    }

    public BundleBuilder withShipArea(String shipArea) {
        this.shipArea = shipArea;
        return this;
    }

    public BundleBuilder withShipAreaType(String shipAreaType) {
        this.shipAreaType = shipAreaType;
        return this;
    }

    public BundleBuilder withShipPolicyNo(String shipPolicyNo) {
        this.shipPolicyNo = shipPolicyNo;
        return this;
    }

    public BundleBuilder withBundleKind(BundleKind bundleKind) {
        this.bundleKind = bundleKind.name();
        return this;
    }

    public BundleBuilder withShipMethod(String shipMethod) {
        this.shipMethod = shipMethod;
        return this;
    }

    public BundleBuilder withPrepaymentYn(String prepaymentYn) {
        this.prepaymentYn = prepaymentYn;
        return this;
    }

    public BundleBuilder withShipType(String shipType) {
        this.shipType = shipType;
        return this;
    }

    public BundleBuilder withShipFee(long shipFee) {
        this.shipFee = shipFee;
        return this;
    }

    public BundleBuilder withAddShipFee(long addShipFee) {
        this.addShipFee = addShipFee;
        return this;
    }

    public BundleBuilder withFreeCondition(int freeCondition) {
        this.freeCondition = freeCondition;
        return this;
    }

    public BundleBuilder withReleaseDay(int releaseDay) {
        this.releaseDay = releaseDay;
        return this;
    }

    public BundleBuilder withReleaseTime(Integer releaseTime) {
        this.releaseTime = releaseTime;
        return this;
    }

    public BundleBuilder withHolidayExceptionYn(String holidayExceptionYn) {
        this.holidayExceptionYn = holidayExceptionYn;
        return this;
    }

    public BundleBuilder withDiffYn(String diffYn) {
        this.diffYn = diffYn;
        return this;
    }

    public BundleBuilder withDiffCount(int diffCount) {
        this.diffCount = diffCount;
        return this;
    }

    public BundleBuilder withClaimShipFee(long claimShipFee) {
        this.claimShipFee = claimShipFee;
        return this;
    }

    public BundleBuilder withRegDt(String regDt) {
        this.regDt = regDt;
        return this;
    }

    public BundleBuilder withChgDt(String chgDt) {
        this.chgDt = chgDt;
        return this;
    }

    public BundleBuilder withOrderProdList(List<OrderProd> orderProdList) {
        this.orderProdList = orderProdList;
        return this;
    }

    public BundleBuilder withShipping(Shipping shipping) {
        this.shipping = shipping;
        return this;
    }

    public BundleBuilder withShippingAddress(ShippingAddress shippingAddress) {
        this.shippingAddress = shippingAddress;
        return this;
    }

    public Bundle build() {
        Bundle bundle = new Bundle();
        bundle.setBundleNo(bundleNo);
        bundle.setPurchaseNo(purchaseNo);
        bundle.setBundlePrice(bundlePrice);
        bundle.setOriginalShipPrice(originalShipPrice);
        bundle.setDiscountPrice(discountPrice);
        bundle.setShipPrice(shipPrice);
        bundle.setAddShipPrice(addShipPrice);
        bundle.setShipArea(shipArea);
        bundle.setShipAreaType(shipAreaType);
        bundle.setShipPolicyNo(shipPolicyNo);
        bundle.setBundleKind(bundleKind);
        bundle.setShipMethod(shipMethod);
        bundle.setPrepaymentYn(prepaymentYn);
        bundle.setShipType(shipType);
        bundle.setShipFee(shipFee);
        bundle.setAddShipFee(addShipFee);
        bundle.setFreeCondition(freeCondition);
        bundle.setReleaseDay(releaseDay);
        bundle.setReleaseTime(releaseTime);
        bundle.setHolidayExceptionYn(holidayExceptionYn);
        bundle.setDiffYn(diffYn);
        bundle.setDiffCount(diffCount);
        bundle.setClaimShipFee(claimShipFee);
        bundle.setRegDt(regDt);
        bundle.setChgDt(chgDt);
        bundle.setOrderProdList(orderProdList);
        bundle.setShipping(shipping);
        bundle.setShippingAddress(shippingAddress);
        return bundle;
    }
}
