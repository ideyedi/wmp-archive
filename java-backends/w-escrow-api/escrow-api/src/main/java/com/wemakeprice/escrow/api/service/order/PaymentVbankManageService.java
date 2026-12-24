package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.PaymentVbankManageMapper;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class PaymentVbankManageService {

    private final PaymentVbankManageMapper paymentVbankManageMapper;

    public int createPaymentVbankManage(PaymentVbankManage paymentVbankManage) {
        return paymentVbankManageMapper.createPaymentVbankManage(paymentVbankManage);
    }

    public void updatePaymentVbankManage(PaymentVbankManage paymentVbankManage) {
        paymentVbankManageMapper.updatePaymentVbankManage(paymentVbankManage);
    }

    public PaymentVbankManage selectPaymentVbankManage(PaymentVbankManage paymentVbankManage) {

        if (paymentVbankManage == null) {
            throw new InvalidRequestParameterException(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        return paymentVbankManageMapper.selectPaymentVbankManage(paymentVbankManage);
    }

    public void deletePaymentVbankManage(PaymentVbankManage paymentVbankManage) {
        paymentVbankManageMapper.deletePaymentVbankManage(paymentVbankManage);
    }

    /**
     * 무통장 입금확인 대기상태 여부
     */
    public PaymentVbankManage selectVbankCompleteReady(long purchaseNo) {

        PaymentVbankManage paymentVbankManage = new PaymentVbankManage();
        paymentVbankManage.setPurchaseNo(purchaseNo);
        paymentVbankManage.setProcessType(Constants.ORD_PAY_PROCESS_TYPE_VBANKCOMPLETE);
        paymentVbankManage.setProcessStatus(Constants.PAY_VBANK_PROCESS_STATUS_READY);

        return paymentVbankManageMapper.selectPaymentVbankManage(paymentVbankManage);
    }
}
