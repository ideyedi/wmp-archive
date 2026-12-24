package com.wemakeprice.order.stock;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@AllArgsConstructor
public class StockService {

    private StockMapper stockMapper;

    public StockSell getStockSell(Prod product, long optionNo) {
        Map<String, Object> stockSellParams = Maps.newHashMap();
        stockSellParams.put("prodNo", product.getProdNo());
        stockSellParams.put("optNo", optionNo);

        return stockMapper.selectStockSell(stockSellParams);
    }
}
