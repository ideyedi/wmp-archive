package com.wemakeprice.order.api.v1.ordersheet.point;

import com.wemakeprice.escrow.api.service.point.OrderSheetPointDecider;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/ordersheet")
public class PointController {

    private final OrderSheetPointDecider orderSheetPointDecider;

    @PostMapping(value = "/point")
    public UserPoint point(@RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid) throws Exception {
        return orderSheetPointDecider.decideUserPoint(mid);
    }
}
