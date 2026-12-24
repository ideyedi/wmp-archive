package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCompleteAdditionalFinder {

    private final PrdService prdService;

    public Map<Long, AdditionalOrderCompleteInfo> find(Set<Long> prodNoSet) {
        try {
            return prdService.findAdditionalOrderCompleteInfoByProdNos(prodNoSet);
        } catch (Exception e) {
            log.warn("주문완료조회시 상품 카테고리 조회에 실패했습니다. ProdNo : {}", prodNoSet, e);
            return Collections.emptyMap();
        }
    }
}
