package com.wemakeprice.order.create.validator.product;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.OrderCreateParamSet;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.product.ProductType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductOptionStockValidatorTest {

    @InjectMocks
    private ProductOptionStockValidator productOptionStockValidator;

    @Mock
    private DataProcessService dataProcessService;

    @Mock
    private OrderCreateParamSet orderCreateParamSet;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testMartProduct() {
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withBundles(BundleBuilder.aBundle().withOrderProd(
                        OrderProdBuilder.anOrderProd().withProductNo(1).build()
                ))
                .withProducts(
                        ProductBuilder.aProduct().withProductNo(1L).withProductType(ProductType.MART).withOption(OptionBuilder.anOption().optionUse(false)).build()
                ).build();

        productOptionStockValidator.validateAndInsert(request);
        assertThat(request.getProduct(1L).isMartProduct()).isTrue();
    }

    @Test
    public void testNormalProduct() {
        OrderRequest request = OrderRequestBuilder.anOrderRequest()
                .withBundles(BundleBuilder.aBundle().withOrderProd(
                        OrderProdBuilder.anOrderProd().withProductNo(1).withOrderOpt(OrderOptBuilder.anOrderOpt()).build()
                ))
                .withProducts(
                        ProductBuilder.aProduct().withProductNo(1L).withProductType(ProductType.NEW).withOption(OptionBuilder.anOption().optionUse(false)).build()
                ).build();

        StockBuy sb = new StockBuy();
        sb.setStockBuyNo(1);
        given(dataProcessService.stockCheck(anyLong(), anyLong())).willReturn(StockSell.create(1, 1, 100, 100, null));
        given(dataProcessService.selectStockBuySumCount(anyLong())).willReturn(0);
        given(orderCreateParamSet.createStockBuy(anyLong(), anyInt(), anyString(), anyString(), anyString(), anyString())).willReturn(sb);

        productOptionStockValidator.validateAndInsert(request);
        assertThat(request.getProduct(1L).isMartProduct()).isFalse();
        verify(dataProcessService).createStockBuy(sb);
    }
}
