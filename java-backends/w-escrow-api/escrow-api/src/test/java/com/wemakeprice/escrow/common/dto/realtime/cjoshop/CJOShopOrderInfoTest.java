package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

//import com.sun.xml.internal.bind.marshaller.CharacterEscapeHandler;

import com.wemakeprice.order.builder.realtime.CJOShopOderInfoOptionInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopOrderInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopOrderInfoProductBuilder;
import org.assertj.core.util.Lists;
import org.junit.Ignore;
import org.junit.Test;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;

public class CJOShopOrderInfoTest {

    @Ignore
    @Test
    public void 마셀링_테스트() throws Exception{

        JAXBContext context = JAXBContext.newInstance(CJOShopOrderInfo.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        CJOShopOrderInfo cjoShopOrderInfo =
                CJOShopOrderInfoBuilder.aCjoOrderInfo()
                        .withCjoOrderInfoProduct(
                                CJOShopOrderInfoProductBuilder.aCjoOrderInfoProduct()
                                .withNo("48287725")
                                .withGdNo("101482108")
                                .withOrderQty("1")
                                .withPrice("10000")
                                .build()
                        )
                        .withCjoOderInfoOptionInfo(
                                Lists.newArrayList(
                                CJOShopOderInfoOptionInfoBuilder.aCjoOderInfoOptionInfo()
                                .withName("옵션>옵션2")
                                .withValue("없음")
                                .withPrice("0")
                                .withQty("1")
                                .withStockNo("12046813885")
                                .build()
                                )
                        )
                        .build();

        StringWriter marshalResult = new StringWriter();
        marshaller.marshal(cjoShopOrderInfo, marshalResult);

        assertThat(marshalResult.toString()).isEqualTo(expectXml);

    }

    //exceptXml 마지막에 \n 붙여 주어야함
    //NAME 이나 VALUE 에 특수문자 encoding 된것 테스트 필요 예) > => &gt;
    private String expectXml = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<ORDERE_INFO>\n" +
            "    <PRODUCT NO=\"48287725\" GD_NO=\"101482108\" ORDER_QTY=\"1\" PRICE=\"10000\"/>\n" +
            "    <ORDER_OPTION>\n" +
            "        <OPTION_INFO>\n" +
            "            <NAME>옵션&gt;옵션2</NAME>\n" +
            "            <VALUE>없음</VALUE>\n" +
            "            <PRICE>0</PRICE>\n" +
            "            <QTY>1</QTY>\n" +
            "            <STOCK_NO>12046813885</STOCK_NO>\n" +
            "        </OPTION_INFO>\n" +
            "    </ORDER_OPTION>\n" +
            "</ORDERE_INFO>\n";
}
