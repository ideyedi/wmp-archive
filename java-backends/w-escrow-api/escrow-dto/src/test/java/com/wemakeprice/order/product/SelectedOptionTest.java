package com.wemakeprice.order.product;

import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.order.builder.product.OptionBuilder;
import org.junit.Test;

import static com.wemakeprice.order.builder.product.OptionValueBuilder.anOptionValue;
import static org.assertj.core.api.Assertions.assertThat;

public class SelectedOptionTest {
    @Test
    public void testFindOption_1depth() {
        long optionNo = 331;
        Option option = OptionBuilder.anOption().values(
                anOptionValue().optNo(1),
                anOptionValue().optNo(optionNo)
        ).build();

        SelectedOption result = option.getSel().getSelectedOption(optionNo);
        assertThat(result.get().getOptNo()).isEqualTo(optionNo);
    }

    @Test
    public void testFindOption_2depth() {
        long optionNo = 331;
        Option option = OptionBuilder.anOption().values(
                anOptionValue().optNo(1).values(anOptionValue().optNo(11)),
                anOptionValue().optNo(2).values(anOptionValue().optNo(22), anOptionValue().optNo(23),
                        anOptionValue().optNo(optionNo).optVal("this"))
        ).build();

        SelectedOption result = option.getSel().getSelectedOption(optionNo);
        assertThat(result.get().getOptNo()).isEqualTo(optionNo);
        assertThat(result.get().getOptVal()).isEqualTo("this");
    }

    @Test
    public void testFindOption_5depth() {
        long optionNo = 331;
        Option option = OptionBuilder.anOption().values(
                anOptionValue().optNo(1).values(
                        anOptionValue().optNo(11).values(
                                anOptionValue().optNo(111).values(
                                        anOptionValue().optNo(1111).values(anOptionValue().optNo(11111))
                                )
                        )
                ),
                anOptionValue().optNo(2).values(
                        anOptionValue().optNo(22).values(
                                anOptionValue().optNo(221)
                                        .values(anOptionValue().optNo(2211).values(anOptionValue().optNo(22111))),
                                anOptionValue().optNo(222)
                                        .values(anOptionValue().optNo(2221).values(anOptionValue().optNo(22211))),
                                anOptionValue().optNo(223)
                                        .values(anOptionValue().optNo(2223).values(anOptionValue().optNo(optionNo).optVal("thiss")))
                        ),
                        anOptionValue().optNo(23),
                        anOptionValue().optNo(24)
                )
        ).build();

        SelectedOption result = option.getSel().getSelectedOption(optionNo);
        assertThat(result.get().getOptNo()).isEqualTo(optionNo);
        assertThat(result.get().getOptVal()).isEqualTo("thiss");
    }

    @Test
    public void testFindOption_2depth_not_found() {
        Option option = OptionBuilder.anOption().values(
                anOptionValue().optNo(1).values(anOptionValue().optNo(11)),
                anOptionValue().optNo(2).values(anOptionValue().optNo(22), anOptionValue().optNo(23),
                        anOptionValue().optNo(24).optVal("this"))
        ).build();

        SelectedOption result = option.getSel().getSelectedOption(244);
        assertThat(result.isEmpty()).isTrue();
    }
}