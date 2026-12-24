package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteMartFinder.OrderCompleteMart;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCompleteProdFinder {

    private final OrderCompleteMapper orderCompleteMapper;
    private final OrderCompleteMartFinder orderCompleteMartFinder;
    private final OrderCompleteAdditionalFinder orderCompleteAdditionalFinder;

    /**
     * 주문완료 주문상품정보 조회
     */
    public List<OrderCompleteProd> findOrderCompleteProd(long purchaseNo) {
        List<OrderProd> orderProdList = orderCompleteMapper.selectOrderCompleteProdInfo(purchaseNo);

        if (CollectionUtils.isEmpty(orderProdList)) {
            return Collections.emptyList();
        }

        Set<Long> prodNoSet = orderProdList.stream()
            .map(OrderProd::getProdNo)
            .collect(Collectors.toSet());
        Map<Long, AdditionalOrderCompleteInfo> additionalInfoMap = orderCompleteAdditionalFinder.find(prodNoSet);
        OrderCompleteMart orderCompleteMart = orderCompleteMartFinder.find(purchaseNo);

        return orderProdList.stream()
            .peek(orderProd -> this.setOrderProdBranchIdAndType(orderProd, orderCompleteMart))
            .map(orderProd -> this.makeOrderCompleteProd(orderProd, additionalInfoMap))
            .collect(Collectors.toList());
    }

    private void setOrderProdBranchIdAndType(OrderProd orderProd, OrderCompleteMart orderCompleteMart) {
        if (orderCompleteMart == null) {
            return;
        }

        orderProd.setBranchId(orderCompleteMart.getBranchId());
        orderProd.setBranchType(orderCompleteMart.getBranchType());
    }

    private OrderCompleteProd makeOrderCompleteProd(OrderProd orderProd, Map<Long, AdditionalOrderCompleteInfo> additionalInfoMap) {
        List<OrderOpt> orderOpt = orderCompleteMapper.selectOrderCompleteOrderOpt(orderProd.getOrderNo());
        orderProd.setOrderOpt(orderOpt);

        /**
         * 링크프라이스 옵션가
         * - OrderCompleteMapper.selectOrderCompleteOrderOpt 쿼리에 opt_price 를 조회하면
         * - OrderProd.getOrderPrice 메소드에서 옵션가를 추가하여 다른 제휴 스크립트에도 영향을 끼쳐서 따로 변수를 추가해서 처리함
         */
        long linkPriceOrderPrice = orderOpt.stream()
            .mapToLong(opt -> (orderProd.getProdPrice() + opt.getLinkPriceOptPrice()) * opt.getOptQty())
            .reduce(0L, Long::sum);
        orderProd.setLinkPriceOrderPrice(linkPriceOrderPrice);

        return OrderCompleteProd.builder()
            .orderProd(orderProd)
            .additionalOrderCompleteInfo(additionalInfoMap.get(orderProd.getProdNo()))
            .build();
    }
}
