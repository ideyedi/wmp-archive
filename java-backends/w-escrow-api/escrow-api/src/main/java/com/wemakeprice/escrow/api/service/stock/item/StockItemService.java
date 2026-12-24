package com.wemakeprice.escrow.api.service.stock.item;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.wemakeprice.escrow.api.mapper.order.StockItemMapper;
import com.wemakeprice.escrow.api.mapper.order.StockMapper;
import com.wemakeprice.escrow.api.service.stock.ClaimStockCancelRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.marker.Markers;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Marker;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@AllArgsConstructor
public class StockItemService {
    private static final Marker STOCK_MARKER = Markers.append("logKey", "STOCK");
    private StockItemMapper stockItemMapper;

    private StockMapper stockMapper;

    private CompleteStockRequest create(PaymentOrder paymentOrder) {
        Set<Long> stockBuyNos = extractStockBuyNos(paymentOrder);

        return CompleteStockRequest.create(stockBuyNos);
    }

    public void completeStockBuy(PaymentOrder paymentOrder) {
        CompleteStockRequest completeStockRequest = create(paymentOrder);

        stockItemMapper.completeStock(completeStockRequest);
    }

    public List<StockSellWithBuyQuantity> getStockSellWithQuantitiesByStockBuyNos(Set<Long> stockBuyNos) {
        List<StockSell> stockSells = stockItemMapper.selectStockSellsByStockBuyNos(stockBuyNos);
        if (CollectionUtils.isEmpty(stockSells)) {
            return Collections.emptyList();
        }
        Map<Long, Integer> stockSellBuyQuantities = toMap(stockItemMapper.selectBuyQuantities(stockSells));
        return stockSells.stream().map(s -> StockSellWithBuyQuantity.create(s, stockSellBuyQuantities.get(s.getStockSellNo())))
                .collect(Collectors.toList());
    }

    private Map<Long, Integer> toMap(List<StockSellNoAndQuantity> selectBuyQuantities) {
        return selectBuyQuantities.stream().collect(Collectors.toMap(StockSellNoAndQuantity::getStockSellNo, StockSellNoAndQuantity::getBuyQuantity));
    }

    public void renewRemainQuantity(List<StockSellWithBuyQuantity> stockSells) {
        stockItemMapper.changeRemainQuantities(stockSells);
    }

    private Set<Long> extractStockBuyNos(PaymentOrder paymentOrder) {
        return paymentOrder.getBundleList().stream()
                .flatMap(b -> b.getOrderProdList().stream())
                .flatMap(p -> p.getOrderOpt().stream())
                .map(OrderOpt::getStockBuyNo)
                .collect(Collectors.toSet());
    }

    public void cancelVBank(StockCancelRequest stockCancelRequest) {
        stockItemMapper.updateStockBuyVBankCancel(stockCancelRequest.getBuyStatus(), stockCancelRequest.getPurchaseNo(), stockCancelRequest.getChgDt());
    }

    public void cancel(ClaimStockCancelRequest request) {
        // 1. claimBundleNo로 기록된 이력 조회 있다면 skip
        StockBuy stockBuy = stockItemMapper.selectStockBuyByClaimStockBuyRequest(request.createClaimStockBuyRequest());
        if (stockBuy != null) {
            log.info(STOCK_MARKER, "[클레임주문취소] 재고 환원 처리 안함(이미 처리) - orderOptNo: {}, claimBundleNo: {}", request.getOrderOptNo(), request.getClaimBundleNo());
            return;
        }

        //주문취소재고 저장
        stockMapper.createStockBuy(request.createStockBuy());
    }

    public StockSell getStockSellByOrderOptNo(long orderOptNo) {
        return stockItemMapper.selectStockSellByOrderOptNo(orderOptNo);
    }

    public StockSellWithBuyQuantity getStockSellWithBuyQuantity(StockSell stockSell) {
        List<StockSellNoAndQuantity> stockSellNoAndQuantities = stockItemMapper.selectBuyQuantities(Lists.newArrayList(stockSell));
        if (CollectionUtils.isEmpty(stockSellNoAndQuantities)) {
            return StockSellWithBuyQuantity.create(stockSell, 0);
        }
        return StockSellWithBuyQuantity.create(stockSell, stockSellNoAndQuantities.get(0).getBuyQuantity());
    }

    public void refreshStockQuantities(long stockBuyNo) {
        List<StockSellWithBuyQuantity> stockSellWithBuyQuantities = getStockSellWithQuantitiesByStockBuyNos(Sets.newHashSet(stockBuyNo));
        renewRemainQuantity(stockSellWithBuyQuantities);
    }
}
