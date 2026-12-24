package com.wemakeprice.escrow.api.mapper.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.escrow.AbstractRepositoryTest;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class PolicySlaveMapperTest extends AbstractRepositoryTest {

    @Autowired
    private PolicySlaveMapper policySlaveMapper;

    @Test
    public void selectPaymentPolicyApply_channelId_isEmpty() {
        // given
        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        paymentPolicyMethodResponse.setPlatform("PC");
        paymentPolicyMethodResponse.setProdNoList(Lists.newArrayList(100184200L));
        paymentPolicyMethodResponse.setLcateList(Lists.newArrayList(1100079));
        paymentPolicyMethodResponse.setMcateList(Lists.newArrayList(2000833));
        paymentPolicyMethodResponse.setScateList(Lists.newArrayList(3007259));
        paymentPolicyMethodResponse.setDcateList(Lists.newArrayList(4013188));
        paymentPolicyMethodResponse.setExistsIos("N");
        paymentPolicyMethodResponse.setExistsWonder("Y");
        paymentPolicyMethodResponse.setChannelId(null);

        // when
        PaymentPolicyApplyMethod result = policySlaveMapper.selectSlavePaymentPolicyApply(paymentPolicyMethodResponse);

        // then
        assertThat(result).isNotNull();
    }

    @Test
    public void selectPaymentPolicyApply_channelId_isNotEmpty() {
        // given
        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        paymentPolicyMethodResponse.setPlatform("PC");
        paymentPolicyMethodResponse.setProdNoList(Lists.newArrayList(100184200L));
        paymentPolicyMethodResponse.setLcateList(Lists.newArrayList(1100079));
        paymentPolicyMethodResponse.setMcateList(Lists.newArrayList(2000833));
        paymentPolicyMethodResponse.setScateList(Lists.newArrayList(3007259));
        paymentPolicyMethodResponse.setDcateList(Lists.newArrayList(4013188));
        paymentPolicyMethodResponse.setExistsIos("N");
        paymentPolicyMethodResponse.setExistsWonder("Y");
        paymentPolicyMethodResponse.setChannelId(1000034L);

        // when
        PaymentPolicyApplyMethod result = policySlaveMapper.selectSlavePaymentPolicyApply(paymentPolicyMethodResponse);

        // then
        assertThat(result).isNotNull();
    }
}
