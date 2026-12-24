package com.wemakeprice.order.cart.builder;

import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;

import java.util.List;

public class BranchDtoBuilder {
    private RemoteMartType martType = RemoteMartType.GS_FRESH;

    private String branchId = "1";

    private RemoteBranchType type = RemoteBranchType.S;

    private String name = "branch1";

    private String wholeAddress = "test";

    private Boolean online = false;

    private String partnerDeliveryNo = "1";

    private Boolean active = true;

    public static BranchDtoBuilder aBranchDto() {
        return new BranchDtoBuilder();
    }

    List<CartOption> cartOptions;

    public BranchDtoBuilder branchId(String branchId) {
        this.branchId = branchId;
        return this;
    }

    public BranchDtoBuilder type(RemoteBranchType type) {
        this.type = type;
        return this;
    }

    public BranchDtoBuilder name(String name) {
        this.name = name;
        return this;
    }

    public BranchDtoBuilder wholeAddress(String wholeAddress) {
        this.wholeAddress = wholeAddress;
        return this;
    }

    public BranchDtoBuilder online(Boolean online) {
        this.online = online;
        return this;
    }

    public BranchDtoBuilder partnerDeliveryNo(String partnerDeliveryNo) {
        this.partnerDeliveryNo = partnerDeliveryNo;
        return this;
    }

    public BranchDtoBuilder active(Boolean active) {
        this.active = active;
        return this;
    }

    public BranchDto build() {
        BranchDto branchDto = new BranchDto();
        branchDto.setMartType(martType);
        branchDto.setBranchId(branchId);
        branchDto.setType(type);
        branchDto.setName(name);
        branchDto.setWholeAddress(wholeAddress);
        branchDto.setOnline(online);
        branchDto.setPartnerDeliveryNo(partnerDeliveryNo);
        branchDto.setActive(active);
        return branchDto;
    }
}
