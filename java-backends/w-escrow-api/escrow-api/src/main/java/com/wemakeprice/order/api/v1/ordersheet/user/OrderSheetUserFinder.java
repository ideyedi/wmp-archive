package com.wemakeprice.order.api.v1.ordersheet.user;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.service.order.OrderMemberExtService;
import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.ship.ShipDoorAccess;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ShipDoorAccessDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderSheetUserFinder {
    private final UserInfoService userInfoService;
    private final OrderSheetMemberCashReceiptFinder orderSheetMemberCashReceiptFinder;
    private final OrderSheetRecentlyMemberMethodFinder orderSheetRecentlyMemberMethodFinder;
    private final OrderSheetPointDecider orderSheetPointDecider;

    private final OrderMemberExtService orderMemberExtService;
    private final OrderSheetUserCartValidator orderSheetUserCartValidator;

    private final OrderSheetUserResponseConverter converter;

    /**
     * 출입방법수단
     */
    private final List<ShipDoorAccessDto> shippingDoorAccessList = ImmutableList.<ShipDoorAccessDto>builder()
            .add(createShipDoorAccessDto(ShipDoorAccess.PW))
            .add(createShipDoorAccessDto(ShipDoorAccess.SO))
            .add(createShipDoorAccessDto(ShipDoorAccess.FREE))
            .build();

    public OrderSheetUserResponse find(OrderSheetUserRequest request) throws Exception {

        long mid = request.getMid();
        long cartNo = request.getCartNo();
        String sessionId = request.getSessionId();

        User user = userInfoService.userInfo(mid);
        orderSheetUserCartValidator.validate(
                sessionId,
                cartNo,
                user
        );

        UserPoint userPoint = orderSheetPointDecider.decideUserPoint(mid);
        MemberCashReceipt memberCashReceipt = orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid);
        RecentlyMemberMethod recentlyMemberMethod = orderSheetRecentlyMemberMethodFinder.findRecentlyMemberMethod(mid);
        OrderMemberExtInfo orderMemberExtInfo = orderMemberExtService.getOrderMemberExtInfo(mid);

        OrderSheetUserResponse response = converter.convert(user, memberCashReceipt, userPoint, recentlyMemberMethod, orderMemberExtInfo);
        response.setShippingDoorAccessList(shippingDoorAccessList);
        return response;
    }

    private ShipDoorAccessDto createShipDoorAccessDto(ShipDoorAccess shipDoorAccess){
        return ShipDoorAccessDto.of(
                shipDoorAccess.getCode(),
                shipDoorAccess.getDisplayText(),
                shipDoorAccess.isEnterExtra(),
                shipDoorAccess.isNeedExtra(),
                shipDoorAccess.getDisplayOrder());
    }
}