package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;

import java.util.List;

@EscrowSlaveConnection
public interface PaymentMethodMapper {
    PaymentMethod selectPaymentMethodByPgCode(PaymentMethod paymentMethod);

    /**
     * 결제수단코드를 위메프페이 원더코드로 변환하기 위함.
     * @return
     */
    List<PaymentMethod> selectPaymentMethodsForWPay();
}
