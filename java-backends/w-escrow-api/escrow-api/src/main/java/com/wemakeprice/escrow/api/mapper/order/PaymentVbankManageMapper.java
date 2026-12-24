package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.payment.PaymentVbankManage;

@EscrowMasterConnection
public interface PaymentVbankManageMapper {

    // Insert
    int createPaymentVbankManage(PaymentVbankManage paymentVbankManage);
    // Update
    void updatePaymentVbankManage(PaymentVbankManage paymentVbankManage);
    // Select
    PaymentVbankManage selectPaymentVbankManage(PaymentVbankManage paymentVbankManage);
    // Delete
    void deletePaymentVbankManage(PaymentVbankManage paymentVbankManage);
}