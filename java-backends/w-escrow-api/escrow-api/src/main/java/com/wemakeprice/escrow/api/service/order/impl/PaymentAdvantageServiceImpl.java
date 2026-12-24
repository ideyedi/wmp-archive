package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.mapper.order.PaymentAdvantageMapper;
import com.wemakeprice.escrow.api.mapper.order.PaymentAdvantageSlaveMapper;
import com.wemakeprice.escrow.api.service.order.PaymentAdvantageService;
import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service("PaymentAdvantageService")
public class PaymentAdvantageServiceImpl implements PaymentAdvantageService {

    @Autowired
    @SuppressWarnings("SpringJavaAutowiringInspection")
    private PaymentAdvantageSlaveMapper paymentAdvantageSlaveMapper;

    @Autowired
    @SuppressWarnings("SpringJavaAutowiringInspection")
    private PaymentAdvantageMapper paymentAdvantageMapper;


    /**
     * 결제수단 혜택문구 조회.
     * slave db 조회 시 에러 발생하면 master db 조회한다
     *
     * @param platform
     * @return
     */
    @Override
    public List<PaymentAdvantage> selectPaymentAdvantage(String platform) {
        List<PaymentAdvantage> paymentAdvantageList;
        try {
            paymentAdvantageList = paymentAdvantageSlaveMapper.selectSlavePaymentAdvantage(platform);
        } catch (Exception e) {
            log.error("selectPaymentAdvantage slave error platform[{}]", platform, e);
            paymentAdvantageList = paymentAdvantageMapper.selectPaymentAdvantage(platform);
        }

        return paymentAdvantageList;
    }
}