package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.product.ProductType;
import org.assertj.core.util.Lists;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderCouponBuilder {
    private long prodNo = 100;
    private ProductType productType = ProductType.NEW;
    private String bundleKind = "PRD";
    private String shipPolicyNo = "900";

    private long salePrice = 1000;
    private long salePriceQty = 1;

    private boolean prepaymentYn = true;

    private String shipType = Constants.COUPON_SHIP_TYPE_FIXED;

    private int shipFee = 2000;

    private long freeCondition;

    private List<CouponOrderGetDto> couponProdBasicList = new ArrayList<>();
    private List<CouponOrderGetDto> couponProdAddList = new ArrayList<>();
    private List<CouponOrderGetDto> couponShipList = new ArrayList<>();
    private List<DiscountOrderGetDto> directProdList = new ArrayList<>();

    private int lcateCd;
    private int mcateCd;
    private int scateCd;
    private int dcateCd;

    private List<CartOption> cartOption = new ArrayList<>();

    public static OrderCouponBuilder anOrderCoupon() {
        return new OrderCouponBuilder();
    }

    public OrderCouponBuilder bundle() {
        this.bundleKind = Constants.SHIP_BUNDLE_KIND;
        return this;
    }

    public OrderCouponBuilder shipPolicyNo(String shipPolicyNo) {
        this.shipPolicyNo = shipPolicyNo;
        return this;
    }

    public OrderCouponBuilder prodNo(long productNo) {
        this.prodNo = productNo;
        return this;
    }

    public OrderCouponBuilder shipType(String shipType) {
        this.shipType = shipType;
        return this;
    }

    public OrderCouponBuilder shipFee(int shipFee) {
        this.shipFee = shipFee;
        return this;
    }

    public OrderCouponBuilder prepaymentN() {
        this.prepaymentYn = false;
        return this;
    }

    public OrderCouponBuilder freeCondition(long freeCondition) {
        this.freeCondition = freeCondition;
        return this;
    }

    public OrderCouponBuilder salePrice(long salePrice) {
        this.salePrice = salePrice;
        return this;
    }

    public OrderCouponBuilder salePriceQty(long salePriceQty) {
        this.salePriceQty = salePriceQty;
        return this;
    }

    public OrderCouponBuilder couponProdBasicList(List<CouponOrderGetDto> couponProdBasicList) {
        this.couponProdBasicList = couponProdBasicList;
        return this;
    }

    public OrderCouponBuilder couponProdAddList(List<CouponOrderGetDto> couponProdAddList) {
        this.couponProdAddList = couponProdAddList;
        return this;
    }

    public OrderCouponBuilder couponShipList(List<CouponOrderGetDto> couponShipList) {
        this.couponShipList = couponShipList;
        return this;
    }

    public OrderCouponBuilder directProdList(List<DiscountOrderGetDto> directProdList) {
        this.directProdList = directProdList;
        return this;
    }

    public OrderCouponBuilder lcateCd(int lcateCd) {
        this.lcateCd = lcateCd;
        return this;
    }

    public OrderCouponBuilder mcateCd(int mcateCd) {
        this.mcateCd = mcateCd;
        return this;
    }

    public OrderCouponBuilder dcateCd(int dcateCd) {
        this.dcateCd = dcateCd;
        return this;
    }

    public OrderCouponBuilder scateCd(int scateCd) {
        this.scateCd = scateCd;
        return this;
    }

    public OrderCouponBuilder cartOption(CartOption... cartOptions) {
        this.cartOption = Lists.newArrayList(cartOptions);
        return this;
    }

    public OrderCoupon build() {
        OrderCoupon coupon = new OrderCoupon();
        coupon.setProdNo(prodNo);
        coupon.setProductType(productType);
        coupon.setBundleKind(bundleKind);
        coupon.setShipPolicyNo(shipPolicyNo);
        coupon.setSalePrice(salePrice);
        coupon.setSalePriceQty(salePriceQty);
        coupon.setPrepaymentYn(prepaymentYn ? "Y" : "N");
        coupon.setShipType(shipType);
        coupon.setShipFee(shipFee);
        coupon.setFreeCondition(freeCondition);
        coupon.setCouponProdBasicList(couponProdBasicList);
        coupon.setCouponProdAddList(couponProdAddList);
        coupon.setCouponShipList(couponShipList);
        coupon.setDirectProdList(directProdList);
        coupon.setLcateCd(lcateCd);
        coupon.setMcateCd(mcateCd);
        coupon.setDcateCd(dcateCd);
        coupon.setScateCd(scateCd);

        if (CollectionUtils.isEmpty(cartOption)) {
            coupon.setCartOption(Lists.newArrayList(CartOption.create(0, (int) salePriceQty, 0, salePrice)));
        } else {
            coupon.setCartOption(cartOption);
        }

        return coupon;
    }

    public OrderCouponBuilder productType(ProductType productType) {
        this.productType = productType;
        return this;
    }
}
