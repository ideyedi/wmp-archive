package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.MartBranchGroup;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class MartBranchGroupServiceTest {

    @InjectMocks
    MartBranchGroupService martBranchGroupService;

    @Test
    public void testCreateGroup_최근주문_당일배송() {
        // given
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCart(new Cart());
        cartRequest.setCartType(Cart.CartType.MART);

        CartShipPolicyNo policyNo1 = aPolicyNo("1");
        CartShipPolicyNo policyNo2 = aPolicyNo("2");
        CartShipPolicyNo policyNo3 = aPolicyNo("3");
        CartShipPolicyNo policyNo4 = aPolicyNo("4");

        policyNo1.setBranchGroupName("GS마트 당일배송");
        policyNo2.setBranchGroupName("GS마트 당일배송");
        policyNo3.setBranchGroupName("GS마트 새벽배송");
        policyNo4.setBranchGroupName("GS마트 당일배송");

        List<CartShipPolicyNo> cartShipPolicyNoList = Lists.newArrayList(policyNo1, policyNo2, policyNo3, policyNo4);

        // then
        List<MartBranchGroup> result = martBranchGroupService.createGroup(cartRequest, cartShipPolicyNoList);

        // verify
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getBranchGroupName()).isEqualTo("GS마트 당일배송");
        assertThat(result.get(0).getCartShipPolicyNoList().get(0).getShipPolicyNo()).isEqualTo("1");
        assertThat(result.get(0).getCartShipPolicyNoList().get(1).getShipPolicyNo()).isEqualTo("2");
        assertThat(result.get(0).getCartShipPolicyNoList().get(2).getShipPolicyNo()).isEqualTo("4");
        assertThat(result.get(1).getBranchGroupName()).isEqualTo("GS마트 새벽배송");
        assertThat(result.get(1).getCartShipPolicyNoList().get(0).getShipPolicyNo()).isEqualTo("3");
    }

    @Test
    public void testCreateGroup_최근주문_새벽배송() {
        // given
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCart(new Cart());
        cartRequest.setCartType(Cart.CartType.MART);

        CartShipPolicyNo policyNo1 = aPolicyNo("1");
        CartShipPolicyNo policyNo2 = aPolicyNo("2");
        CartShipPolicyNo policyNo3 = aPolicyNo("3");
        CartShipPolicyNo policyNo4 = aPolicyNo("4");

        policyNo1.setBranchGroupName("GS마트 새벽배송");
        policyNo2.setBranchGroupName("GS마트 당일배송");
        policyNo3.setBranchGroupName("GS마트 새벽배송");
        policyNo4.setBranchGroupName("GS마트 당일배송");

        List<CartShipPolicyNo> cartShipPolicyNoList = Lists.newArrayList(policyNo1, policyNo2, policyNo3, policyNo4);

        // then
        List<MartBranchGroup> result = martBranchGroupService.createGroup(cartRequest, cartShipPolicyNoList);

        // verify
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getBranchGroupName()).isEqualTo("GS마트 새벽배송");
        assertThat(result.get(0).getCartShipPolicyNoList().get(0).getShipPolicyNo()).isEqualTo("1");
        assertThat(result.get(0).getCartShipPolicyNoList().get(1).getShipPolicyNo()).isEqualTo("3");
        assertThat(result.get(1).getBranchGroupName()).isEqualTo("GS마트 당일배송");
        assertThat(result.get(1).getCartShipPolicyNoList().get(0).getShipPolicyNo()).isEqualTo("2");
        assertThat(result.get(1).getCartShipPolicyNoList().get(1).getShipPolicyNo()).isEqualTo("4");
    }


    private CartShipPolicyNo aPolicyNo(String policyNo) {
        CartShipPolicyNo result = new CartShipPolicyNo();
        result.setShipPolicyNo(policyNo);
        return result;
    }
}