package com.wemakeprice.order.builder.product;

import com.wemakeprice.escrow.common.dto.prod.Ship;

import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_SHIP_TYPE_NO_MOUNTAIN_ISLAND;

public class ShipBuilder {
    private String shipMethod;
    private String shipMng;
    private String warehouseInside;
    private String warehouseOutside;

    private boolean safetyNoDisplay = false;

    private boolean exceptShipAreaMountainIsland = false;

    public static ShipBuilder aShip() {
        return new ShipBuilder();
    }

    public ShipBuilder shipMethod(String shipMethod) {
        this.shipMethod = shipMethod;
        return this;
    }

    public ShipBuilder shipMng(String shipMng) {
        this.shipMng = shipMng;
        return this;
    }

    public ShipBuilder warehouseInside(String warehouseInside) {
        this.warehouseInside = warehouseInside;
        return this;
    }

    public ShipBuilder warehouseOutside(String warehouseOutside) {
        this.warehouseOutside = warehouseOutside;
        return this;
    }

    public ShipBuilder safetyNoDisplay() {
        this.safetyNoDisplay = true;
        return this;
    }

    public ShipBuilder exceptShipAreaMountainIsland() {
        this.exceptShipAreaMountainIsland = true;
        return this;
    }

    public Ship build() {
        Ship ship = new Ship();
        ship.setShipMethod(shipMethod);
        ship.setShipMng(shipMng);
        ship.setWarehouseInside(warehouseInside);
        ship.setWarehouseOutside(warehouseOutside);
        if(safetyNoDisplay) {
            ship.setSafetyNoDispYn(Y);
        }

        if(exceptShipAreaMountainIsland) {
            ship.setShipArea(ORDER_PROD_SHIP_TYPE_NO_MOUNTAIN_ISLAND);
        }
        return ship;
    }
}
