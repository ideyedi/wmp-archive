//package com.wemakeprice.escrow.api.service.order.impl;
//
//import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
//import com.wemakeprice.escrow.api.mapper.order.PaymentVbankManageMapper;
//import com.wemakeprice.escrow.api.service.order.PaymentVbankManageService;
//import com.wemakeprice.escrow.common.Constants;
//import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
//import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//@Slf4j
//@RequiredArgsConstructor
//@Service
//public class PaymentVbankManageServiceImpl implements PaymentVbankManageService {
//
//    private final PaymentVbankManageMapper paymentVbankManageMapper;
//
//    @Override
//    public int createPaymentVbankManage(PaymentVbankManage paymentVbankManage) {
//        return paymentVbankManageMapper.createPaymentVbankManage(paymentVbankManage);
//    }
//
//
//    @Override
//    public void updatePaymentVbankManage(PaymentVbankManage paymentVbankManage) {
//        paymentVbankManageMapper.updatePaymentVbankManage(paymentVbankManage);
//    }
//
//    @Override
//    public PaymentVbankManage selectPaymentVbankManage(PaymentVbankManage paymentVbankManage) {
//
//        if (paymentVbankManage == null) {
//            throw new InvalidRequestParameterException(EscrowApiResult.INVALID_REQUEST_PARAMETER);
//        }
//
//        return paymentVbankManageMapper.selectPaymentVbankManage(paymentVbankManage);
//    }
//
//    @Override
//    public void deletePaymentVbankManage(PaymentVbankManage paymentVbankManage) {
//        paymentVbankManageMapper.deletePaymentVbankManage(paymentVbankManage);
//    }
//
//    /**
//     * 무통장 입금확인 대기상태 여부
//     */
//    @Override
//    public PaymentVbankManage selectVbankCompleteReady(long purchaseNo) {
//
//        PaymentVbankManage paymentVbankManage = new PaymentVbankManage();
//        paymentVbankManage.setPurchaseNo(purchaseNo);
//        paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);
//        paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);
//
//        return paymentVbankManageMapper.selectPaymentVbankManage(paymentVbankManage);
//    }
//}
