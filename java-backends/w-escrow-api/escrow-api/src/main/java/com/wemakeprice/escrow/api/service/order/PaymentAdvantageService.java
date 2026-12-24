package com.wemakeprice.escrow.api.service.order;


import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;

import java.util.List;

public interface PaymentAdvantageService {
    List<PaymentAdvantage> selectPaymentAdvantage(String platform) throws Exception;
}
