package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.review.api.constants.ResourceRouteName;
import com.wemakeprice.review.api.exception.SpecNotAllowException;
import com.wemakeprice.review.api.service.UserApiService;
import com.wemakeprice.review.common.ApiCallService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

@Slf4j
@Service
public class UserApiServiceImpl implements UserApiService {
    @Autowired
    private ApiCallService resourceClient;

    @Override
    public Integer getUserMidFromUserId(String userId) {
        if (StringUtils.isEmpty(userId)) {
            throw new SpecNotAllowException("ID 를 입력해 주세요.", "userId is empty!");
        }
        ResponseObject<Map<String, String>> loginDto = null;
        try {
            loginDto = resourceClient.getForResponseObject(ResourceRouteName.USER
                    , "/common/find/getUserDetailByUserId?loginId=" + userId
                    , new ParameterizedTypeReference<ResponseObject<Map<String, String>>>() {
                    });
        } catch (Exception e) {
            log.warn("userByLoginId API Exception! error:{}", ExceptionUtils.getStackTrace(e));
            return 0;
        }

        // 사용자 조회 결과, DTO 혹은 DTO의 data 가 null 인 경우 mid 를 0으로 반환처리 한다.
        // loginId 가 존재하지 않는 값으로 검색 해보면 DTO data는 null 로 반환된다.
        String mid = "0";
        if (loginDto != null && loginDto.getData() != null) {
            mid = loginDto.getData().get("mid");
        }

        return Integer.parseInt(mid);
    }
}
