package com.wemakeprice.escrow.support.address;

import lombok.Setter;

public class Address {
    @Setter
    private String code;
    @Setter
    private String addr_jibun;
    @Setter
    private String addr_road;
    @Setter
    private String remote_place_cd;
    @Setter
    private String build;

    public String getZipcode() {
        return code;
    }

    public String getAddr() {
        return addr_jibun;
    }

    public String getRoadAddr() {
        return addr_road;
    }

    public String getShipAreaType() {
        return remote_place_cd;
    }

    public String getBuildingName() {
        return build;
    }
}
