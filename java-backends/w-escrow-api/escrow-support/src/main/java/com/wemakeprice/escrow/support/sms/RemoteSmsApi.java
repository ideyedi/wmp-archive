package com.wemakeprice.escrow.support.sms;

import com.wemakeprice.escrow.support.sms.dto.SmsCertVerify;
import com.wemakeprice.escrow.support.sms.dto.SmsCertVerifyResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface RemoteSmsApi {
    @POST("/common/smsCert/sendSmsCertCode")
    Call<SmsCertVerifyResponse> sendSmsCertCode(@Body SmsCertVerify smsCertVerify);
}
