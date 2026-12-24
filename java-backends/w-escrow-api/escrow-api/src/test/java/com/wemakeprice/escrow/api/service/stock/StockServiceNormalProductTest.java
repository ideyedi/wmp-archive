package com.wemakeprice.escrow.api.service.stock;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.stock.item.StockItemService;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.order.builder.create.PaymentOrderBuilder;
import org.assertj.core.api.Assertions;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.order.builder.create.BundleBuilder.aBundle;
import static com.wemakeprice.order.builder.create.OrderOptBuilder.anOrderOpt;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class StockServiceNormalProductTest {

    @InjectMocks
    private StockServiceNormalProduct service;

    @Mock
    private StockItemService stockItemService;

    @Mock
    private ProductSalesService productSalesService;

    @Test
    public void testUse() {
        PaymentOrder paymentOrder = PaymentOrderBuilder.aPaymentOrder()
                .withBundles(
                        aBundle().withOrderProd(
                                anOrderProd().withOrderOpt(anOrderOpt().withStockBuyNo(10L), anOrderOpt().withStockBuyNo(20L)).build()
                        )
                )
                .build();

        List<StockSellWithBuyQuantity> stockSells = Lists.newArrayList(new StockSellWithBuyQuantity());
        given(stockItemService.getStockSellWithQuantitiesByStockBuyNos(Sets.newHashSet(10L, 20L))).willReturn(stockSells);

        service.use(paymentOrder);

        verify(stockItemService).completeStockBuy(paymentOrder);
        verify(stockItemService).renewRemainQuantity(stockSells);

        verify(productSalesService).send(stockSells);
    }

    @Test
    public void testUse_renew_throw_exception() {
        PaymentOrder paymentOrder = PaymentOrderBuilder.aPaymentOrder().withBundles(aBundle()
                .withOrderProd(anOrderProd().withOrderOpt(anOrderOpt().withStockBuyNo(10L)).build())
        ).build();

        List<StockSellWithBuyQuantity> stockSells = Lists.newArrayList(new StockSellWithBuyQuantity());
        given(stockItemService.getStockSellWithQuantitiesByStockBuyNos(Sets.newHashSet(10L))).willReturn(stockSells);

        willThrow(new RuntimeException("e")).given(stockItemService).renewRemainQuantity(stockSells);

        service.use(paymentOrder);

        verify(stockItemService).completeStockBuy(paymentOrder);
        verify(stockItemService).renewRemainQuantity(stockSells);
        verify(productSalesService).send(stockSells);
    }

    @Test
    public void testRestore() {
        List<OrderProd> orderProds = Lists.newArrayList(anOrderProd().withOrderOpt(anOrderOpt().withStockBuyNo(10L), anOrderOpt().withStockBuyNo(20L)).build());

        List<StockSellWithBuyQuantity> stockSells = Lists.newArrayList(new StockSellWithBuyQuantity());
        given(stockItemService.getStockSellWithQuantitiesByStockBuyNos(Sets.newHashSet(10L, 20L))).willReturn(stockSells);

        StockCancelRequest stockCancelRequest = new StockCancelRequest();
        stockCancelRequest.setOrderProdList(orderProds);

        service.restore(stockCancelRequest);

        verify(stockItemService).cancelVBank(stockCancelRequest);
        verify(stockItemService).renewRemainQuantity(stockSells);

        verify(productSalesService).send(stockSells);
    }

    @Test
    public void testRestore_empty_order_prods() {
        StockCancelRequest stockCancelRequest = new StockCancelRequest();
        stockCancelRequest.setOrderProdList(Collections.emptyList());

        service.restore(stockCancelRequest);

        verify(stockItemService, never()).cancelVBank(stockCancelRequest);
    }

    @Test
    public void testClaimRestore() {
        long orderOptNo = 1902300L;
        ClaimOrderCancelParam request = new ClaimOrderCancelParam();
        request.setOrderOptNo(orderOptNo);

        StockSell stockSell = new StockSell();
        given(stockItemService.getStockSellByOrderOptNo(orderOptNo)).willReturn(stockSell);

        StockSellWithBuyQuantity stockSellWithBuyQuantity = StockSellWithBuyQuantity.create(stockSell, 10);
        given(stockItemService.getStockSellWithBuyQuantity(stockSell)).willReturn(stockSellWithBuyQuantity);

        service.claimRestore(request);

        ArgumentCaptor<ClaimStockCancelRequest> argumentCaptor = ArgumentCaptor.forClass(ClaimStockCancelRequest.class);
        verify(stockItemService).cancel(argumentCaptor.capture());

        ClaimStockCancelRequest claimStockCancelRequest = argumentCaptor.getValue();
        assertThat(claimStockCancelRequest.getOrderOptNo()).isEqualTo(orderOptNo);

        verify(stockItemService).renewRemainQuantity(Lists.newArrayList(stockSellWithBuyQuantity));
        verify(productSalesService).send(Lists.newArrayList(stockSellWithBuyQuantity));
    }

    @Test
    public void testClaimRestore_empty_stock_sell() {
        long orderOptNo = 1902300L;
        ClaimOrderCancelParam request = new ClaimOrderCancelParam();
        request.setOrderOptNo(orderOptNo);

        given(stockItemService.getStockSellByOrderOptNo(orderOptNo)).willReturn(null);

        Assertions.assertThatThrownBy(() -> service.claimRestore(request))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage("해당 주문은 재고환원이 불가능한 상태 입니다.");
    }

}