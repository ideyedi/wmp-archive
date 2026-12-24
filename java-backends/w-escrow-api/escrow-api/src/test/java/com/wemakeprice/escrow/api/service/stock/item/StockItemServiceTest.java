package com.wemakeprice.escrow.api.service.stock.item;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.api.mapper.order.StockItemMapper;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.api.service.stock.ClaimStockCancelRequest;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.order.builder.create.PaymentOrderBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.wemakeprice.order.builder.create.BundleBuilder.aBundle;
import static com.wemakeprice.order.builder.create.OrderOptBuilder.anOrderOpt;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class StockItemServiceTest {
    @InjectMocks
    private StockItemService stockItemService;

    @Mock
    private StockItemMapper stockItemMapper;

    @Mock
    private StockMapper stockMapper;

    @Test
    public void testCompleteStock() {
        PaymentOrder paymentOrder = PaymentOrderBuilder.aPaymentOrder()
                .withBundles(
                        aBundle().withOrderProd(
                                anOrderProd().withOrderOpt(anOrderOpt().withStockBuyNo(1L), anOrderOpt().withStockBuyNo(2L)).build()
                        ),
                        aBundle().withOrderProd(
                                anOrderProd().withOrderOpt(anOrderOpt().withStockBuyNo(11L)).build()
                        )
                )
                .build();
        stockItemService.completeStockBuy(paymentOrder);

        ArgumentCaptor<CompleteStockRequest> argumentCaptor = ArgumentCaptor.forClass(CompleteStockRequest.class);
        verify(stockItemMapper).completeStock(argumentCaptor.capture());

        assertThat(argumentCaptor.getValue().getStockBuyNos()).contains(1L, 2L, 11L);
    }

    @Test
    public void testSelectStockSells() {
        Set<Long> stockBuyNos = Sets.newHashSet(10L, 20L, 110L);

        StockSell stockSell1 = new StockSell();
        stockSell1.setStockSellNo(1);
        StockSell stockSell2 = new StockSell();
        stockSell2.setStockSellNo(2);
        List<StockSell> stockSells = Lists.newArrayList(stockSell1, stockSell2);

        given(stockItemMapper.selectStockSellsByStockBuyNos(eq(stockBuyNos))).willReturn(stockSells);
        given(stockItemMapper.selectBuyQuantities(stockSells)).willReturn(Lists.newArrayList(StockSellNoAndQuantity.create(1, 10)));

        List<StockSellWithBuyQuantity> result = stockItemService.getStockSellWithQuantitiesByStockBuyNos(stockBuyNos);

        assertThat(result.get(0).getStockSell()).isEqualTo(stockSell1);
        assertThat(result.get(0).getBuyQuantity()).isEqualTo(10);
        assertThat(result.get(1).getStockSell()).isEqualTo(stockSell2);
        assertThat(result.get(1).getBuyQuantity()).isZero();
    }

    @Test
    public void testSelectStockSells_empty_stock_sell() {
        Set<Long> stockBuyNos = Sets.newHashSet(10L, 20L, 110L);

        given(stockItemMapper.selectStockSellsByStockBuyNos(eq(stockBuyNos))).willReturn(null);

        List<StockSellWithBuyQuantity> result = stockItemService.getStockSellWithQuantitiesByStockBuyNos(stockBuyNos);

        assertThat(result).isEmpty();
        verify(stockItemMapper, never()).selectBuyQuantities(anyList());
    }

    @Test
    public void testRefreshRemainQuantities() {
        List<StockSellWithBuyQuantity> request = Lists.newArrayList(new StockSellWithBuyQuantity());

        stockItemService.renewRemainQuantity(request);

        verify(stockItemMapper).changeRemainQuantities(request);
    }

    @Test
    public void testCancelVBank() {
        StockCancelRequest request = new StockCancelRequest();
        request.setBuyStatus("b");
        request.setPurchaseNo(1L);
        request.setChgDt("chgDt");

        stockItemService.cancelVBank(request);

        verify(stockItemMapper).updateStockBuyVBankCancel(request.getBuyStatus(), request.getPurchaseNo(), request.getChgDt());
    }

    @Test
    public void testCancel() {
        ClaimStockCancelRequest request = mock(ClaimStockCancelRequest.class);
        ClaimStockBuyRequest stockBuyRequest = new ClaimStockBuyRequest(1L, 1L);
        given(request.createClaimStockBuyRequest()).willReturn(stockBuyRequest);
        StockBuy stockBuy = new StockBuy();
        given(request.createStockBuy()).willReturn(stockBuy);
        given(stockItemMapper.selectStockBuyByClaimStockBuyRequest(stockBuyRequest)).willReturn(null);

        stockItemService.cancel(request);

        verify(stockMapper).createStockBuy(any(StockBuy.class));
    }

    @Test
    public void testCancel_already_insert() {
        ClaimStockCancelRequest request = mock(ClaimStockCancelRequest.class);
        ClaimStockBuyRequest stockBuyRequest = new ClaimStockBuyRequest(1L, 1L);
        given(request.createClaimStockBuyRequest()).willReturn(stockBuyRequest);
        given(stockItemMapper.selectStockBuyByClaimStockBuyRequest(stockBuyRequest)).willReturn(new StockBuy());

        stockItemService.cancel(request);

        verify(stockMapper, never()).createStockBuy(any());
    }

    @Test
    public void testGetStockSellByOrderOptNo() {
        long orderOptNo = 100L;

        StockSell stockSell = new StockSell();
        given(stockItemMapper.selectStockSellByOrderOptNo(orderOptNo)).willReturn(stockSell);

        assertThat(stockItemService.getStockSellByOrderOptNo(orderOptNo)).isEqualTo(stockSell);
    }

    @Test
    public void testGetStockSellWithQuantity() {
        StockSell stockSell = new StockSell();

        List<StockSellNoAndQuantity> quantities = Lists.newArrayList(StockSellNoAndQuantity.create(100L, 10));
        given(stockItemMapper.selectBuyQuantities(Lists.newArrayList(stockSell))).willReturn(quantities);

        StockSellWithBuyQuantity result = stockItemService.getStockSellWithBuyQuantity(stockSell);
        assertThat(result.getStockSell()).isEqualTo(stockSell);
        assertThat(result.getBuyQuantity()).isEqualTo(10);
    }

    @Test
    public void testGetStockSellByOrderOptNo_empty_quantities() {
        StockSell stockSell = new StockSell();

        given(stockItemMapper.selectBuyQuantities(Lists.newArrayList(stockSell))).willReturn(Collections.emptyList());

        StockSellWithBuyQuantity result = stockItemService.getStockSellWithBuyQuantity(stockSell);
        assertThat(result.getStockSell()).isEqualTo(stockSell);
        assertThat(result.getBuyQuantity()).isEqualTo(0);
    }
}