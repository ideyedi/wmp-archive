package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.mart.adaptor.internal.v1.BranchDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BundleResult {
    private List<CartShipPolicyNo> bundles;

    private Long sumTotalPrice;

    private Long sumShipTotalPrice;

    public static BundleResult create(List<CartShipPolicyNo> cartShipPolicyNos) {
        long shipTotalPrice = 0;
        long totalPrice = 0;
        for (CartShipPolicyNo cartShipPolicyNo : cartShipPolicyNos) {
            shipTotalPrice += cartShipPolicyNo.calculateShipFee();
            totalPrice += cartShipPolicyNo.getShipSalePrice();
        }
        BundleResult result = new BundleResult();
        result.setBundles(cartShipPolicyNos);
        result.setSumShipTotalPrice(shipTotalPrice);
        result.setSumTotalPrice(totalPrice);
        return result;
    }

    public void setBranch(BranchDto branch) {
        if (branch == null) {
            return;
        }
        bundles.stream()
                .peek(p ->{
                    p.setBranchType(branch.getType());
                    p.setBranchGroupName(branch.getBranchGroupName());
                })
                .flatMap(b -> b.getCartList().stream())
                .forEach(c -> {
                    c.setBranchName(branch.getName());
                    c.setBranchType(branch.getType());
                });
    }

    public int getTotalItemCount() {
        return (int) bundles.stream().flatMap(b -> b.getCartList().stream())
                .count();
    }
}
