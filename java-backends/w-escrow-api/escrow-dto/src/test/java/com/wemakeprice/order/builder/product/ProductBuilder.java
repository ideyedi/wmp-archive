package com.wemakeprice.order.builder.product;

import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.order.product.MallType;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.product.PurchaseLimitDurationType;
import com.wemakeprice.order.product.SaleStatus;
import com.wemakeprice.order.product.TransType;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;

public class ProductBuilder {
    private Long productNo = 1L;
    private String basketLimitYn = "N";
    private String prodType = ProductType.NEW.getCode();

    private String displayYn = "Y";

    private String saleStatus = SaleStatus.SALE.getCode();

    private String mallType;

    private String localLiquorYn = N;

    private OptionBuilder option = OptionBuilder.anOption();

    private String productName;

    private int purchaseMinCount = 0;

    private TransType transType = TransType.CONSIGNMENT;

    private PurchaseLimitDurationType purchaseLimitDuration;
    private Integer purchaseLimitCount;
    private Integer purchaseLimitDay;

    private Ticket ticket;

    private Addition addition;

    private Ship ship = new Ship();

    private String partnerId;

    private boolean adultLimit = false;

    private Sale sale = new Sale();

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withProductNo(Long productNo) {
        this.productNo = productNo;
        return this;
    }

    public Prod build() {
        Prod product = new Prod();
        product.setSale(sale);
        product.getSale().setBasketLimitYn(basketLimitYn);
        product.getSale().setPurchaseMinCount(purchaseMinCount);
        if (purchaseLimitCount != null) {
            product.getSale().setPurchaseLimitYn(Y);
            product.getSale().setPurchaseLimitCount(purchaseLimitCount);
            product.getSale().setPurchaseLimitDuration(purchaseLimitDuration.getCode());
            product.getSale().setPurchaseLimitDay(purchaseLimitDay);
        }
        product.setBasic(new Basic());
        product.getBasic().setProdNo(productNo);
        product.getBasic().setProdNm(productName);
        product.getBasic().setProdType(prodType);
        product.getBasic().setDispYn(displayYn);
        product.getBasic().setSaleStatus(saleStatus);
        product.getBasic().setMallType(mallType);
        product.getBasic().setTransType(transType.getCode());
        product.getBasic().setPartnerId(partnerId);
        product.setEtc(new Etc());
        product.getEtc().setLocalLiquorYn(localLiquorYn);
        product.getEtc().setAdultLimitYn(adultLimit ? Y : N);
        product.setOption(option.build());
        product.setTicket(ticket);

        product.setShip(ship);
        product.setAddition(addition);
        return product;
    }

    public ProductBuilder local() {
        this.prodType = ProductType.LOCAL.getCode();
        return this;
    }

    public ProductBuilder eTicket() {
        this.prodType = ProductType.E_TICKET.getCode();
        return this;
    }

    public ProductBuilder display(boolean display) {
        this.displayYn = display ? "Y" : "N";
        return this;
    }

    public ProductBuilder withSaleStatus(SaleStatus saleStatus) {
        this.saleStatus = saleStatus.getCode();
        return this;
    }

    public ProductBuilder withTransType(TransType transType) {
        this.transType = transType;
        return this;
    }

    public ProductBuilder basketLimit() {
        this.basketLimitYn = Y;
        return this;
    }

    public ProductBuilder localLiquor() {
        this.localLiquorYn = Y;
        return this;
    }

    public ProductBuilder withOption(OptionBuilder option) {
        this.option = option;
        return this;
    }

    public ProductBuilder withProductName(String productName) {
        this.productName = productName;
        return this;
    }

    public ProductBuilder purchaseMin(int purchaseMinCount) {
        this.purchaseMinCount = purchaseMinCount;
        return this;
    }

    public ProductBuilder purchaseLimitByOrder(int purchaseLimitCount) {
        this.purchaseLimitCount = purchaseLimitCount;
        this.purchaseLimitDuration = PurchaseLimitDurationType.ORDER;
        return this;
    }

    public ProductBuilder purchaseLimitByPeriod(int purchaseLimitCount, Integer purchaseLimitDay) {
        this.purchaseLimitCount = purchaseLimitCount;
        this.purchaseLimitDuration = PurchaseLimitDurationType.PERIOD;
        this.purchaseLimitDay = purchaseLimitDay;
        return this;
    }

    public ProductBuilder withProductType(ProductType productType) {
        this.prodType = productType.getCode();
        return this;
    }

    public ProductBuilder withMallType(MallType mallType) {
        this.mallType = mallType.getCode();
        return this;
    }

    public ProductBuilder withTicket(Ticket ticket) {
        this.ticket = ticket;
        return this;
    }

    public ProductBuilder addition(Addition addition) {
        this.addition = addition;
        return this;
    }

    public ProductBuilder withShip(ShipBuilder ship) {
        this.ship = ship.build();
        return this;
    }

    public ProductBuilder withPartnerId(String partnerId) {
        this.partnerId = partnerId;
        return this;
    }

    public ProductBuilder withAdultLimit(boolean adultLimit) {
        this.adultLimit = adultLimit;
        return this;
    }

    public ProductBuilder withSale(Sale sale) {
        this.sale = sale;
        return this;
    }
}
