package com.wemakeprice.escrow.api.service.stock;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.stock.item.StockItemService;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StockServiceNormalProduct implements StockService {
    private StockItemService stockItemService;

    private ProductSalesService productSalesService;

    @Override
    public boolean restore(StockCancelRequest stockCancelRequest) {
        if (EscrowStringUtils.isEmpty(stockCancelRequest.getOrderProdList())) {
            return false;
        }

        /** 3. stock_buy update */
        stockItemService.cancelVBank(stockCancelRequest);

        List<StockSellWithBuyQuantity> stockSellWithBuyQuantities = getStockSellWithBuyQuantities(stockCancelRequest);
        updateStockStatus(stockSellWithBuyQuantities);
        return true;
    }


    @Override
    public boolean use(PaymentOrder paymentOrder) {
        /** 1. stock_buy 상태 변경 */
        stockItemService.completeStockBuy(paymentOrder);

        List<StockSellWithBuyQuantity> stockSellWithBuyQuantities = getStockSellWithBuyQuantities(paymentOrder);
        updateStockStatus(stockSellWithBuyQuantities);

        return true;
    }

    private void updateStockStatus(List<StockSellWithBuyQuantity> stockSellWithBuyQuantities) {
        // 판매 현황 갱신
        try {
            /** 2. stock_sell 재고수량(remain_qty) 변경 */
            stockItemService.renewRemainQuantity(stockSellWithBuyQuantities);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        productSalesService.send(stockSellWithBuyQuantities);
    }

    @Override
    public boolean claimRestore(ClaimOrderCancelParam claimOrderCancelParam) {
        StockSell stockSell = stockItemService.getStockSellByOrderOptNo(claimOrderCancelParam.getOrderOptNo());
        if(stockSell == null) {
            throw new InvalidRequestParameterException(EscrowApiResult.CLAIM_ORDER_CANCEL_8002, "해당 주문은 재고환원이 불가능한 상태 입니다.");
        }
        stockItemService.cancel(ClaimStockCancelRequest.create(claimOrderCancelParam, stockSell));

        StockSellWithBuyQuantity stockSellWithBuyQuantity = stockItemService.getStockSellWithBuyQuantity(stockSell);
        updateStockStatus(Lists.newArrayList(stockSellWithBuyQuantity));

        return true;
    }

    private Set<Long> extractStockBuyNos(PaymentOrder paymentOrder) {
        return paymentOrder.getBundleList().stream()
                .flatMap(b -> b.getOrderProdList().stream())
                .flatMap(p -> p.getOrderOpt().stream())
                .map(OrderOpt::getStockBuyNo)
                .collect(Collectors.toSet());
    }

    private Set<Long> extractStockBuyNos(List<OrderProd> orderProds) {
        return orderProds.stream()
                .flatMap(p -> p.getOrderOpt().stream())
                .map(OrderOpt::getStockBuyNo)
                .collect(Collectors.toSet());
    }

    private List<StockSellWithBuyQuantity> getStockSellWithBuyQuantities(PaymentOrder paymentOrder) {
        return stockItemService.getStockSellWithQuantitiesByStockBuyNos(extractStockBuyNos(paymentOrder));
    }

    private List<StockSellWithBuyQuantity> getStockSellWithBuyQuantities(StockCancelRequest stockCancelRequest) {
        return stockItemService.getStockSellWithQuantitiesByStockBuyNos(extractStockBuyNos(stockCancelRequest.getOrderProdList()));
    }
}
