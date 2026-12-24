package com.wemakeprice.escrow.api.service.point;

import com.wemakeprice.escrow.api.service.user.UserHelper;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.api.v1.ordersheet.user.OrderSheetPointDisplayDecider;
import com.wemakeprice.order.util.BooleanUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSheetPointDecider {
    private final OrderSheetPointDisplayDecider orderSheetPointDisplayDecider;
    private final PointService pointService;

    /**
     * 주문설정에서 포인트 사용이고 회원이면 포인트 조회 아니면 빈 포인트를 돌려줌
     *
     * @param mid
     * @return
     */
    public UserPoint decideUserPoint(long mid) {
        boolean isDisplayPoint = orderSheetPointDisplayDecider.isDisplayPoint();
        return decideUserPoint(isDisplayPoint, mid);
    }

    public UserPoint decideUserPoint(boolean isDisplayPoint, long mid) {
        if (!isDisplayPoint || UserHelper.isNotMember(mid)) {
            return UserPoint.empty(mid);
        }

        try {
            return pointService.getUserPoint(String.valueOf(mid));
        } catch (Exception e) {
            log.error("[selectUserPoint] point 조회 실패 : m_id => {}", +mid);
            return UserPoint.empty(mid);
        }
    }
    /**
     * 포인트를 사용할 수 있는지 없는지 여부를 결정한다.
     *
     * @param isDisplayPoint
     * @param mid
     * @param canUsePoint
     * @return
     */
    public boolean decideCanUsePoint(boolean isDisplayPoint, long mid, String canUsePoint) {
        if (isDisplayPoint && UserHelper.isMember(mid)) {
            return BooleanUtil.convertFromDBCode(canUsePoint);
        }
        return false;
    }
}
