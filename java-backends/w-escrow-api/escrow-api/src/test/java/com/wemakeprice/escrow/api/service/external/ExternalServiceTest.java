package com.wemakeprice.escrow.api.service.external;

import static org.assertj.core.api.Java6Assertions.assertThat;

import com.wemakeprice.escrow.api.mapper.order.PaymentAdvantageSlaveMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ExternalServiceTest {

    @InjectMocks
    ExternalService externalService;

    @Mock
    PaymentAdvantageSlaveMapper paymentAdvantageSlaveMapper;

    @Test
    public void selectPaymentAdvantageToProdDetail_널값입력() {
        String agentType = null;
        assertThat(externalService.getPaymentAdvantageDetailInfo(agentType)).isNotNull();
        assertThat(externalService.getPaymentAdvantageDetailInfo(agentType).size()).isEqualTo(0);
    }

    @Test
    public void selectPaymentAdvantageToProdDetail_다른값입력() {
        String agentType = "test";
        assertThat(externalService.getPaymentAdvantageDetailInfo(agentType)).isNotNull();
    }

    @Test
    public void selectPaymentAdvantageToProdDetail_정상MWEB() {
        String agentType = "MWEB";
        assertThat(externalService.getPaymentAdvantageDetailInfo(agentType)).isNotNull();
    }

    @Test
    public void selectPaymentAdvantageToProdDetail_정상PC() {
        String agentType = "PC";
        assertThat(externalService.getPaymentAdvantageDetailInfo(agentType)).isNotNull();
    }
}
