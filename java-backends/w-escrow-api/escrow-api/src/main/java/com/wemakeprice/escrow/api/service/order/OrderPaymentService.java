package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.common.dto.order.OrderPaymentResponse;
import com.wemakeprice.escrow.common.dto.payment.BankAccountVerifyParam;

public interface OrderPaymentService {
    OrderPaymentResponse checkValidBankAccount(BankAccountVerifyParam bankAccountVerifyParam) throws Exception;
}