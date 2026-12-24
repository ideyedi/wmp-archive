package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.mapper.order.MqMapper;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.common.dto.stock.ProdOptSalesSetDto;
import com.wemakeprice.escrow.common.dto.stock.ProdStatusSetDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.ONE;
import static com.wemakeprice.escrow.common.Constants.ZERO;
import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

@Slf4j
@Component
@AllArgsConstructor
public class ProductSalesService {

    private ApiRequestService apiRequestService;

    private MqMapper mqMapper;

    public void send(List<StockSellWithBuyQuantity> stockSells) {
        Map<Long, List<StockSellWithBuyQuantity>> productStockQuantityMap = stockSells.stream().collect(Collectors.groupingBy(StockSellWithBuyQuantity::getProductNo));

        for (Map.Entry<Long, List<StockSellWithBuyQuantity>> entry : productStockQuantityMap.entrySet()) {
            send(entry.getKey(), toProdOptSaleSet(entry.getValue()));
        }
    }

    private void send(Long productNo, List<ProdOptSalesSetDto> salesSetDtos) {
        if (CollectionUtils.isEmpty(salesSetDtos)) {
            // 현재 재고 변경분이 없다면 skip
            return;
        }
        /** 3. 상품 구매수량 API 호출 */
        //상품별 전체판매갯수
        int allProdCount = mqMapper.selectStockSellCount(productNo);
        log.info(ORDER_CREATE_STEP, "상품 구매수량 API 호출 - prodNo:{}, allProdCount:{}", productNo, allProdCount);

        try { // 주문 수량 전달 - 상품 api (다만 오류가 나거나 호출이 안되도 그냥 패스한다.)
            ProdStatusSetDto prodStatusSetDto = ProdStatusSetDto.create(productNo, allProdCount < ONE ? ZERO : allProdCount, salesSetDtos);
            apiRequestService.callProdStock(prodStatusSetDto);
        } catch (Exception e) {
            log.info(ORDER_CREATE_STEP, "callProdStock fail", e);
        }
    }

    private List<ProdOptSalesSetDto> toProdOptSaleSet(List<StockSellWithBuyQuantity> stockSellWithBuyQuantities) {
        return stockSellWithBuyQuantities.stream()
                .filter(StockSellWithBuyQuantity::isActive)
                .map(s -> ProdOptSalesSetDto.create(s.getOptionNo(), s.getBuyQuantity()))
                .collect(Collectors.toList());
    }
}
