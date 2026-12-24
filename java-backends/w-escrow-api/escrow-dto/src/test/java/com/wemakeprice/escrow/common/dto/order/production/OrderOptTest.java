package com.wemakeprice.escrow.common.dto.order.production;


import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.order.builder.product.OptionBuilder;
import org.junit.Test;

import static com.wemakeprice.order.builder.product.OptionValueBuilder.anOptionValue;
import static org.assertj.core.api.Assertions.assertThat;

public class OrderOptTest {

    @Test
    public void makeOptValueForDbString_5depth() {

        long optionNo = 10001;
        Option option = OptionBuilder.anOption().values(
                anOptionValue().optNo(0).optVal("블랙")
                        .values(anOptionValue().optNo(0).optVal("FREE")
                                .values(anOptionValue().optNo(0).optVal("종이")
                                        .values(anOptionValue().optNo(0).optVal("가정용")
                                                .values(anOptionValue().optNo(10001).optVal("1단"))
                                        )
                                )
                        ),
                anOptionValue().optNo(0).optVal("화이트")
                        .values(anOptionValue().optNo(0).optVal("M")
                                .values(anOptionValue().optNo(0).optVal("알루미늄")
                                        .values(anOptionValue().optNo(0).optVal("산업용")
                                                .values(anOptionValue().optNo(20001).optVal("2단"))
                                        )
                                )
                        )
        ).optDepth(5).build();
        option.getSel().setOptTitle1("색상");
        option.getSel().setOptTitle2("사이즈");
        option.getSel().setOptTitle3("소재");
        option.getSel().setOptTitle4("용도");
        option.getSel().setOptTitle5("타입");

        OrderOpt orderOpt = new OrderOpt();
        orderOpt.setOptNo(optionNo);
        orderOpt.setSopt2TitleForDb(option.getSel());
        orderOpt.setSopt2ValForDb(option.getSel());

        assertThat(orderOpt.getSopt2Title()).isEqualTo("사이즈 | 소재 | 용도 | 타입");
        assertThat(orderOpt.getSopt2Val()).isEqualTo("FREE | 종이 | 가정용 | 1단");
    }

}