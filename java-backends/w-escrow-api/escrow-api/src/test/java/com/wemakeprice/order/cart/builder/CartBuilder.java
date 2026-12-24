package com.wemakeprice.order.cart.builder;

import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.order.builder.cart.CartOptionBuilder;
import org.assertj.core.util.Lists;

import java.util.List;

import static com.wemakeprice.order.cart.builder.ShipBuilder.aShip;


public class CartBuilder {
    private long cartNo = 100;

    private long prodNo = 3;
    private String productName = "prodNm";
    private long prodSalePrice = 1000;
    private long salePrice = 1000;
    private int stockCount = 100;

    private int salePriceQty = 1;
    private String prodType;

    private long optNo = 1;

    private String branchId;

    private RemoteBranchType branchType;

    private Cart.CartType cartType;

    private List<DiscountOrderGetDto> directProdList;

    private ShipBuilder ship = aShip();

    private Integer lcateCd = 10;
    private Integer mcateCd = 20;
    private Integer scateCd = 30;
    private Integer dcateCd = 40;

    public static CartBuilder aCart() {
        return new CartBuilder();
    }

    List<CartOption> cartOptions;

    public CartBuilder cartNo(long cartNo) {
        this.cartNo = cartNo;
        return this;
    }

    public CartBuilder productNo(long productNo) {
        this.prodNo = productNo;
        return this;
    }

    public CartBuilder productName(String productName) {
        this.productName = productName;
        return this;
    }

    public CartBuilder prodSalePrice(long prodSalePrice) {
        this.prodSalePrice = prodSalePrice;
        this.salePrice = prodSalePrice;
        return this;
    }

    public CartBuilder salePrice(long salePrice) {
        this.salePrice = salePrice;
        this.prodSalePrice = salePrice;
        return this;
    }

    public CartBuilder salePriceQty(int salePriceQty) {
        this.salePriceQty = salePriceQty;
        return this;
    }

    public CartBuilder ship(ShipBuilder ship) {
        this.ship = ship;
        return this;
    }

    public CartBuilder productType(String prodType) {
        this.prodType = prodType;
        return this;
    }

    public CartBuilder optNo(long optNo) {
        this.optNo = optNo;
        return this;
    }

    public CartBuilder branchId(String branchId) {
        this.branchId = branchId;
        return this;
    }

    public CartBuilder branchType(RemoteBranchType branchType){
        this.branchType = branchType;
        return this;
    }

    public CartBuilder cartType(Cart.CartType cartType) {
        this.cartType = cartType;
        return this;
    }

    public CartBuilder directProdList(DiscountOrderGetDto... directProdList) {
        this.directProdList = Lists.newArrayList(directProdList);
        return this;
    }

    public CartBuilder category(Integer... categories) {
        if (categories.length > 0) {
            this.lcateCd = categories[0];
        }
        if (categories.length > 1) {
            this.mcateCd = categories[1];
        }
        if (categories.length > 2) {
            this.scateCd = categories[2];
        }
        if (categories.length > 3) {
            this.dcateCd = categories[3];
        }
        return this;
    }

    public CartBuilder stockCount(int stockCount) {
        this.stockCount = stockCount;
        return this;
    }

    public Cart build() {
        Cart cart = new Cart();
        cart.setCartNo(cartNo);
        cart.setShip(ship.build());
        cart.setProdSalePrice(prodSalePrice);
        cart.setSalePrice(salePrice);
        cart.setSalePriceQty(salePriceQty);
        cart.setProdNo(prodNo);
        cart.setProdNm(productName);
        cart.setProdType(prodType);
        cart.setOptNo(optNo);
        cart.setBranchId(branchId);
        cart.setBranchType(branchType);
        cart.setDirectProdList(directProdList);
        cart.setCartType(cartType);
        cart.setLcateCd(lcateCd);
        cart.setMcateCd(mcateCd);
        cart.setScateCd(scateCd);
        cart.setDcateCd(dcateCd);
        cart.setCartOption(Lists.newArrayList(CartOptionBuilder.aCartOption()
                .optSalePrice(salePrice)
                .quantity(salePriceQty)
                .stockCount(stockCount)
                .build()));
        return cart;
    }
}
