package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoOptionInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoProductBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;

import static org.assertj.core.api.Assertions.assertThat;

public class CJOShopStockRemainInfoTest {

    @Test
    public void 언마셀링_테스트() throws Exception{
        JAXBContext context = JAXBContext.newInstance(CJOShopStockRemainInfo.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        StringReader reader = new StringReader(testXml);

        CJOShopStockRemainInfo cjoShopStockRemainInfo = (CJOShopStockRemainInfo) unmarshaller.unmarshal(reader);

        assertThat(expectDto()).isEqualTo(cjoShopStockRemainInfo);

    }
    // NAME 이나 VALUE에 특수문자 포함 후 <![CDATA[]]> 감싸서 테스트 필요
   private final String testXml =
            "<?xml version=\"1.0\" encoding=\"utf-8\" ?>\n" +
                    "<STOCK_REMAIN_INFO>\n" +
                    "<PRODUCT NO=\"48287725\" REMAIN_YN=\"N\" GOODS_QTY=\"0\" />\n" +
                    "<ORDER_OPTION>\n" +
                    "<OPTION_INFO>\n" +
                    "<NAME><![CDATA[옵션>옵션2]]></NAME>\n" +
                    "<VALUE><![CDATA[없음]]></VALUE>\n" +
                    "<REMAIN_YN>N</REMAIN_YN>\n" +
                    "<GOODS_QTY>0</GOODS_QTY>\n" +
                    "<STOCK_NO>12046813885</STOCK_NO>\n" +
                    "</OPTION_INFO>\n" +
                    "</ORDER_OPTION>\n" +
                    "</STOCK_REMAIN_INFO>\n";

    private CJOShopStockRemainInfo expectDto(){

        return CJOShopStockRemainInfoBuilder.aCjoStockRemainInfo()
                .withCjoStockRemainInfoProduct(
                        CJOShopStockRemainInfoProductBuilder.aCjoStockRemainInfoProduct()
                                .withNo("48287725")
                                .withRemainYn("N")
                                .withGoodsQty("0")
                                .build()
                )
                .withCjoStockRemainInfoOptionInfo(
                        Lists.newArrayList(
                         CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                        .withName("옵션>옵션2")
                        .withValue("없음")
                        .withRemainYn("N")
                        .withGoodsQty("0")
                        .withStockNo("12046813885")
                        .build()
                        )
                )
                .build();
    }





}
