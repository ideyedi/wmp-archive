package com.wemakeprice.escrow.api.service.order.realtime.cjoshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOderInfoOptionInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.OptionValueBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoOptionInfoBuilder;
import com.wemakeprice.order.builder.realtime.CJOShopStockRemainInfoProductBuilder;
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
public class RealTimeStockCheckCjoShopTest {

    @InjectMocks
    private RealTimeCheckCjoShop realTimeStockCheckCjoShop;
    @Mock
    private CJOShopApiClient cjoShopApiClient;

    private static MockedStatic<AppPlatformUtils> appPlatformUtils;

    @Before
    public void setUp() {
        appPlatformUtils = mockStatic(AppPlatformUtils.class);
    }

    @After
    public void close() {
        appPlatformUtils.close();
    }

    /**
     * 재고량을 반환하나 잘못 된 옶션 코드가 들어가도 goodsQty 0에 remainYn N을 반환하며
     * 기타 가격 불일치나 cjo 상품 사용불가 설정도 동일한 형태로 반환하여 정확한 오류 내역을 알 수 없음
     * 즉, 옵션의 remainYn이 모두 Y인 정상 케이스가 됨
     */
    @Test
    public void 정상_처리() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createCjoShopOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createCJPartnerStockMapping("cjmall0");

        CJOShopStockRemainInfo cjoShopStockRemainInfo = CJOShopStockRemainInfoBuilder.aCjoStockRemainInfo()
            .withCjoStockRemainInfoProduct(
                CJOShopStockRemainInfoProductBuilder.aCjoStockRemainInfoProduct()
                    .withRemainYn("Y")
                    .build()
            )
            .withCjoStockRemainInfoOptionInfo(Lists.newArrayList(
                CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("opt1")
                    .withRemainYn("Y")
                    .withGoodsQty("3")
                    .build()
                , CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("optSel")
                    .withRemainYn("Y")
                    .withGoodsQty("5")
                    .build())
            )
            .build();

        when(cjoShopApiClient.stockCheck(any(), any())).thenReturn(cjoShopStockRemainInfo);

        realTimeStockCheckCjoShop.stockCheck(partnerStockMapping, request);
        verify(cjoShopApiClient, times(2)).stockCheck(any(), any());
    }

    @Test
    public void 정상_처리2() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createCjoShopOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createCJPartnerStockMapping("cjoshopping");

        CJOShopStockRemainInfo cjoShopStockRemainInfo = CJOShopStockRemainInfoBuilder.aCjoStockRemainInfo()
            .withCjoStockRemainInfoProduct(
                CJOShopStockRemainInfoProductBuilder.aCjoStockRemainInfoProduct()
                    .withRemainYn("Y")
                    .build()
            )
            .withCjoStockRemainInfoOptionInfo(Lists.newArrayList(
                CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("opt2")
                    .withRemainYn("Y")
                    .withGoodsQty("7")
                    .build()
                , CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("opt3")
                    .withRemainYn("Y")
                    .withGoodsQty("2")
                    .build())
            )
            .build();

        when(cjoShopApiClient.stockCheck(any(), any())).thenReturn(cjoShopStockRemainInfo);

        realTimeStockCheckCjoShop.stockCheck(partnerStockMapping, request);
        verify(cjoShopApiClient).stockCheck(any(), any());
    }

    @Test
    public void 그외_제대로_정의되지_않은오류_skip() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createCjoShopOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createCJPartnerStockMapping("cjmall0");

        CJOShopStockRemainInfo cjoShopStockRemainInfo = CJOShopStockRemainInfoBuilder.aCjoStockRemainInfo()
            .withCjoStockRemainInfoProduct(CJOShopStockRemainInfoProductBuilder.aCjoStockRemainInfoProduct()
                .withRemainYn("Y")
                .build())
            .withCjoStockRemainInfoOptionInfo(Lists.newArrayList(
                CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("opt1")
                    .withRemainYn("N")
                    .withGoodsQty("50")
                    .build()
                , CJOShopStockRemainInfoOptionInfoBuilder.aCjoStockRemainInfoOptionInfo()
                    .withStockNo("optSel")
                    .withRemainYn("Y")
                    .withGoodsQty("5")
                    .build())
            ).build();

        when(cjoShopApiClient.stockCheck(any(), any())).thenReturn(cjoShopStockRemainInfo);

        // 파트너사 요청으로 에러 무시
        realTimeStockCheckCjoShop.stockCheck(partnerStockMapping, request);
        verify(cjoShopApiClient, times(2)).stockCheck(any(), any());
