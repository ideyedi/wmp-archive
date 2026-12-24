package com.wemakeprice.escrow.api.controller.v1;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountApplier;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.AutoDiscountRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.AutoDiscountResponse;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/order/discount")
@RequiredArgsConstructor
public class OrderDiscountController {

    private final AutoDiscountApplier autoDiscountApplier;

    @ApiOperation(value = "주문서 자동 할인적용")
    @PostMapping(value = "/{cartPathNo}/auto-apply")
    public AutoDiscountResponse autoApply(
            @PathVariable long cartPathNo, @RequestBody AutoDiscountRequest autoDiscountRequest) throws Exception {

        OrderCouponParam orderCouponParam = OrderCouponParam.create(autoDiscountRequest.getMid(), cartPathNo, autoDiscountRequest.getAffiliateChannelCd(), autoDiscountRequest.getUserAgentType());
        return autoDiscountApplier.createAutoDiscountResponse(orderCouponParam);
    }

}