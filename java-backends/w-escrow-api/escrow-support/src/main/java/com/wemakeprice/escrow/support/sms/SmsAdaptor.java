package com.wemakeprice.escrow.support.sms;

import com.google.gson.Gson;
import com.wemakeprice.escrow.support.exception.SupportException;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerify;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerifyResponse;
import com.wemakeprice.escrow.support.user.UserAdaptor;
import com.wemakeprice.escrow.support.user.dto.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@Component
public class SmsAdaptor {
    private final UserAdaptor userAdaptor;

    private final RemoteSmsApi remoteSmsApi;

    private static final String CERT_MESSAGE_TEMPLATE = "DEAL_MESSAGE_00009_SMS";

    public SmsAdaptor(UserAdaptor userAdaptor, RemoteSmsApi remoteSmsApi) {
        this.userAdaptor = userAdaptor;
        this.remoteSmsApi = remoteSmsApi;
    }

    /**
     * 포인트 사용 인증시, 첫구매 SMS 인증시 사용
     *
     * @param
     * @return
     * @throws IOException
     */
    public SmsCertVerifyResponse sendSmsCertCode(SmsCertVerify smsCertVerify) throws IOException {

        User user = userAdaptor.getUser(smsCertVerify.getMid()).orElseThrow(() -> SupportException.create(SmsError.INVALID_REQUEST));
        if (!Objects.equals(user.getMobile(), smsCertVerify.getMobile())) {
            throw SupportException.create(SmsError.INVALID_REQUEST);
        }

        smsCertVerify.setTemplateCode(CERT_MESSAGE_TEMPLATE);
        return sendSms(smsCertVerify);
    }

    private SmsCertVerifyResponse sendSms(SmsCertVerify smsCertVerify) throws IOException {
        log.info(">>> 포인트 인증 번호 발송 호출 mid={}", smsCertVerify.getMid());

        Call<SmsCertVerifyResponse> result = remoteSmsApi.sendSmsCertCode(smsCertVerify);
        Response<SmsCertVerifyResponse> response = result.execute();
        if (!response.isSuccessful()) {
            if (ObjectUtils.isEmpty(response.errorBody()) || ObjectUtils.isEmpty(response.errorBody().charStream())) {
                log.warn("SMS 전송 실패 error = {}", response.raw());
                throw SupportException.create(SmsError.SERVER_ERROR);
            } else {
                SmsCertVerifyResponse smsCertVerifyResponse = new Gson().fromJson(response.errorBody().charStream(), SmsCertVerifyResponse.class);
                throw SupportException.create(SmsError.SERVER_ERROR, smsCertVerifyResponse.getMessage());
            }
        }
        return response.body();
    }
}
