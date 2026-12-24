package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.PaymentVbankManageService;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "무통장결제관리")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/order")
@RestController
public class PaymentVbankManageController {

    private final PaymentVbankManageService paymentVbankManageService;

    @ApiOperation(value = "무통장관리 생성(X)", hidden = true)
    @PostMapping("/createPaymentVbankManage")
    public ResponseObject<Integer> createPaymentVbankManage(@RequestBody PaymentVbankManage paymentVbankManage) {
        return ResourceConverter.toResponseObject(paymentVbankManageService.createPaymentVbankManage(paymentVbankManage));
    }

    @ApiOperation(value = "무통장관리 조회", hidden = true)
    @PostMapping("/selectPaymentVbankManage")
    public ResponseObject<PaymentVbankManage> selectPaymentVbankManage(@RequestBody PaymentVbankManage paymentVbankManage) {
        return ResourceConverter.toResponseObject(paymentVbankManageService.selectPaymentVbankManage(paymentVbankManage));
    }

    @ApiOperation(value = "무통장관리 수정(X)", hidden = true)
    @PostMapping("/updatePaymentVbankManage")
    public void updatePaymentVbankManage(@RequestBody PaymentVbankManage paymentVbankManage) {
        paymentVbankManageService.updatePaymentVbankManage(paymentVbankManage);
    }

    @ApiOperation(value = "무통장관리 삭제(X)", hidden = true)
    @PostMapping("/deletePaymentVbankManage")
    public void deletePaymentVbankManage(@RequestBody PaymentVbankManage paymentVbankManage) {
        paymentVbankManageService.deletePaymentVbankManage(paymentVbankManage);
    }
}
