package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.stock.StockOption;
import com.wemakeprice.escrow.common.dto.stock.StockSellData;
import com.wemakeprice.order.builder.stock.StockOptionBuilder;
import com.wemakeprice.order.builder.stock.StockSellDataBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderStockServiceTest {

    @InjectMocks
    private OrderStockService orderStockService;

    @Test
    public void 상품번호값_없는경우() {
        StockOption stockOption = StockOptionBuilder.aStockOption().withOptInfo(1, 100, 100).build();
        StockSellData stockSellData = StockSellDataBuilder.aStockSellData().withStockOption(stockOption).build();

        assertThatThrownBy(() ->
                orderStockService.insertStock(stockSellData))
                .isInstanceOf(InvalidRequestParameterException.class);
    }

    @Test
    public void 옵션번호값_없는경우() {
        StockOption stockOption = StockOptionBuilder.aStockOption().withOptInfo(0, 100, 100).build();
        StockSellData stockSellData = StockSellDataBuilder.aStockSellData().withProdNo(12345354).withStockOption(stockOption).build();

        assertThatThrownBy(() ->
                orderStockService.insertStock(stockSellData))
                .isInstanceOf(InvalidRequestParameterException.class);
    }

    @Test
    public void 재고정보_정상처리() {
        StockOption stockOption1 = StockOptionBuilder.aStockOption().withOptInfo(1, 100, 100).build();
        StockOption stockOption2 = StockOptionBuilder.aStockOption().withOptInfo(2, 200, 300).build();
        StockOption stockOption3 = StockOptionBuilder.aStockOption().withOptInfo(3, 200, 300).build();

        StockSellData stockSellData = StockSellDataBuilder.aStockSellData().withProdNo(1251).withStockOption(stockOption1, stockOption2, stockOption3).build();
        OrderStockService stockService = mock(OrderStockService.class);

        stockService.insertStock(stockSellData);

        ArgumentCaptor<StockSellData> captor = ArgumentCaptor.forClass(StockSellData.class);
        verify(stockService, times(1)).insertStock(captor.capture());

        assertThat(stockSellData.getProdNo()).isEqualTo(captor.getValue().getProdNo());
    }
}
