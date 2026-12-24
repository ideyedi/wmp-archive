package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class OrderStockSellService {

    private final StockMapper stockMapper;

    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void insertStockSell(StockSell stockSell, String date) {

        // Update
        stockMapper.updateStockSell(stockSell.getProdNo(), date, stockSell.getOptNo());
        // Create
        stockMapper.createStockSell(stockSell);
    }
}
