package com.wemakeprice.escrow.api.service.order.realtime.hnsmall;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProdOption;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockProduct;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse.HnsMallStockData;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse.HnsMallStockError;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.OptionValueBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import java.util.List;
import org.assertj.core.util.Lists;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RealTimeStockCheckHnsMallTest {

    @InjectMocks
    private RealTimeCheckHnsMall realTimeStockCheckHnsMall;
    @Mock
    private HnsMallApiClient hnsMallApiClient;

    private static MockedStatic<AppPlatformUtils> appPlatformUtils;

    @Before
    public void setUp() {
        appPlatformUtils = mockStatic(AppPlatformUtils.class);
    }

    @After
    public void close() {
        appPlatformUtils.close();
    }

    @Test
    public void test_createHnsMallOrderInfo() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createHnsMallOrderRequest();

        // hnsmall
        HnsMallStockRequest hnsMallStockRequest = realTimeStockCheckHnsMall.makeStockCheckRequest(request, "hnsmall");

        assertThat(hnsMallStockRequest.getPartnerId()).isEqualTo("PAWMP");
        assertThat(hnsMallStockRequest.getProductInfo()).hasSize(2);

        List<HnsMallStockProduct> hnsMallStockProducts = hnsMallStockRequest.getProductInfo();
        assertThat(hnsMallStockProducts.get(0).getProductNo()).isEqualTo(1234L);
        assertThat(hnsMallStockProducts.get(1).getProductNo()).isEqualTo(5151515L);
        assertThat(hnsMallStockProducts.get(0).getBuyQty()).isEqualTo(3);

        List<HnsMallStockProdOption> hnsMallStockProdOptions = hnsMallStockProducts.get(0).getOption();
        assertThat(hnsMallStockProdOptions).hasSize(1);
        assertThat(hnsMallStockProdOptions.get(0).getBuyQty()).isEqualTo(3);
        assertThat(hnsMallStockProdOptions.get(0).getSellerOptionCode()).isEqualTo("opt1");

        // hnsmalltv
        HnsMallStockRequest hnsMallTvStockRequest = realTimeStockCheckHnsMall.makeStockCheckRequest(request, "hnsmalltv");

        assertThat(hnsMallTvStockRequest.getProductInfo()).hasSize(1);

        HnsMallStockProduct hnsMallTvStockProduct = hnsMallTvStockRequest.getProductInfo().get(0);
        assertThat(hnsMallTvStockProduct.getProductNo()).isEqualTo(253125L);
        assertThat(hnsMallTvStockProduct.getBuyQty()).isEqualTo(9);

        List<HnsMallStockProdOption> hnsMallStockTvProdOptions = hnsMallTvStockProduct.getOption();
        assertThat(hnsMallStockTvProdOptions).hasSize(2);
        assertThat(hnsMallStockTvProdOptions.get(0).getBuyQty()).isEqualTo(2);
        assertThat(hnsMallStockTvProdOptions.get(1).getBuyQty()).isEqualTo(7);
        assertThat(hnsMallStockTvProdOptions.get(0).getSellerOptionCode()).isEqualTo("opt2");
        assertThat(hnsMallStockTvProdOptions.get(1).getSellerOptionCode()).isEqualTo("opt3");
    }

    @Test
    public void 재고체크_정상() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createHnsMallOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createHnSPartnerStockMapping("hnsmall");

        HnsMallStockData hnsMallStockData = new HnsMallStockData();
        hnsMallStockData.setPartnerId("PAWMP");
        hnsMallStockData.setOrderYn("Y");

        HnsMallStockResponse hnsMallStockResponse = new HnsMallStockResponse();
        hnsMallStockResponse.setData(hnsMallStockData);

        when(hnsMallApiClient.stockCheck(any(), any())).thenReturn(hnsMallStockResponse);

        realTimeStockCheckHnsMall.stockCheck(partnerStockMapping, request);
        verify(hnsMallApiClient).stockCheck(any(), any());
    }

    @Test
    public void 재고체크_부족()  {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createHnsMallOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createHnSPartnerStockMapping("hnsmalltv");

        HnsMallStockData hnsMallStockData = new HnsMallStockData();
        hnsMallStockData.setPartnerId("PAWMP");
        hnsMallStockData.setOrderYn("N");

        HnsMallStockResponse hnsMallStockResponse = new HnsMallStockResponse();
        hnsMallStockResponse.setData(hnsMallStockData);

        when(hnsMallApiClient.stockCheck(any(), any())).thenReturn(hnsMallStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckHnsMall.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_오류() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createHnsMallOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createHnSPartnerStockMapping("hnsmalltv");

        HnsMallStockError hnsMallStockError = new HnsMallStockError();
        hnsMallStockError.setStatus("999");
        hnsMallStockError.setTitle("인증오류");
        hnsMallStockError.setDetail("partnerId 인증오류 발생");

        HnsMallStockResponse hnsMallStockResponse = new HnsMallStockResponse();
        hnsMallStockResponse.setErrors(Lists.newArrayList(hnsMallStockError));

        when(hnsMallApiClient.stockCheck(any(), any())).thenReturn(hnsMallStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckHnsMall.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    private PartnerStockMapping createHnSPartnerStockMapping(String partnerId) {
        PartnerStockMapping partnerStockMapping = new PartnerStockMapping();
        partnerStockMapping.setPartnerId(partnerId);
        partnerStockMapping.setPartnerNm("HnSMall");
        partnerStockMapping.setPartnerMappingUrl("https://api.hnsmall.com:1443/ptn/TP06.json");

        return partnerStockMapping;
    }

    private OrderRequest createHnsMallOrderRequest() {
        return OrderRequestBuilder.anOrderRequest()
            .withProducts(
                ProductBuilder.aProduct()
                    .withProductNo(1234L)
                    .withPartnerId("hnsmall")
                    .withOption(OptionBuilder.anOption()
                        .values(OptionValueBuilder.anOptionValue()
                            .sellerOptCd("opt1")
                            .optNo(1000)
                        )
                    )
                    .build()
                , ProductBuilder.aProduct()
                    .withProductNo(253125L)
                    .withPartnerId("hnsmalltv")
                    .withOption(OptionBuilder.anOption()
                        .values(
                            OptionValueBuilder.anOptionValue()
                                .sellerOptCd("opt2")
                                .optNo(2000)
                            , OptionValueBuilder.anOptionValue()
                                .sellerOptCd("opt3")
                                .optNo(3000)
                        )
                    )
                    .build()
                , ProductBuilder.aProduct()
                    .withProductNo(5151515L)
                    .withPartnerId("hnsmall")
                    .withOption(OptionBuilder.anOption()
                        .values(OptionValueBuilder.anOptionValue()
                            .sellerOptCd("optSel")
                            .optNo(90)
                        )
                    )
                    .build()
                , ProductBuilder.aProduct()
                    .withProductNo(77777L)
                    .withPartnerId("escrow")
                    .withOption(OptionBuilder.anOption()
                        .values(OptionValueBuilder.anOptionValue()
                            .sellerOptCd("optSel")
                            .optNo(90)
                        )
                    )
                    .build()
            )
            .withBundles(BundleBuilder.aBundle()
                .withOrderProd(
                    OrderProdBuilder.anOrderProd()
                        .withProductNo(1234L)
                        .withProdQty(3)
                        .withOrderOpt(OrderOptBuilder.anOrderOpt()
                            .withOptNo(1000)
                            .withOptQty(3)
                        )
                        .build()
                    , OrderProdBuilder.anOrderProd()
                        .withProductNo(253125L)
                        .withProdQty(9)
                        .withOrderOpt(
                            OrderOptBuilder.anOrderOpt()
                                .withOptNo(2000)
                                .withOptQty(2)
                            , OrderOptBuilder.anOrderOpt()
                                .withOptNo(3000)
                                .withOptQty(7)
                        )
                        .build()
                    , OrderProdBuilder.anOrderProd()
                        .withProductNo(5151515)
                        .withProdQty(5)
                        .build()
                    , OrderProdBuilder.anOrderProd()
                        .withProductNo(77777L)
                        .withProdQty(7)
                        .build()
                )
            )
            .build();
    }
}
