package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.mapper.order.OrderHistoryTestMapper;
import com.wemakeprice.escrow.api.service.order.OrderHistoryTestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@Deprecated
@RequiredArgsConstructor
public class OrderHistoryTestServiceImpl implements OrderHistoryTestService {

    private final OrderHistoryTestMapper orderHistoryTestMapper;

    /**
     * 재구매 결제완료일 변경 (테스트용)
     *
     * @param purchaseNo
     * @param month      : 뺄 개월수
     * @param isMoreDay  : 1일 더 빼야하는지 여부
     * @return
     */
    @Override
    public Map<String, Object> updateOrderCompleteDt(long purchaseNo, int month, boolean isMoreDay) {
        Map<String, Object> resultMap = new HashMap<>();

        Map<String, Object> parameterMap = new HashMap<>();
        parameterMap.put("purchaseNo", purchaseNo);
        parameterMap.put("month", month);
        parameterMap.put("isMoreDay", isMoreDay);

        boolean isSuccess = orderHistoryTestMapper.updateOrderCompleteDt(parameterMap) > 0 ? true : false;
        if (isSuccess) {
            log.info("요청 데이터 - [ purchaseNo:{}, month:{} ]", purchaseNo, month);
            resultMap.put("result", "SUCCESS");
        } else {
            resultMap.put("result", "FAIL");
        }

        return resultMap;
    }

    /**
     * 재구매 결제완료일 원복 (테스트용)
     *
     * @param purchaseNo
     * @return
     */
    @Override
    public Map<String, Object> updateOrderCompleteDtRestore(long purchaseNo) {
        Map<String, Object> resultMap = new HashMap<>();

        boolean isSuccess = orderHistoryTestMapper.updateOrderCompleteDtRestore(purchaseNo) > 0 ? true : false;
        if (isSuccess) {
            log.info("원복 데이터 - { purchaseNo:" + purchaseNo + " }");
            resultMap.put("result", "SUCCESS");
        } else {
            resultMap.put("result", "FAIL");
        }

        return resultMap;
    }
}
