package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSheetRecentlyMemberMethodFinder {
    private final OrderSelectSlaveMapper orderSelectSlaveMapper;

    /**
     * 최근 결제 수단 조회
     *
     * @param mid
     * @return
     */
    public RecentlyMemberMethod findRecentlyMemberMethod(long mid) {
        try {
            return orderSelectSlaveMapper.selectSlaveRecentlyMemberMethod(mid);
        } catch (Exception e) {
            log.error("최근결제수단 정보 조회 실패, mid : {}", mid, e);
            return null;
        }
    }
}