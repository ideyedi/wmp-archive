package com.wemakeprice.escrow.common.dto.order;

import org.junit.Test;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_A;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_B;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_C;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_D;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_C;
import static org.assertj.core.api.Java6Assertions.assertThat;

public class ConditionsTest {

    @Test
    public void testShowType_C_OP() {
        Conditions conditions = new Conditions();
        conditions.setTransType(ORDER_PROD_TRANS_TYPE_C);
        conditions.setShipMethod(PROD_SHIP_METHOD_OP);

        assertThat(conditions.getShowType()).isEqualTo(CONDITION_TYPE_B);
    }

    @Test
    public void testShowType_C_OA() {
        Conditions conditions = new Conditions();
        conditions.setTransType(ORDER_PROD_TRANS_TYPE_C);
        conditions.setShipMethod("OA");

        assertThat(conditions.getShowType()).isEqualTo(CONDITION_TYPE_A);
    }

    @Test
    public void testShowType_TransType_D() {
        Conditions conditions = new Conditions();
        conditions.setTransType(CONDITION_TYPE_D);

        assertThat(conditions.getShowType()).isEqualTo(CONDITION_TYPE_C);
    }

}