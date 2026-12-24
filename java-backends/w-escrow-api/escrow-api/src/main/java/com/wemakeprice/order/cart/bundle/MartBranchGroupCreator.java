package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.MartBranchGroup;

import java.util.List;

public class MartBranchGroupCreator {
    public static MartBranchGroup create(List<CartShipPolicyNo> cartShipPolicyNoList, String branchGroupName) {
        MartBranchGroup martBranchGroup = new MartBranchGroup();
        martBranchGroup.setCartShipPolicyNoList(cartShipPolicyNoList);
        martBranchGroup.setBranchGroupName(branchGroupName);

        return martBranchGroup;
    }
}
