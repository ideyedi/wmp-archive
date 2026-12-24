package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.service.order.EscrowUtils;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.util.CollectionUtils;

import static com.wemakeprice.escrow.common.Constants.Y;

@Service
@RequiredArgsConstructor
public class OrderSheetPointDisplayDecider {

    private final EscrowUtils escrowUtils;

    public boolean isDisplayPoint() {
        List<OrderSetManage> orderSetManageList = escrowUtils.getOrderSetManageList(Collections.singletonList(EscrowUtils.IS_POINT_DISPLAY)); // 포인트 장애 발생시 포인트 화면을 없애준다

        if (CollectionUtils.isEmpty(orderSetManageList)) {
            return false;
        }

        return orderSetManageList.stream()
            .filter(m -> EscrowUtils.IS_POINT_DISPLAY.equals(m.getSetCd()))
            .anyMatch(m -> Y.equalsIgnoreCase(m.getSetVal()));
    }
}