package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.escrow.common.Constants.ONE;
import static java.util.stream.Collectors.toList;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderFailMapper;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.dto.stock.StockSellData;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * Created by escrow on 2017. 6. 15..
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderStockService {

    private final OrderFailMapper orderFailMapper;
    private final OrderStockSellService orderStockSellService;
    private final DataProcessService dataProcessService;

    public void insertStock(StockSellData stockSellData) {
        log.info("insert stock ... request=[{}]", stockSellData);
        if (stockSellData.getProdNo() <= 0) {
            throw InvalidRequestParameterException.create(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        String date = DateTimeUtils.getToday();
        List<StockSell> stockSellList = stockSellData.getOptionList().stream()
            .filter(o -> o.getOptNo() > 0)
            .map(o -> StockSell.create(stockSellData.getProdNo(), o.getOptNo(), o.getRemainQty(), o.getRemainQty(), date))
            .collect(toList());

        if (CollectionUtils.isEmpty(stockSellList)) {
            throw InvalidRequestParameterException.create(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        // StockSell들을 각각 별도 트랜잭션으로 처리 (OC-848)
        for (StockSell stockSell : stockSellList) {
            orderStockSellService.insertStockSell(stockSell, date);
        }
    }

    /**
     * 재고 상태를 변경하는 기능을 담당합니다
     * 1. 주문생성 도중 Validation에서 오류 발생시 가차감 재고가 Insert되어 있으면 상태를 변경합니다. S0 -> S9
     */
    public void updateStockBuyStatus(List<Bundle> bundleList, String stockStatus) {
        for (Bundle bundleEach : bundleList) {
            for (OrderProd prodEach : bundleEach.getOrderProdList()) {
                for (OrderOpt optEach : prodEach.getOrderOpt()) {
                    if (optEach.getStockBuyNo() > 0) {
                        Map<String, Object> stockBuyUpdateParams = Maps.newHashMap();
                        stockBuyUpdateParams.put("buyStatus", stockStatus);
                        stockBuyUpdateParams.put("stockBuyNo", optEach.getStockBuyNo());
                        stockBuyUpdateParams.put("chgDt", DateTimeUtils.getToday());

                        orderFailMapper.updateStockBuyStatus(stockBuyUpdateParams);
                    }
                }
            }
        }
    }

    /**
     * 재고상태를 확정처리합니다(S0 -> S9)
     */
    public void completeStockFail(PaymentOrder paymentOrder, PurchaseProdType purchaseProdType) {

        if (purchaseProdType.isContainMartProd()) {
            return;
        }

        List<Bundle> bundleList = paymentOrder.getBundleList();
        if (purchaseProdType.isContainLocalProd()) {
            /* 지역상품 주문인경우 중복 옵션은 제거후 처리함 */
            List<OrderOpt> orderOptList = exceptDuplicateList(bundleList);
            this.completeStockResult(orderOptList, false);

        } else {
            for (Bundle bundle : bundleList) {
                List<OrderProd> orderProdList = bundle.getOrderProdList();
                orderProdList.forEach(orderProd -> this.completeStockResult(orderProd.getOrderOpt(), false));
            }
        }
    }

    /**
     * 리스트에 중복된 키 제외하여 전달
     */
    public List<OrderOpt> exceptDuplicateList(List<Bundle> bundleList) {

        return bundleList.stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .flatMap(orderProd -> orderProd.getOrderOpt().stream())
            .filter(distinctByKey(OrderOpt::getStockBuyNo))
            .collect(toList());
    }

    /**
     * 중복Key 체크
     */
    private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    private void completeStockResult(List<OrderOpt> orderOptList, boolean result) {
        for (OrderOpt orderOpt : orderOptList) {
            dataProcessService.updateStockBuy(orderOpt.getStockBuy().getStockBuyNo(), orderOpt.getStockBuy().getStockSellNo(), result);
        }
    }

    /**
     * 재고 관리
     * 재고체크 및 최초 입력은 Validation에서 처리 한다 stockCheck 메소드에서 체크함. (2017.12.30)
     */
    public void stockManager(OrderOpt orderOpt) {
        StockSell stockSell = orderOpt.getStockSell();

        if (EscrowStringUtils.isEmpty(stockSell) || stockSell.getSellQty() < ONE) {
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE);
        }

        if (stockSell.getSellQty() < orderOpt.getOptQty()) {
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_REMAIN_AMOUNT);
        }

        /**현재구매하는 상품수량은 Validation에서 Insert 하며 DB에서만 조회하면 현재 구매수량도 포함됨.**/
        orderOpt.setSumBuyQty(dataProcessService.selectStockBuySumCount(stockSell.getStockSellNo()));
        if (orderOpt.getSumBuyQty() > stockSell.getSellQty()) {
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_REMAIN_AMOUNT);
        }
    }
}
