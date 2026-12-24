package com.wemakeprice.escrow.common.dto.admin;

import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MassEstimateOfferProdTest {

    @Test
    public void testMakeOptValueForDb_selectedOptions() {
        List<OptionSelValue> selectedOptions = new ArrayList<>();
        selectedOptions.add(createOptionSelValue("1단계"));
        selectedOptions.add(createOptionSelValue("2단계"));
        selectedOptions.add(createOptionSelValue("3단계"));
        selectedOptions.add(createOptionSelValue("4단계"));

        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();
        massEstimateOfferProd.setSelectedOptions(selectedOptions);

        assertThat(massEstimateOfferProd.getOpt1Val()).isEqualTo("1단계");
        assertThat(massEstimateOfferProd.getOpt2Val()).isEqualTo("2단계 | 3단계 | 4단계");
    }

    @Test
    public void testMakeOptValueForDb_1depth() {
        List<OptionSelValue> selectedOptions = new ArrayList<>();
        selectedOptions.add(createOptionSelValue("1단계"));

        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();
        massEstimateOfferProd.setSelectedOptions(selectedOptions);

        assertThat(massEstimateOfferProd.getOpt1Val()).isEqualTo("1단계");
        assertThat(massEstimateOfferProd.getOpt2Val()).isNull();
    }

    @Test
    public void testMakeOptValueForDb_selOptVal() {
        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();
        massEstimateOfferProd.setSelOptVal(Lists.newArrayList("1단계", "2단계", "3단계", "4단계"));
        assertThat(massEstimateOfferProd.getOpt1Val()).isEqualTo("1단계");
        assertThat(massEstimateOfferProd.getOpt2Val()).isEqualTo("2단계 | 3단계 | 4단계");
    }

    @Test
    public void testMakeOptValueForDb_selOptVal_1depth() {
        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();
        massEstimateOfferProd.setSelOptVal(Lists.newArrayList("1단계"));
        assertThat(massEstimateOfferProd.getOpt1Val()).isEqualTo("1단계");
        assertThat(massEstimateOfferProd.getOpt2Val()).isNull();
    }

    @Test
    public void testMakeOptValueForDb_noOpt() {
        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();

        assertThat(massEstimateOfferProd.getOpt1Val()).isNull();
        assertThat(massEstimateOfferProd.getOpt2Val()).isNull();
    }

    @Test
    public void testMakeOptValueForDb_oldVersion() {
        MassEstimateOfferProd massEstimateOfferProd = new MassEstimateOfferProd();
        massEstimateOfferProd.setOpt1Val("abc");
        massEstimateOfferProd.setOpt2Val("123");

        assertThat(massEstimateOfferProd.getOpt1Val()).isEqualTo("abc");
        assertThat(massEstimateOfferProd.getOpt2Val()).isEqualTo("123");
    }

    private OptionSelValue createOptionSelValue(String optVal) {
        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptVal(optVal);
        return optionSelValue;
    }
}