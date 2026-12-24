package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.cart.MartBranchGroup;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MartBranchGroupCreatorTest{

    @Test
    public void testCreate_당일배송그룹_당일매장타입() {
        // given
        CartShipPolicyNo aPolicyNo = new CartShipPolicyNo();
        List<CartShipPolicyNo> cartShipPolicyNoList = Lists.newArrayList(aPolicyNo);

        // when
        MartBranchGroup result = MartBranchGroupCreator.create(cartShipPolicyNoList, "GS마트 당일배송");

        // verify
        assertThat(result.getBranchGroupName()).isEqualTo("GS마트 당일배송");
    }

    @Test
    public void testCreate_당일배송그룹_전국택배타입() {
        // given
        CartShipPolicyNo aPolicyNo = new CartShipPolicyNo();
        List<CartShipPolicyNo> cartShipPolicyNoList = Lists.newArrayList(aPolicyNo);

        // when
        MartBranchGroup result = MartBranchGroupCreator.create(cartShipPolicyNoList, "GS마트 당일배송");

        // verify
        assertThat(result.getBranchGroupName()).isEqualTo("GS마트 당일배송");
    }

    @Test
    public void testCreate_새벽배송그룹_새벽배송타입() {
        // given
        CartShipPolicyNo aPolicyNo = new CartShipPolicyNo();
        List<CartShipPolicyNo> cartShipPolicyNoList = Lists.newArrayList(aPolicyNo);

        // when
        MartBranchGroup result = MartBranchGroupCreator.create(cartShipPolicyNoList, "GS마트 새벽배송");

        // verify
        assertThat(result.getBranchGroupName()).isEqualTo("GS마트 새벽배송");
    }
}