//        assertThatThrownBy(() -> realTimeStockCjoShop.stock(request, "cjmall0"))
//            .isInstanceOf(InvalidRequestParameterException.class)
//            .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5118.getMessage());
    }

    @Test
    public void test_getCjoShopOrderInfo() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createCjoShopOrderRequest();

        List<CJOShopOrderInfo> cjoShopOrderInfos1 = realTimeStockCheckCjoShop.makeStockCheckRequests(request, "cjmall0");

        assertThat(cjoShopOrderInfos1).hasSize(2);
        assertThat(cjoShopOrderInfos1.get(0).getPartnerId()).isEqualTo("cjmall0");
        assertThat(cjoShopOrderInfos1.get(0).getCjoShopOrderInfoProduct().getGdNo()).isEqualTo(String.valueOf(0));
        assertThat(cjoShopOrderInfos1.get(0).getCjoShopOrderInfoProduct().getOrderQty()).isEqualTo(String.valueOf(3));

        List<CJOShopOderInfoOptionInfo> cjoShopOptionInfos1 = cjoShopOrderInfos1.get(0).getCjoShopOderInfoOptionInfo();
        assertThat(cjoShopOptionInfos1).hasSize(1);
        assertThat(cjoShopOptionInfos1.get(0).getQty()).isEqualTo(String.valueOf(3));
        assertThat(cjoShopOptionInfos1.get(0).getStockNo()).isEqualTo("opt1");

        assertThat(cjoShopOrderInfos1.get(1).getPartnerId()).isEqualTo("cjmall0");
        assertThat(cjoShopOrderInfos1.get(1).getCjoShopOrderInfoProduct().getGdNo()).isEqualTo(String.valueOf(0));
        assertThat(cjoShopOrderInfos1.get(1).getCjoShopOrderInfoProduct().getOrderQty()).isEqualTo(String.valueOf(5));

        List<CJOShopOderInfoOptionInfo> cjoShopOptionInfos2 = cjoShopOrderInfos1.get(1).getCjoShopOderInfoOptionInfo();
        assertThat(cjoShopOptionInfos2).hasSize(1);
        assertThat(cjoShopOptionInfos2.get(0).getQty()).isEqualTo(String.valueOf(5));
        assertThat(cjoShopOptionInfos2.get(0).getStockNo()).isEqualTo("optSel");

        List<CJOShopOrderInfo> cjoShopOrderInfos2 = realTimeStockCheckCjoShop.makeStockCheckRequests(request, "cjoshopping");

        assertThat(cjoShopOrderInfos2).hasSize(1);
        assertThat(cjoShopOrderInfos2.get(0).getPartnerId()).isEqualTo("cjoshopping");
        assertThat(cjoShopOrderInfos2.get(0).getCjoShopOrderInfoProduct().getGdNo()).isEqualTo(String.valueOf(0));
        assertThat(cjoShopOrderInfos2.get(0).getCjoShopOrderInfoProduct().getOrderQty()).isEqualTo(String.valueOf(9));

        List<CJOShopOderInfoOptionInfo> cjoShopOptionInfos3 = cjoShopOrderInfos2.get(0).getCjoShopOderInfoOptionInfo();
        assertThat(cjoShopOptionInfos3).hasSize(2);
        assertThat(cjoShopOptionInfos3.get(0).getQty()).isEqualTo(String.valueOf(2));
        assertThat(cjoShopOptionInfos3.get(0).getStockNo()).isEqualTo("opt2");
        assertThat(cjoShopOptionInfos3.get(1).getQty()).isEqualTo(String.valueOf(7));
        assertThat(cjoShopOptionInfos3.get(1).getStockNo()).isEqualTo("opt3");
    }

    @Test
    public void realTimeCheckCjoShop_예외오류() {
        when(AppPlatformUtils.getAppPlatform()).thenReturn(AppPlatform.WMP);

        OrderRequest request = this.createCjoShopOrderRequest();
        PartnerStockMapping partnerStockMapping = this.createCJPartnerStockMapping("cjmall0");

        when(cjoShopApiClient.stockCheck(any(), any()))
            .thenThrow(new InvalidRequestParameterException(""));
        realTimeStockCheckCjoShop.stockCheck(partnerStockMapping, request);
    }

    private PartnerStockMapping createCJPartnerStockMapping(String partnerId) {
        PartnerStockMapping partnerStockMapping = new PartnerStockMapping();
        partnerStockMapping.setPartnerId(partnerId);
        partnerStockMapping.setPartnerNm("CJOShop");
        partnerStockMapping.setPartnerMappingUrl("http://partner.cjmall.com/WemapStockInfo.jsp");

        return partnerStockMapping;
    }

    private OrderRequest createCjoShopOrderRequest() {

        return OrderRequestBuilder.anOrderRequest()
            .withProducts(
                ProductBuilder.aProduct()
                    .withProductNo(1234L)
                    .withPartnerId("cjmall0")
                    .withOption(OptionBuilder.anOption()
                        .values(OptionValueBuilder.anOptionValue()
                            .sellerOptCd("opt1")
                            .optNo(1000)
                        )
                    )
                    .build()
                , ProductBuilder.aProduct()
                    .withProductNo(253125L)
                    .withPartnerId("cjoshopping")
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
                    .withPartnerId("cjmall0")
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
