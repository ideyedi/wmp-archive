package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderStockService;
import com.wemakeprice.escrow.common.dto.stock.StockSellData;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stock")
@RequiredArgsConstructor
public class OrderStockController {

    private final OrderStockService orderStockService;

    /**
     * 재고 입력(by Admin)
     * 상품Admin 화면에서 재고 및 옵션상태가 변경되면 관련 정보를 보내준다.
     */
    @PostMapping("/insertStock")
    @ApiOperation(value = "재고 입력(X)", response = String.class, hidden = true)
    public void insertStock(@RequestBody StockSellData stockSellDataList) {
        orderStockService.insertStock(stockSellDataList);
    }
}
