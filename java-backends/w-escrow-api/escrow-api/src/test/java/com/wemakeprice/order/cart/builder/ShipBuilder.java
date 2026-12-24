package com.wemakeprice.order.cart.builder;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.order.product.BundleKindType;
import com.wemakeprice.order.product.ShipAreaType;
import com.wemakeprice.order.product.ShipType;
import io.swagger.annotations.ApiModelProperty;

public class ShipBuilder {
    private String shipPolicyNo = "2";
    private String bundleKind = BundleKindType.BUNDLE.getCode();
    private String shipType = ShipType.FIXED.getCode();
    private long freeCondition;
    private long shipFee = 3000;
    private String diffYn;
    private int diffCount;
    private String prepaymentYn = Constants.toYN(true);

    @ApiModelProperty(value = "배송가능지역(전국 : WHOLE, 전국(제주, 도서산간 제외) : NO_MOUNTAIN_ISLAND)", required = true, position = 21)
    private String shipArea;

    private long jejuShipFee;

    private long islandMountainShipFee;

    /** Front-End에서 사용하는 정보 시작 **/
    @ApiModelProperty(value = "차등부과 배송비")
    private long diffShipFee;

    public static ShipBuilder aShip() {
        return new ShipBuilder();
    }

    public ShipBuilder shipPolicyNo(String shipPolicyNo) {
        this.shipPolicyNo = shipPolicyNo;
        return this;
    }

    public ShipBuilder bundleKind(BundleKindType bundleKindType) {
        this.bundleKind = bundleKindType.getCode();
        return this;
    }

    public ShipBuilder freeCondition(long freeCondition) {
        this.freeCondition = freeCondition;
        return this;
    }

    public ShipBuilder shipType(ShipType shipType) {
        this.shipType = shipType.getCode();
        return this;
    }

    public ShipBuilder prepayment(boolean prepayment) {
        this.prepaymentYn = Constants.toYN(prepayment);
        return this;
    }

    public ShipBuilder diff(boolean diff) {
        this.diffYn = Constants.toYN(diff);
        return this;
    }

    public ShipBuilder diffCount(int diffCount) {
        this.diffCount = diffCount;
        return this;
    }

    public ShipBuilder diffShipFee(long diffShipFee) {
        this.diffShipFee = diffShipFee;
        return this;
    }

    public ShipBuilder shipFee(long shipFee) {
        this.shipFee = shipFee;
        return this;
    }

    public ShipBuilder shipArea(ShipAreaType shipArea) {
        this.shipArea = shipArea.getCode();
        return this;
    }

    public ShipBuilder jejuShipFee(long jejuShipFee) {
        this.jejuShipFee = jejuShipFee;
        return this;
    }

    public ShipBuilder islandMountainShipFee(long islandMountainShipFee){
        this.islandMountainShipFee = islandMountainShipFee;
        return this;
    }

    public Ship build() {
        Ship ship = new Ship();
        ship.setShipPolicyNo(shipPolicyNo);
        ship.setBundleKind(bundleKind);
        ship.setShipType(shipType);
        ship.setFreeCondition(freeCondition);
        ship.setPrepaymentYn(prepaymentYn);
        ship.setDiffYn(diffYn);
        ship.setDiffCount(diffCount);
        ship.setDiffShipFee(diffShipFee);
        ship.setShipFee(shipFee);
        ship.setShipArea(shipArea);
        ship.setJejuShipFee(jejuShipFee);
        ship.setIslandMountainShipFee(islandMountainShipFee);
        return ship;
    }

}
