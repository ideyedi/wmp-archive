package com.wemakeprice.escrow.api.service.auth;

import com.wemakeprice.escrow.common.dto.certicate.Certicate;

/**
 * Created by dhyoo on 2017. 9. 10..
 */
public interface AuthService {

    Certicate getUser(Certicate certicate);

    Certicate verifySuccessToken(Certicate certicate);

    Certicate firstBuyingCase(Certicate certicate);

}