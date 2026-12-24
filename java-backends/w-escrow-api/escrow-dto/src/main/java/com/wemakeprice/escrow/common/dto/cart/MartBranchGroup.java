package com.wemakeprice.escrow.common.dto.cart;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MartBranchGroup {
    private List<CartShipPolicyNo> cartShipPolicyNoList;
    private String branchGroupName;

}
