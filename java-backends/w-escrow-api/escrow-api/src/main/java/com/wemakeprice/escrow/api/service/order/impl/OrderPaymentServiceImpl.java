package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.order.OrderPaymentService;
import com.wemakeprice.escrow.common.dto.order.OrderPaymentResponse;
import com.wemakeprice.escrow.common.dto.payment.BankAccountVerifyParam;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderPaymentServiceImpl implements OrderPaymentService {

    @Autowired
    private ResourceClientWrapper resourceClientWrapper;

    /**
     * 은행 유효성 검사
     * @param bankAccountVerifyParam
     * @return
     * @throws Exception
     */
    public OrderPaymentResponse checkValidBankAccount(BankAccountVerifyParam bankAccountVerifyParam) throws Exception {

        ResponseObject<OrderPaymentResponse> responseObject = resourceClientWrapper.postForResponseObject(
                "payment", bankAccountVerifyParam, ApiName.CHECK_BANK_ACCOUNT.getPath(),
                new ParameterizedTypeReference<ResponseObject<OrderPaymentResponse>>(){}
        );
        return responseObject.getData();
    }
}
