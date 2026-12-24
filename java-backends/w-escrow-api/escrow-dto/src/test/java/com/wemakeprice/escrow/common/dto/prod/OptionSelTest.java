package com.wemakeprice.escrow.common.dto.prod;


import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OptionSelTest {

    @Test
    public void testGetOptTitles_5depth() {
        int depth = 5;
        OptionSel optionSel = new OptionSel();
        optionSel.setOptDepth(depth);
        optionSel.setOptTitle1("색상");
        optionSel.setOptTitle2("사이즈");
        optionSel.setOptTitle3("소재");
        optionSel.setOptTitle4("용도");
        optionSel.setOptTitle5("타입");

        assertThat(optionSel.getOptTitles().size()).isEqualTo(depth);
        assertThat(optionSel.getOptTitles().get(1)).isEqualTo("사이즈");
        assertThat(optionSel.getOptTitles().get(4)).isEqualTo("타입");
    }

    @Test
    public void testGetOptTitles_2depth() {
        int depth = 2;
        OptionSel optionSel = new OptionSel();
        optionSel.setOptDepth(depth);
        optionSel.setOptTitle1("색상");
        optionSel.setOptTitle2("사이즈");

        assertThat(optionSel.getOptTitles().size()).isEqualTo(depth);
        assertThat(optionSel.getOptTitles().get(1)).isEqualTo("사이즈");
    }

    @Test
    public void testGetOptTitles_abnormal() {
        int depth = 4;
        OptionSel optionSel = new OptionSel();
        optionSel.setOptDepth(depth);
        optionSel.setOptTitle1("색상");
        optionSel.setOptTitle2("사이즈");
        optionSel.setOptTitle3("   ");
        optionSel.setOptTitle4("용도");

        assertThat(optionSel.getOptTitles().size()).isEqualTo(depth);
        assertThat(optionSel.getOptTitles().get(3)).isEqualTo("용도");
    }
}