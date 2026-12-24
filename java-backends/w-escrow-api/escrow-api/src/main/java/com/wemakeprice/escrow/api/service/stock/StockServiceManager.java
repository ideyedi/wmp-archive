package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.mapper.order.OrderProdSlaveMapper;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;

@Slf4j
@Service
@AllArgsConstructor
public class StockServiceManager {
    private OrderProdSlaveMapper orderProdSlaveMapper;
    private StockServiceNormalProduct stockServiceNormalProduct;
    private StockServiceMartProduct stockServiceMartProduct;

    /**
     * 재고 RemainQty 변경 및 상품 판매수량 Api 호출
     * - 무통장 입금취소시 사용
     */
    public boolean restore(StockCancelRequest stockCancelRequest) {
        try {
            // 상품정보 조회
            stockCancelRequest.setOrderProdList(orderProdSlaveMapper.selectOrderProdByPurchaseNo(stockCancelRequest.getPurchaseNo()));
            Set<String> productTypes = stockCancelRequest.getOrderProdList().stream().map(OrderProd::getProdType).collect(Collectors.toSet());
            return findService(productTypes).restore(stockCancelRequest);
        } catch (Exception e) {
            log.error("재고 RemainQty 변경 및 상품 판매수량 Api 호출 중 실패 - purchaseNo={}", stockCancelRequest.getPurchaseNo(), e);
            return false;
        }
    }

    public boolean use(PaymentOrder paymentOrder) {
        Set<String> productTypes = paymentOrder.getBundleList().stream()
                .flatMap(bundle -> bundle.getOrderProdList().stream())
                .map(OrderProd::getProdType)
                .collect(Collectors.toSet());
        return findService(productTypes).use(paymentOrder);
    }

    public boolean claimRestore(ClaimOrderCancelParam claimOrderCancelParam) {
        try {
            return findService(Collections.singleton(claimOrderCancelParam.getProdType())).claimRestore(claimOrderCancelParam);
        } catch (Exception e) {
            log.error("Claim 재고 RemainQty 변경 및 상품 판매수량 Api 호출 중 실패 - purchaseNo={}", claimOrderCancelParam.getPurchaseNo(), e);
            return false;
        }
    }

    private StockService findService(Set<String> productTypes) {
        if (productTypes.contains(ORDER_PROD_PROD_TYPE_M)) {
            return stockServiceMartProduct;
        }
        return stockServiceNormalProduct;
    }
}
