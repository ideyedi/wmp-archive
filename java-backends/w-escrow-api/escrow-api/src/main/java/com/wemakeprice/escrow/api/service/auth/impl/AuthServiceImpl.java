package com.wemakeprice.escrow.api.service.auth.impl;

import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.auth.AuthService;
import com.wemakeprice.escrow.common.dto.certicate.Certicate;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * Created by dhyoo on 2017. 9. 10..
 */
@Service("AuthService")
public class AuthServiceImpl implements AuthService {

    @Autowired
    private ResourceClientWrapper resourceClientWrapper;

    /**
     * 본인인증 성공토큰으로 본인인증 User정보를 가져온다
     * @param certicate
     * @return
     */
    @Override
    public Certicate getUser(Certicate certicate) {
        ResponseObject<Certicate> responseObject = resourceClientWrapper.postForResponseObject(
                "member", certicate, ApiName.CERT_USER.getPath(),
                new ParameterizedTypeReference<ResponseObject<Certicate>>(){}
        );


        return responseObject.getData();
    }

    /**
     * 본인인증 성공토큰으로 정상적인 본인인증 여부 검증
     * @param certicate
     * @return
     */
    @Override
    public Certicate verifySuccessToken(Certicate certicate) {
        ResponseObject<Certicate>  responseObject = resourceClientWrapper.postForResponseObject(
                "member", certicate, ApiName.CERTIFICATE.getPath(),
                new ParameterizedTypeReference<ResponseObject<Certicate>>(){}
        );

        return responseObject.getData();
    }

    /**
     * 본인인증 성공토큰으로 본인인증 업데이트
     * @param certicate
     * @return
     */
    @Override
    public Certicate firstBuyingCase(Certicate certicate) {
        ResponseObject<Certicate> responseObject = resourceClientWrapper.postForResponseObject(
                "member", certicate, ApiName.CERT_UPDATE.getPath(),
                new ParameterizedTypeReference<ResponseObject<Certicate>>(){}
        );
        return responseObject.getData();
    }
}
