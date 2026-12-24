package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderHistoryTestService;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile({"local", "dev", "qa"})
@Api(description = "주문 히스토리 테스트 관련 API")
@RequestMapping("/test")
@RequiredArgsConstructor
@Deprecated
public class OrderHistoryTestController {

    private final OrderHistoryTestService orderHistoryTestService;

    @ApiOperation(value = "[재구매] 결제완료일 3개월 전으로 변경 (테스트용)", response = String.class)
    @GetMapping("/rebuy/updateOrderCompleteDtBefore3Month")
    @Deprecated
    public ResponseObject updateOrderCompleteDtBefore3Month(@RequestParam long purchaseNo) throws Exception {

        return ResourceConverter.toResponseObject(orderHistoryTestService.updateOrderCompleteDt(purchaseNo, 3, false));
    }

    @ApiOperation(value = "[재구매] 결제완료일 3개월+1일 전으로 변경 (테스트용)", response = String.class)
    @GetMapping("/rebuy/updateOrderCompleteDtBefore3MonthMore")
    @Deprecated
    public ResponseObject updateOrderCompleteDtBefore3MonthMore(@RequestParam long purchaseNo) throws Exception {

        return ResourceConverter.toResponseObject(orderHistoryTestService.updateOrderCompleteDt(purchaseNo, 3, true));
    }

    @ApiOperation(value = "[재구매] 결제완료일 변경한거 원복 (테스트용)", response = String.class)
    @GetMapping("/rebuy/updateOrderCompleteDtRestore")
    @Deprecated
    public ResponseObject updateOrderCompleteDtRestore(@RequestParam long purchaseNo) throws Exception {

        return ResourceConverter.toResponseObject(orderHistoryTestService.updateOrderCompleteDtRestore(purchaseNo));
    }
}
