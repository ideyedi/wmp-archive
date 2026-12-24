package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.MartBranchGroup;
import java.util.ArrayList;
import java.util.Collections;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.util.StringUtils;

@Service
public class MartBranchGroupService {

    public List<MartBranchGroup> createGroup(CartRequest request, List<CartShipPolicyNo> cartShipPolicyNoList) {
        if (CollectionUtils.isEmpty(cartShipPolicyNoList) || request.getCartType() != Cart.CartType.MART) {
            return Collections.emptyList();
        }

        List<String> branchGroupNames = cartShipPolicyNoList.stream()
                .map(CartShipPolicyNo::getBranchGroupName)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());

        List<MartBranchGroup> martBranchGroupList = new ArrayList<>();
        if (CollectionUtils.isEmpty(branchGroupNames)) {
            martBranchGroupList.add(MartBranchGroupCreator.create(cartShipPolicyNoList, null));
            return martBranchGroupList;
        }

        for (String branchGroupName: branchGroupNames) {
            List<CartShipPolicyNo> subCartShipPolicyNoList = cartShipPolicyNoList.stream()
                    .filter(c -> branchGroupName.equals(c.getBranchGroupName()))
                    .collect(Collectors.toList());

            martBranchGroupList.add(MartBranchGroupCreator.create(subCartShipPolicyNoList, branchGroupName));
        }

        return martBranchGroupList;
    }
}
