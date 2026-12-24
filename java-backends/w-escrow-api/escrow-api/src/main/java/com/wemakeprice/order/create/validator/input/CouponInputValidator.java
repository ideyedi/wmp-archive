package com.wemakeprice.order.create.validator.input;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CouponInputValidator {
    public void validate(OrderRequest orderRequest) {
        List<OrderDiscount> orderDiscounts = orderRequest.getOrderDiscount();
        for (OrderDiscount orderDiscount : orderDiscounts) {
            validate(orderDiscount, orderRequest);
        }
    }

    private void validate(OrderDiscount orderDiscount, OrderRequest orderRequest) {
        if (orderDiscount.getOrderDiscountType() != OrderDiscountType.SHIP_COUPON) {
            return;
        }

        if (nonExistBundleByShipPolicyNo(orderDiscount.getShipPolicyNo(), orderRequest)) {
            log.error("shipPolicyNo is invalid ... orderDiscount={}", orderDiscount);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5056);
        }

        if (StringUtils.isBlank(orderDiscount.getShipProdNo())) {
            log.error("shipProdNo is empty ... orderDiscount={}", orderDiscount);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5056);
        }
    }

    public boolean nonExistBundleByShipPolicyNo(String shipPolicyNo, OrderRequest orderRequest) {
        return !orderRequest.getBundleList().stream()
                .anyMatch(b -> b.getShipPolicyNo().equals(shipPolicyNo));
    }
}
