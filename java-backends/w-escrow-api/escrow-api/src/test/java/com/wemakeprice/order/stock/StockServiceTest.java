package com.wemakeprice.order.stock;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class StockServiceTest {

    @InjectMocks
    private StockService stockService;

    @Mock
    private StockMapper stockMapper;

    @Test
    public void testGetSel() {
        long productNo = 3;
        long optionNo = 30;
        Prod product = aProduct().withProductNo(productNo).build();

        Map<String, Object> param = Maps.newHashMap();
        param.put("prodNo", productNo);
        param.put("optNo", optionNo);
        StockSell expected = new StockSell();
        given(stockMapper.selectStockSell(param)).willReturn(expected);

        assertThat(stockService.getStockSell(product, optionNo)).isEqualTo(expected);
    }
}