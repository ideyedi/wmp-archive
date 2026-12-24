package com.wemakeprice.order.realtime;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockProductInfo;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStock;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static com.wemakeprice.order.builder.create.BundleBuilder.aBundle;
import static com.wemakeprice.order.builder.create.OrderOptBuilder.anOrderOpt;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static com.wemakeprice.order.builder.product.OptionBuilder.anOption;
import static com.wemakeprice.order.builder.product.OptionValueBuilder.anOptionValue;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

public class WmpPartnerStockCreatorTest {

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testCreate_1option() {
        long productNo = 32131L;
        long optionNo = 3L;

        OrderProd orderProd = anOrderProd()
            .withProductNo(productNo)
            .withOrderOpt(anOrderOpt()
                .withOptNo(optionNo)
                .withOptQty(4))
            .withProdQty(3)
            .build();
        Prod prod = aProduct()
            .withProductNo(productNo)
            .withOption(anOption()
                .optionUse(true)
                .optTitles("title1")
                .values(
                    anOptionValue()
                        .optNo(optionNo)
                        .optVal("val1")
                        .sellerOptCd("sellerOptCD")))
            .build();

        OrderRequest orderRequest = anOrderRequest()
            .withBundles(aBundle().withOrderProd(orderProd))
            .withProducts(prod).build();

        List<WmpPartnerStock> result = WmpPartnerStockCreator.from(orderRequest);

        assertThat(result.size()).isEqualTo(1);

        WmpPartnerStockProductInfo productInfo = result.get(0).getProductInfo();

        assertThat(productInfo.getProductNo()).isEqualTo(prod.getProdNo());
        assertThat(productInfo.getBuyQty()).isEqualTo(3);

        assertThat(productInfo.getOptionInfo().get(0).getSelectOptionTitle1()).isEqualTo("title1");
        assertThat(productInfo.getOptionInfo().get(0).getOptionValue1()).isEqualTo("val1");
        assertThat(productInfo.getOptionInfo().get(0).getBuyQty()).isEqualTo(4);
        assertThat(productInfo.getOptionInfo().get(0).getSellerOptionCode()).isEqualTo("sellerOptCD");
    }

    @Test
    public void testCreate_2option() {
        long productNo = 100L;
        long optionNo1 = 3L;
        long optionNo2 = 11L;
        OrderProd orderProd = anOrderProd()
            .withProductNo(productNo)
            .withOrderOpt(
                anOrderOpt().withOptNo(optionNo1).withOptQty(4),
                anOrderOpt().withOptNo(optionNo2).withOptQty(2))
            .withProdQty(3)
            .build();

        Prod prod = aProduct()
            .withProductNo(productNo)
            .withOption(anOption()
                .optionUse(true)
                .optTitles("title1")
                .values(
                    anOptionValue()
                        .optNo(optionNo1)
                        .optVal("val1")
                        .sellerOptCd("sellerOptCD"),
                    anOptionValue()
                        .optNo(optionNo2)
                        .optVal("val1_2")
                        .sellerOptCd("sellerOptCD_2")))
            .build();

        OrderRequest orderRequest = anOrderRequest()
            .withBundles(aBundle().withOrderProd(orderProd))
            .withProducts(prod).build();

        List<WmpPartnerStock> result = WmpPartnerStockCreator.from(orderRequest);

        assertThat(result.size()).isEqualTo(1);

        WmpPartnerStockProductInfo productInfo = result.get(0).getProductInfo();

        assertThat(productInfo.getOptionInfo().size()).isEqualTo(2);
        assertThat(productInfo.getOptionInfo().get(0).getSelectOptionTitle1()).isEqualTo("title1");
        assertThat(productInfo.getOptionInfo().get(0).getOptionValue1()).isEqualTo("val1");
        assertThat(productInfo.getOptionInfo().get(0).getBuyQty()).isEqualTo(4);
        assertThat(productInfo.getOptionInfo().get(0).getSellerOptionCode()).isEqualTo("sellerOptCD");

        assertThat(productInfo.getOptionInfo().get(1).getSelectOptionTitle1()).isEqualTo("title1");
        assertThat(productInfo.getOptionInfo().get(1).getOptionValue1()).isEqualTo("val1_2");
        assertThat(productInfo.getOptionInfo().get(1).getBuyQty()).isEqualTo(2);
        assertThat(productInfo.getOptionInfo().get(1).getSellerOptionCode()).isEqualTo("sellerOptCD_2");
    }

    @Test
    public void testCreate_no_use_option() {
        long productNo = 100L;
        long optionNo1 = 3L;
        long optionNo2 = 11L;
        OrderProd orderProd = anOrderProd()
            .withProductNo(productNo)
            .withOrderOpt(anOrderOpt()
                .withOptNo(optionNo2)
                .withOptQty(2))
            .withProdQty(3)
            .build();

        Prod product = aProduct()
            .withProductNo(productNo)
            .withOption(anOption()
                .optionUse(false)
                .optTitles("title1")
                .values(
                    anOptionValue()
                        .optNo(optionNo1)
                        .optVal("val1")
                        .sellerOptCd("sellerOptCD"),
                    anOptionValue()
                        .optNo(optionNo2)
                        .optVal("val1_2")
                        .sellerOptCd("sellerOptCD_2")))
            .build();

        OrderRequest orderRequest = anOrderRequest()
            .withBundles(aBundle().withOrderProd(orderProd))
            .withProducts(product).build();

        List<WmpPartnerStock> result = WmpPartnerStockCreator.from(orderRequest);

        assertThat(result.get(0).getProductInfo().getOptionInfo()).isNullOrEmpty();
    }
}
