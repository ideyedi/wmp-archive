package com.wemakeprice.escrow.common.dto.prod;

import com.wemakeprice.escrow.common.Constants;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class ShipTest {

    @Test
    public void testHasExtraFee() {
        Ship ship = new Ship();
        ship.setJejuShipFee(100);
        assertThat(ship.hasExtraFee()).isTrue();

        ship.setJejuShipFee(0);
        assertThat(ship.hasExtraFee()).isFalse();

        ship.setIslandMountainShipFee(100);
        assertThat(ship.hasExtraFee()).isTrue();
    }

    @Test
    public void testGetJejuShipFee() {
        Ship ship = new Ship();
        ship.setJejuShipFee(300);
        assertThat(ship.calculateJejuShipFee(1)).isEqualTo(300);
    }

    @Test
    public void testGetJejuShipFee_3개별_3000_9개_9000() {
        Ship ship = new Ship();
        ship.setDiffYn(Constants.Y);
        ship.setDiffCount(3);
        ship.setJejuShipFee(3000);
        assertThat(ship.calculateJejuShipFee(9)).isEqualTo(9000);
    }

    @Test
    public void testGetJejuShipFee_3개별_3000_10개_12000() {
        Ship ship = new Ship();
        ship.setDiffYn(Constants.Y);
        ship.setDiffCount(3);
        ship.setJejuShipFee(3000);
        assertThat(ship.calculateJejuShipFee(10)).isEqualTo(12000);
    }

    @Test
    public void testCalculateIslandFee() {
        Ship ship = new Ship();
        ship.setIslandMountainShipFee(300);
        assertThat(ship.calculateIslandMountainShipFee(31)).isEqualTo(300);
    }

    @Test
    public void testCalculateIslandFee_1개당_3000원부과() {
        Ship ship = new Ship();
        ship.setDiffYn(Constants.Y);
        ship.setDiffCount(1);
        ship.setIslandMountainShipFee(3000);
        assertThat(ship.calculateIslandMountainShipFee(2)).isEqualTo(6000);
    }

    @Test
    public void testGetWarehouse_inside() {
        Ship ship = new Ship();
        ship.setShipMng("W");
        ship.setWarehouseInside("in");
        ship.setWarehouseOutside("out");

        assertThat(ship.getWarehouse()).isEqualTo("in");
    }

    @Test
    public void testGetWarehouse_outside() {
        Ship ship = new Ship();
        ship.setShipMng("O");
        ship.setWarehouseInside("in");
        ship.setWarehouseOutside("out");

        assertThat(ship.getWarehouse()).isEqualTo("out");
    }

    @Test
    public void testGetWarehouse_no() {
        Ship ship = new Ship();
        ship.setShipMng("S");
        ship.setWarehouseInside("in");
        ship.setWarehouseOutside("out");

        assertThat(ship.getWarehouse()).isNull();
    }
}