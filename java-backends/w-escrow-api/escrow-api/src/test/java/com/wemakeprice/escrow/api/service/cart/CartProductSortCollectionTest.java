package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.escrow.common.dto.order.Conditions;
import com.wemakeprice.escrow.common.dto.order.production.GlobalPartner;
import com.wemakeprice.escrow.common.dto.prod.Partner;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_B;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_C;
import static com.wemakeprice.escrow.common.Constants.CONDITION_TYPE_D;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OD;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_C;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;
import static org.assertj.core.api.Assertions.assertThat;

public class CartProductSortCollectionTest {
    @Test
    public void testGetRtnConditions_trans_C_only() {

        Conditions conditions = new Conditions();
        conditions.setTransType(ORDER_PROD_TRANS_TYPE_C);
        conditions.setShipMethod(PROD_SHIP_METHOD_OD);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Collections.emptyList(), Collections.emptyList(), Lists.newArrayList(conditions)
        );

        List<Conditions> result = cartProductSortCollection.getRtnConditionList();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getShowType()).isEqualTo(CONDITION_TYPE_B);
        assertThat(result.get(0).getTransType()).isEqualTo(ORDER_PROD_TRANS_TYPE_C);
    }

    @Test
    public void testGetRtnConditions_trans_D_only_1() {

        Conditions conditions = new Conditions();
        conditions.setTransType(ORDER_PROD_TRANS_TYPE_D);
        conditions.setShipMethod("OA");

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Collections.emptyList(), Collections.emptyList(), Lists.newArrayList(conditions)
        );

        List<Conditions> result = cartProductSortCollection.getRtnConditionList();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getShowType()).isEqualTo(CONDITION_TYPE_C);
        assertThat(result.get(0).getTransType()).isEqualTo(CONDITION_TYPE_D);
    }

    @Test
    public void testGetRtnConditions_trans_C_AND_trans_D() {

        Conditions transC = new Conditions();
        transC.setTransType(ORDER_PROD_TRANS_TYPE_C);
        transC.setShipMethod(PROD_SHIP_METHOD_OD);

        Conditions transD = new Conditions();
        transD.setTransType(ORDER_PROD_TRANS_TYPE_D);
        transD.setShipMethod(PROD_SHIP_METHOD_OD);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Collections.emptyList(), Collections.emptyList(), Lists.newArrayList(transC, transD)
        );

        List<Conditions> result = cartProductSortCollection.getRtnConditionList();
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getShowType()).isEqualTo(CONDITION_TYPE_B);
        assertThat(result.get(0).getTransType()).isEqualTo(ORDER_PROD_TRANS_TYPE_C);
    }

    @Test
    public void getConditionStrTest_returnY() {
        // given
        Conditions conditions = new Conditions();
        conditions.setTransType(ORDER_PROD_TRANS_TYPE_D);
        conditions.setShipMethod("OA");

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Collections.emptyList(), Collections.emptyList(), Lists.newArrayList(conditions)
        );

        // when
        String result = cartProductSortCollection.getConditionStr();

        // then
        assertThat(result).isEqualTo("Y");
    }

    @Test
    public void getConditionStrTest_returnN() {
        // given
        Conditions transC = new Conditions();
        transC.setTransType(ORDER_PROD_TRANS_TYPE_C);
        transC.setShipMethod(PROD_SHIP_METHOD_OD);

        Conditions transD = new Conditions();
        transD.setTransType(ORDER_PROD_TRANS_TYPE_D);
        transD.setShipMethod(PROD_SHIP_METHOD_OD);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Collections.emptyList(), Collections.emptyList(), Lists.newArrayList(transC, transD)
        );

        // when
        String result = cartProductSortCollection.getConditionStr();

        // then
        assertThat(result).isEqualTo("N");
    }

    @Test
    public void testGetGlobalPartnerList_파트너_글로벌_대한민국외() {
        // given
        String businessNm = "위메프";
        String operatorType = "GLOBAL";
        String countryNm = "가나";
        String infoCenter = "010-0000-0000";

        Prod prod = new Prod();
        Partner partner = new Partner();
        partner.setBusinessNm(businessNm);
        partner.setOperatorType(operatorType);
        partner.setCountryNm(countryNm);
        partner.setInfoCenter(infoCenter);
        prod.setPartner(partner);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Lists.newArrayList(prod), Collections.emptyList(), Collections.emptyList()
        );

        // when
        List<GlobalPartner> globalPartner = cartProductSortCollection.getGlobalPartnerList();

        //then
        assertThat(globalPartner.size()).isEqualTo(1);
        assertThat(globalPartner.get(0).getBusinessNm()).isEqualTo(businessNm);
        assertThat(globalPartner.get(0).getCountryNm()).isEqualTo(countryNm);
        assertThat(globalPartner.get(0).getInfoCenter()).isEqualTo(infoCenter);
    }

    @Test
    public void testGetGlobalPartnerList_파트너_글로벌_대한민국() {
        // given
        String businessNm = "위메프";
        String operatorType = "GLOBAL";
        String countryNm = "대한민국";
        String infoCenter = "010-0000-0000";

        Prod prod = new Prod();
        Partner partner = new Partner();
        partner.setBusinessNm(businessNm);
        partner.setOperatorType(operatorType);
        partner.setCountryNm(countryNm);
        partner.setInfoCenter(infoCenter);
        prod.setPartner(partner);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Lists.newArrayList(prod), Collections.emptyList(), Collections.emptyList()
        );

        // when
        List<GlobalPartner> globalPartner = cartProductSortCollection.getGlobalPartnerList();

        //then
        assertThat(globalPartner.size()).isEqualTo(0);
    }


    @Test
    public void testGetGlobalPartnerList_파트너_글로벌아닐때() {
        // given
        String businessNm = "위메프";
        String operatorType = "CORP";
        String countryNm = "대한민국";
        String infoCenter = "010-0000-0000";

        Prod prod = new Prod();
        Partner partner = new Partner();
        partner.setBusinessNm(businessNm);
        partner.setOperatorType(operatorType);
        partner.setCountryNm(countryNm);
        partner.setInfoCenter(infoCenter);
        prod.setPartner(partner);

        CartProductSortCollection cartProductSortCollection = CartProductSortCollection.create(
                Lists.newArrayList(prod), Collections.emptyList(), Collections.emptyList()
        );

        // when
        List<GlobalPartner> globalPartner = cartProductSortCollection.getGlobalPartnerList();

        //then
        assertThat(globalPartner.size()).isEqualTo(0);
    }
}
