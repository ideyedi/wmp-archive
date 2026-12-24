package com.wemakeprice.escrow.common.dto.prod;

import com.wemakeprice.order.product.ProductType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ProdTest {
    @Test
    public void testGetSalePrice_normal() {
        long branchSalePrice = 1210;
        long salePrice = 3000;
        Prod product = aProd();
        product.getMartProdBranch().setBranchSalePrice(branchSalePrice);
        product.getSale().setSalePrice(salePrice);

        assertThat(product.getSalePrice()).isEqualTo(salePrice);
    }

    @Test
    public void testGetSalePrice_branch_price() {
        long branchSalePrice = 1210;

        Prod product = aProd();
        product.getMartProdBranch().setBranchId("1");
        product.getMartProdBranch().setBranchSalePrice(branchSalePrice);

        assertThat(product.getSalePrice()).isEqualTo(branchSalePrice);
    }

    @Test
    public void testShipMethod() {
        Prod product = aProd();
        product.setShip(new Ship());
        product.getShip().setShipMethod("NN");
        product.getBasic().setProdType(ProductType.NEW.getCode());

        assertThat(product.getShipMethod()).isEqualTo("NN");
    }

    @Test
    public void testShipMethod_eticket() {
        Prod product = aProd();
        product.setShip(new Ship());
        product.getShip().setShipMethod("NN");
        product.getBasic().setProdType(ProductType.E_TICKET.getCode());

        assertThat(product.getShipMethod()).isEqualTo(ShipMethod.E_TICKET.getCode());
    }

    @Test
    public void testShipMethod_local() {
        Prod product = aProd();
        product.setShip(new Ship());
        product.getShip().setShipMethod("NN");
        product.getBasic().setProdType(ProductType.LOCAL.getCode());

        assertThat(product.getShipMethod()).isEqualTo(ShipMethod.LOCAL_TICKET.getCode());
    }

    private Prod aProd() {
        Prod product = new Prod();
        product.setMartProdBranch(new MartProdBranch());
        product.setSale(new Sale());
        product.setBasic(new Basic());
        return product;
    }
}