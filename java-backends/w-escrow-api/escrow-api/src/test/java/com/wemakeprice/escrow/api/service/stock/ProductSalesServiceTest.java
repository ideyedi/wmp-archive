package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.mapper.order.MqMapper;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.common.dto.stock.ProdStatusSetDto;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductSalesServiceTest {
    @InjectMocks
    private ProductSalesService productSalesService;

    @Mock
    private ApiRequestService apiRequestService;

    @Mock
    private MqMapper mqMapper;

    @Test
    public void testSend() {
        given(mqMapper.selectStockSellCount(100)).willReturn(1000);

        productSalesService.send(Lists.newArrayList(anStockQuantity(100, 101, 1)));

        ArgumentCaptor<ProdStatusSetDto> argumentCaptor = ArgumentCaptor.forClass(ProdStatusSetDto.class);
        verify(apiRequestService).callProdStock(argumentCaptor.capture());

        ProdStatusSetDto prodStatusSetDto = argumentCaptor.getValue();

        assertThat(prodStatusSetDto.getProdNo()).isEqualTo(100);
        assertThat(prodStatusSetDto.getSalesCount()).isEqualTo(1000);
        assertThat(prodStatusSetDto.getOptSalesSetDtoList().size()).isEqualTo(1);
        assertThat(prodStatusSetDto.getOptSalesSetDtoList().get(0).getOptNo()).isEqualTo(101);
        assertThat(prodStatusSetDto.getOptSalesSetDtoList().get(0).getSalesCount()).isEqualTo(1);
    }

    @Test
    public void testSend_상품전송_예외시_스킵() {
        given(mqMapper.selectStockSellCount(100)).willReturn(1000);

        willThrow(new RuntimeException("e")).given(apiRequestService).callProdStock(any(ProdStatusSetDto.class));

        productSalesService.send(Lists.newArrayList(anStockQuantity(100, 101, 1)));
    }

    @Test
    public void testSend_복수상품() {
        StockSellWithBuyQuantity stock1 = anStockQuantity(100, 101, 1);
        StockSellWithBuyQuantity stock2 = anStockQuantity(100, 102, 3);
        StockSellWithBuyQuantity stock3 = anStockQuantity(101, 110, 2);

        given(mqMapper.selectStockSellCount(100)).willReturn(1000);
        given(mqMapper.selectStockSellCount(101)).willReturn(10);

        productSalesService.send(Lists.newArrayList(stock1, stock2, stock3));

        verify(apiRequestService, times(2)).callProdStock(any());
    }

    @Test
    public void testSend_복수상품_not_active() {
        StockSellWithBuyQuantity stock1 = anStockQuantity(100, 101, 1, false);
        StockSellWithBuyQuantity stock2 = anStockQuantity(100, 102, 3, false);

        productSalesService.send(Lists.newArrayList(stock1, stock2));

        verify(mqMapper, never()).selectStockSellCount(anyLong());
        verify(apiRequestService, never()).callProdStock(any());
    }

    private StockSellWithBuyQuantity anStockQuantity(long productNo, long optionNo, int buyQuantity) {
        return anStockQuantity(productNo, optionNo, buyQuantity, true);
    }

    private StockSellWithBuyQuantity anStockQuantity(long productNo, long optionNo, int buyQuantity, boolean isActive) {
        StockSellWithBuyQuantity stock = new StockSellWithBuyQuantity();
        stock.setStockSell(new StockSell());
        stock.getStockSell().setProdNo(productNo);
        stock.getStockSell().setOptNo(optionNo);
        stock.getStockSell().setUseYn(isActive ? "Y" : "N");
        stock.setBuyQuantity(buyQuantity);
        return stock;
    }
}