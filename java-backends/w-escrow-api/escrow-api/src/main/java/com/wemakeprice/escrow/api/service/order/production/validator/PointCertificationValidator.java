package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.point.PointService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.payment.CommonSmsCertSuccessParam;
import com.wemakeprice.escrow.common.dto.payment.PointCertification;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.ZERO;

@RequiredArgsConstructor
@Component
public class PointCertificationValidator {
    private final PointService pointService;
    private final ApiRequestService apiRequestService;
    private final UserInfoService userInfoService;

    public void validate(OrderRequest orderRequest) throws Exception {
        PointCertification pointCertification = orderRequest.getPointCertification();
        long pointPrice = orderRequest.getPurchase().getPointPaymentPrice();
        long mid = orderRequest.getMid();
        User user = orderRequest.getUser();
        validationPointCertification(pointCertification, pointPrice, mid, user);
    }

    /**
     * 포인트 잔액 부족 체크 및 포인트 사용 인증 처리
     *
     * @param pointCertification
     * @param pointUsePrice
     * @param dbMid
     */
    private void validationPointCertification(PointCertification pointCertification, long pointUsePrice, long dbMid, User user) throws Exception {

        boolean pointCertificationResult = false;
        if (pointUsePrice == ZERO) return;
        if (pointUsePrice > Long.parseLong(pointService.getUserPoint(String.valueOf(dbMid)).getTotalPoint())) {
            throw new InvalidRequestParameterException(EscrowApiResult.POINT_SHORTAGE, EscrowApiResult.POINT_SHORTAGE.getMessage());
        }

        /**
         * 포인트 사용금액이 5만원 미만이고 5회이상이 아니면 validation 안함.
         */
        if (pointUsePrice < 50000 && !pointService.needPointSmsAuth(String.valueOf(dbMid))) {
            return;
        }

        if(null == pointCertification){
            throw new InvalidRequestParameterException(EscrowApiResult.POINT_CERTIFICATION, EscrowApiResult.POINT_CERTIFICATION.getMessage());
        }

        /**
         * 포인트 인증 방식 validation
         */
        if (EscrowStringUtils.isNotEmpty(user.getMobile1()) && user.getMobile1().startsWith("01") && pointCertification.getPointCertType().equals("2")) {
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5207, EscrowApiResult.ORDER_CREATE_ERROR_5207.getMessage());
        }
        /** 포인은 인증방식 SMS검증 **/
        if (pointCertification.getPointCertType().equals("1")) {
            if (EscrowStringUtils.isEmpty(pointCertification.getSmsSuccessToken())) {
                throw new InvalidRequestParameterException(EscrowApiResult.POINT_CERTIFICATION, EscrowApiResult.POINT_CERTIFICATION.getMessage());
            }
            pointCertificationResult = apiRequestService.pointCertification(
                    CommonSmsCertSuccessParam.create(
                            pointCertification.getMobile(), pointCertification.getSmsCertCode(), pointCertification.getSmsSuccessToken()));

            /** 포인은 인증방식 비밀번호검증 **/
        } else if (pointCertification.getPointCertType().equals("2")) {
            if (EscrowStringUtils.isEmpty(pointCertification.getPassword())) {
                throw new InvalidRequestParameterException(EscrowApiResult.POINT_CERTIFICATION, EscrowApiResult.POINT_CERTIFICATION.getMessage());
            }
            pointCertificationResult = userInfoService.commonPasswordCheckValidPassword(pointCertification, dbMid);
        }
        //포인트 사용인증에 대한 결과값
        if (!pointCertificationResult) {
            throw new InvalidRequestParameterException(EscrowApiResult.POINT_CERTIFICATION_FAIL, EscrowApiResult.POINT_CERTIFICATION_FAIL.getMessage());
        }
    }
}
