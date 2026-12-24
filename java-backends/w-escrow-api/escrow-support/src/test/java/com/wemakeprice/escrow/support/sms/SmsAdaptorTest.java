package com.wemakeprice.escrow.support.sms;

import com.wemakeprice.escrow.support.AbstractCall;
import com.wemakeprice.escrow.support.exception.SupportException;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerify;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerifyResponse;
import com.wemakeprice.escrow.support.user.UserAdaptor;
import com.wemakeprice.escrow.support.user.dto.User;
import okhttp3.ResponseBody;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class SmsAdaptorTest {
    @InjectMocks
    private SmsAdaptor smsAdaptor;

    @Mock
    private UserAdaptor userAdaptor;

    @Mock
    private RemoteSmsApi smsApi;

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Test
    public void testSendSms() throws IOException {

        SmsCertVerify req = aRequest();
        req.setMobile("011");

        given(userAdaptor.getUser(req.getMid())).willReturn(Optional.of(anUser(req.getMobile())));

        Call<SmsCertVerifyResponse> call = new AbstractCall<SmsCertVerifyResponse>() {
            @Override
            public Response<SmsCertVerifyResponse> execute() {
                return Response.success(SmsCertVerifyResponse.create("1231"));
            }
        };

        given(smsApi.sendSmsCertCode(req)).willReturn(call);

        //then
        SmsCertVerifyResponse result = smsAdaptor.sendSmsCertCode(req);

        assertThat(result.getSmsCertToken()).isEqualTo("1231");
    }

    @Test
    public void testSendSms_invalid_mobile() throws IOException {

        SmsCertVerify req = aRequest();
        req.setMobile("011");

        given(userAdaptor.getUser(req.getMid())).willReturn(Optional.of(anUser("111")));

        expectedException.expect(SupportException.class);
        expectedException.expectMessage("잘못된 요청입니다.");

        smsAdaptor.sendSmsCertCode(req);
    }

    @Test
    public void testSendSms_SupportException() throws IOException {

        SmsCertVerify req = aRequest();
        req.setMobile("011");

        given(userAdaptor.getUser(req.getMid())).willReturn(Optional.of(anUser(req.getMobile())));
        given(smsApi.sendSmsCertCode(req)).willReturn(new AbstractCall<SmsCertVerifyResponse>() {
            @Override
            public Response<SmsCertVerifyResponse> execute() {
                return Response.error(422, mock(ResponseBody.class));
            }
        });

        expectedException.expect(SupportException.class);

        smsAdaptor.sendSmsCertCode(req);
    }

    private SmsCertVerify aRequest() {
        SmsCertVerify req = new SmsCertVerify();
        req.setMid(1231111L);
        return req;
    }

    private User anUser(String mobile) {
        User user = new User();
        user.setMobile(mobile);
        return user;
    }
}