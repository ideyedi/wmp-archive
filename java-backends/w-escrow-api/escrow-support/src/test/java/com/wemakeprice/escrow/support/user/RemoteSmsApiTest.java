package com.wemakeprice.escrow.support.user;

import com.wemakeprice.escrow.support.sms.RemoteSmsApi;
import com.wemakeprice.escrow.support.sms.SmsConfiguration;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerify;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerifyResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import retrofit2.Call;

import java.io.IOException;

import static org.assertj.core.api.Java6Assertions.assertThat;


@RunWith(SpringRunner.class)
@SpringBootTest(classes = {RemoteSmsApi.class})
@Import(SmsConfiguration.class)
@EnableAutoConfiguration
@ActiveProfiles("support")
@IfProfileValue(name = "spring.profiles.active", values = {"local"})
public class RemoteSmsApiTest {

    @Autowired
    private RemoteSmsApi remoteSmsApi;

    @Test
    public void testSendSmsCertCode() throws IOException {
        SmsCertVerify smsCertVerify = new SmsCertVerify();
        smsCertVerify.setMobile("01065060910");
        smsCertVerify.setTemplateCode("DEAL_MESSAGE_00009_SMS");

        Call<SmsCertVerifyResponse> call = remoteSmsApi.sendSmsCertCode(smsCertVerify);
        SmsCertVerifyResponse result = call.execute().body();
        assertThat(result).isNotNull();
        assertThat(result.getSmsCertToken()).isNotNull();
    }
}