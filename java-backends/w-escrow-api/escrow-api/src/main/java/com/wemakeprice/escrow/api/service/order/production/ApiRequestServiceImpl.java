package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.payment.CommonSmsCertSuccessParam;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.stock.ProdStatusSetDto;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.green.util.WmpServletUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wmp.point.dto.CancelPointDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.util.Map;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5096;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5097;

/**
 * Created by hoons on 2017. 7. 31..
 */
@Slf4j
@Service
public class ApiRequestServiceImpl implements ApiRequestService {

    @Autowired
    private ResourceClientWrapper resourceClientWrapper;
    @Autowired
    private ResourceClient resourceClient;
    @Autowired
    private OrderPointLogic orderPointLogic;

    /** api 요청 */

    /**
     * 유저 정보 조회
     */
    @Override
    public User getUser(long mid) {

        String getUserUrl = ApiName.USER_BY_MID.getPath() + "/?masking=n&mid=" + mid;
        ResponseObject<User> responseObject = resourceClient.getForResponseObject("member", getUserUrl,
                new ParameterizedTypeReference<ResponseObject<User>>() {
                });
        return responseObject.getData();
    }

    /**
     * 비회원 정보 조회
     */
    @Override
    public long getNonmember(JoinNonuserParam joinNonuserParam) {
        ResponseObject<JoinNonuserParam> responseObject = resourceClientWrapper.postForResponseObject(
                "member", joinNonuserParam, ApiName.ADD_NONUSER.getPath(),
                new ParameterizedTypeReference<ResponseObject<JoinNonuserParam>>() {
                });
        JoinNonuserParam resultJoinNonuserParam = responseObject.getData();
        return resultJoinNonuserParam.getMid();
    }

    /**
     * 주문 재고 전달
     */
    @Override
    public void callProdStock(ProdStatusSetDto prodStatus) {
        log.info("callProdStock ... prodNo:{}, saleCount:{}, prodStatus:{}", prodStatus.getProdNo(), prodStatus.getSalesCount(), prodStatus);
        resourceClient.postForResponseObject(
                "deal", prodStatus, ApiName.DEAL_API_ORDER_PROD_STOCK.getPath(),
                new ParameterizedTypeReference<ResponseObject<ProdStatusSetDto>>() {
                });
    }


    /**
     * Mobile 결제서버 승인요청
     *
     * @param paymentOrder
     * @return
     */
    @Override
    public PgReturn connectionPaymentServerForMobile(PaymentOrder paymentOrder, TotalOrderPrice totalOrderPrice) {
        PgMobileSetAuth pgMobileSetAuth = paymentOrder.getPgMobileSetAuth();
        pgMobileSetAuth.setMid(paymentOrder.getPurchase().getMid());
        PgReturn resultPaymentOrder = null;
        try {
            log.info("승인요청 Data [ 생성: {}, PG인증: {}]", totalOrderPrice.getCreatePgPrice(), pgMobileSetAuth.getPgAmount());

            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(WmpHeaderKey.CLIENT_IP, WmpServletUtils.currentRequest().getHeader(WmpHeaderKey.CLIENT_IP));

            //PG승인요청 금액 저장
            pgMobileSetAuth.setPgAmount(String.valueOf(totalOrderPrice.getCreatePgPrice()));
            ResponseObject<PgReturn> responseObject = resourceClientWrapper.postForResponseObject(
                    "payment", pgMobileSetAuth, ApiName.ORDER_MOBILE_PROCESSING.getPath(),
                    httpHeaders, new ParameterizedTypeReference<ResponseObject<PgReturn>>() {
                    });
            resultPaymentOrder = responseObject.getData();
        } catch (Exception e) {
            CancelPointDTO cancelPointDTO = orderPointLogic.userPointCancel(paymentOrder);
            paymentOrder.setCancelPointDTO(cancelPointDTO);
            PgReturn pgReturn = new PgReturn();
            pgReturn.setReceiveCd(String.valueOf(ORDER_CREATE_ERROR_5096.getResultCode()));
            pgReturn.setReceiveMessage(ORDER_CREATE_ERROR_5096.getMessage());
            paymentOrder.setPgReturn(pgReturn);

            log.error(" - [ORDER_CREATE_ERROR_5096] ORDER_MOBILE_PROCESSING 중 Exception 발생 .. pgReturn:{}", pgReturn);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5096);
        }
        return resultPaymentOrder;
    }


    /**
     * PC 결제 서버 승인 요청
     */
    @Override
    public PgReturn connectionPaymentServer(PaymentOrder paymentOrder, TotalOrderPrice totalOrderPrice) {
        PgSetAuth pgSetAuth = paymentOrder.getPgSetAuth();
        pgSetAuth.setMid(paymentOrder.getPurchase().getMid());
        pgSetAuth.setPgKind(paymentOrder.getPayment().getPgKind());

        PgReturn resultPaymentOrder = null;
        try {
            log.info("승인요청 Data ... 생성:{}, , PG인증:{}", totalOrderPrice.getCreatePgPrice(), pgSetAuth.getPgAmount());

            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(WmpHeaderKey.CLIENT_IP, WmpServletUtils.currentRequest().getHeader(WmpHeaderKey.CLIENT_IP));
            //PG승인요청 금액 저장
            pgSetAuth.setPgAmount(String.valueOf(totalOrderPrice.getCreatePgPrice()));
            ResponseObject<PgReturn> responseObject = resourceClientWrapper.postForResponseObject(
                    "payment", pgSetAuth, ApiName.ORDER_PROCESSING.getPath(),
                    httpHeaders, new ParameterizedTypeReference<ResponseObject<PgReturn>>() {
                    });
            resultPaymentOrder = responseObject.getData();
        } catch (Exception e) {
            CancelPointDTO cancelPointDTO = orderPointLogic.userPointCancel(paymentOrder);
            paymentOrder.setCancelPointDTO(cancelPointDTO);
            PgReturn pgReturn = new PgReturn();
            pgReturn.setReceiveCd(String.valueOf(ORDER_CREATE_ERROR_5097.getResultCode()));
            pgReturn.setReceiveMessage(ORDER_CREATE_ERROR_5097.getMessage());
            paymentOrder.setPgReturn(pgReturn);
            log.error(" - [ORDER_CREATE_ERROR_5097] ORDER_MOBILE_PROCESSING 중 Exception 발생 ... pgReturn:{}", pgReturn, e);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5097);
        }
        return resultPaymentOrder;
    }

    /**
     * 포인트 인증 요청
     */
    @Override
    public boolean pointCertification(CommonSmsCertSuccessParam commonSmsCertSuccessParam) {
        try {
            ResponseObject<Map<String, Boolean>> responseObject = resourceClientWrapper.postForResponseObject(
                    "member", commonSmsCertSuccessParam, ApiName.POINT_CERTIFICATION.getPath(),
                    new ParameterizedTypeReference<ResponseObject<Map<String, Boolean>>>() {
                    });
            return responseObject.getData().get("isVerifySuccessToken");
        } catch (Exception e) {
            return false;
        }
    }

}
