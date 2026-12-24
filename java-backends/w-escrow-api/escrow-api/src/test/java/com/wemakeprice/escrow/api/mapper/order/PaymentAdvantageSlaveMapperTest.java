package com.wemakeprice.escrow.api.mapper.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.escrow.AbstractRepositoryTest;

import java.util.List;

import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class PaymentAdvantageSlaveMapperTest extends AbstractRepositoryTest {

    @Autowired
    private PaymentAdvantageSlaveMapper paymentAdvantageSlaveMapper;

    @Test
    public void test() {

        List<PaymentAdvantage> result = paymentAdvantageSlaveMapper.selectSlavePaymentAdvantage("MOBILE");
        assertThat(result).isNotEmpty();
    }
}
