package com.wemakeprice.escrow.api.controller;

import static com.wemakeprice.order.LogMarker.V_BANK;

import com.wemakeprice.escrow.api.service.order.EscrowUtils;
import com.wemakeprice.escrow.api.service.order.OrderVBankService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.ApprovalCompletionData;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "가상계좌")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/order")
@RestController
public class OrderVirtualBankController {

    private final OrderVBankService orderVBankService;
    private final EscrowUtils escrowUtils;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    /**
     * Payment서버에서 호출되는 입금완료 처리
     */
    @ApiOperation(value = "Payment(pg) 입금확인", hidden = true)
    @PostMapping("/completionBankPg")
    public ResponseObject<ApprovalCompletionData> completionBankPg(@RequestBody ApprovalCompletionData approvalCompletionData, HttpServletRequest request) {
        log.info(V_BANK, "addr[{}] host[{}] port[{}]", request.getRemoteAddr(), request.getRemoteHost(), request.getRemotePort());

        if (Constants.PROFILES_PROD.equals(activeProfile)) {

            boolean isAllow = escrowUtils.isAccessAllow("payment", request.getRemoteAddr());
            // Payment 서버에서만 호출되도록 서비스 제한
            if (!isAllow) {
                log.info(V_BANK, "is not Allow ip: {}", request.getRemoteAddr());
            }
        }
        return ResourceConverter.toResponseObject(orderVBankService.completeVBank(approvalCompletionData));
    }

    /**
     * Escrow-Batch에서 처리되는 입금확인 상태변경 처리
     */
    @ApiOperation(value = "입금확인 상태변경 처리")
    @PostMapping("/updateStatusVBank")
    public ResponseObject<PaymentVbankManage> updateStatusVBank(@RequestBody PaymentVbankManage paymentVbankManage) {

        return ResourceConverter.toResponseObject(orderVBankService.updateStatusVBank(paymentVbankManage));
    }
}
