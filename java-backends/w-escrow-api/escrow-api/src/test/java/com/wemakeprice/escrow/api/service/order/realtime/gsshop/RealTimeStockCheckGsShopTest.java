package com.wemakeprice.escrow.api.service.order.realtime.gsshop;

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
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProd;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.OptionValueBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.builder.realtime.GSShopProdBuilder;
import com.wemakeprice.order.builder.realtime.GSShopProductBuilder;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RealTimeStockCheckGsShopTest {

    @InjectMocks
    private RealTimeCheckGsShop realTimeStockCheckGsShop;
    @Mock
    private GSShopApiClient gsShopApiClient;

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
    public void 재고체크_정상() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build()
        ).build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request);
        verify(gsShopApiClient).stockCheck(any(), any());
        assertThat(gsShopStockResponse.getResultCode()).isEqualTo("200");
    }

    @Test
    public void 재고체크_재고품절() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder()
            .withGSShopProds(GSShopProdBuilder.aGSShopProdBuilder()
                .withStockStat(GSShopStockStatus.SOLD_OUT.getCode())
                .build()
            )
            .build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_재고품절_상품_여러개() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SOLD_OUT.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build()
        ).build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_재고상품_부족_여러개() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.STOCK_SHORTAGE.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build()
        ).build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_정의되지않은오류_상품_여러개() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat("05").build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build()
        ).build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_가격상이_상품_여러개() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.PRICE_DIFFERENT.getCode()).build()
        ).build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void 재고체크_연동실패() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        PartnerStockMapping partnerStockMapping = this.createGsPartnerStockMapping();
        OrderRequest request = this.createGsShopOrderRequest();

        GSShopProduct gsShopStockResponse = GSShopProductBuilder.aGSShopProductBuilder().withGSShopProds(
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build(),
            GSShopProdBuilder.aGSShopProdBuilder().withStockStat(GSShopStockStatus.SUCCESS.getCode()).build()
        ).withdWithResultCode("500").build();

        when(gsShopApiClient.stockCheck(any(), any()))
            .thenReturn(gsShopStockResponse);

        assertThatThrownBy(() -> realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request))
            .isInstanceOf(RealTimeStockPriceException.class);
    }

    @Test
    public void test_getProdStockInfo() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createGsShopOrderRequest();

        // GS_SHOP_PROD
        List<GSShopProd> gsShopProds = realTimeStockCheckGsShop.makeStockCheckRequest(request, "gsshopapi").getProduct();

        assertThat(gsShopProds).hasSize(1);
        assertThat(gsShopProds.get(0).getPrdNo()).isEqualTo(String.valueOf(1234L));
        assertThat(gsShopProds.get(0).getOrdQty()).isEqualTo(String.valueOf(3));
        assertThat(gsShopProds.get(0).getStockNo()).isEqualTo(String.valueOf(1000));
        assertThat(gsShopProds.get(0).getSellerStockCd()).isEqualTo("opt1");

        // GS_SHOP_STG
        List<GSShopProd> gsShopStgs = realTimeStockCheckGsShop.makeStockCheckRequest(request, "gsshop01").getProduct();

        assertThat(gsShopStgs).hasSize(3);
        assertThat(gsShopStgs.get(0).getPrdNo()).isEqualTo(String.valueOf(253125L));
        assertThat(gsShopStgs.get(0).getOrdQty()).isEqualTo(String.valueOf(2));
        assertThat(gsShopStgs.get(0).getStockNo()).isEqualTo(String.valueOf(2000));
        assertThat(gsShopStgs.get(0).getSellerStockCd()).isEqualTo("opt2");

        assertThat(gsShopStgs.get(1).getPrdNo()).isEqualTo(String.valueOf(253125L));
        assertThat(gsShopStgs.get(1).getOrdQty()).isEqualTo(String.valueOf(7));
        assertThat(gsShopStgs.get(1).getStockNo()).isEqualTo(String.valueOf(3000));
        assertThat(gsShopStgs.get(1).getSellerStockCd()).isEqualTo("opt3");

        assertThat(gsShopStgs.get(2).getPrdNo()).isEqualTo(String.valueOf(5151515L));
        assertThat(gsShopStgs.get(2).getOrdQty()).isEqualTo(String.valueOf(5));
        assertThat(gsShopStgs.get(2).getStockNo()).isEqualTo(String.valueOf(90));
        assertThat(gsShopStgs.get(2).getSellerStockCd()).isEqualTo("optSel");
    }

    private PartnerStockMapping createGsPartnerStockMapping() {
        PartnerStockMapping partnerStockMapping = new PartnerStockMapping();
        partnerStockMapping.setPartnerId("gsshopapi");
        partnerStockMapping.setPartnerNm("GSShop");
        partnerStockMapping.setPartnerMappingUrl("http://btob.gsshop.com/api/order/gsOrdPsblChk/1036.gs");

        return partnerStockMapping;
    }

    private OrderRequest createGsShopOrderRequest() {
        return OrderRequestBuilder.anOrderRequest()
            .withProducts(
                ProductBuilder.aProduct()
                    .withProductNo(1234L)
                    .withPartnerId("gsshopapi")
                    .withOption(OptionBuilder.anOption()
                        .values(OptionValueBuilder.anOptionValue()
                            .sellerOptCd("opt1")
                            .optNo(1000)
                        )
                    )
                    .build()
                , ProductBuilder.aProduct()
                    .withProductNo(253125L)
                    .withPartnerId("gsshop01")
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
                    .withPartnerId("gsshop01")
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
                        .withOrderOpt(
                            OrderOptBuilder.anOrderOpt()
                                .withOptNo(90)
                                .withOptQty(5)
                        )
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
