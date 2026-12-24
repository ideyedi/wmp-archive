package com.wemakeprice.escrow.api.service.order.production.validator;

import static com.wemakeprice.escrow.common.Constants.USER_CLASSIFY_10;
import static com.wemakeprice.escrow.common.Constants.USER_STATUS_Y;
import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.auth.AuthService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.certicate.Certicate;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.support.captcha.CaptchaAdaptor;
import com.wemakeprice.escrow.support.captcha.CaptchaValidParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CertificationMethod;
import com.wemakeprice.order.api.v1.ordersheet.display.RequiredCertificationMethodDecider;
import com.wemakeprice.order.user.BlackUserFilter;
import java.text.MessageFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class CreateUserValidator {

    private final AuthService authService;
    private final CaptchaAdaptor captchaAdaptor;
    private final BlackUserFilter blackUserFilter;

    public void validate(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        String userStatus = paymentOrder.getJoinNonuserParam().getUserStatus();
        Certicate certicate = paymentOrder.getCerticate();
        User user = paymentOrder.getUser();

        if (EscrowStringUtils.isEmpty(user.getUserName())) {
            log.info("회원정보 userName null { mid:", user.getMid(), " }");
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5215, EscrowApiResult.ORDER_CREATE_ERROR_5215.getMessage());
        }

        validationUserCertification(certicate, user, userStatus, orderRequest.getPurchaseProdType());
    }

    /**
     * 본인인증 Token 검증
     * 성인상품 구매시, 전통주 구매시 성인인증 유효기간 검증
     * 전통주는 개인회원만 구매 가능
     *
     * @param certicate
     */
    private void validationUserCertification(Certicate certicate, User user, String userStatus, PurchaseProdType purchaseProdType) {
        boolean userCertificationResult = true;
        // 비회원은 인증여부 확인
        if (userStatus.equals(USER_STATUS_Y)) {
            Certicate rtnCertificate = authService.verifySuccessToken(certicate);
            if (EscrowStringUtils.isNotEmpty(rtnCertificate)) {
                userCertificationResult = rtnCertificate.getIsAuthenticationResult();
                // 구매제한여부 확인
                if (userCertificationResult && !CollectionUtils.isEmpty(rtnCertificate.getBlackUserInfo())) {
                    BlackUserInfo blackUserInfo = blackUserFilter.filterPurchaseRestrict(rtnCertificate.getBlackUserInfo());
                    if (blackUserInfo != null) {
                        log.info("비회원 본인인증 시 구매제한 만료 ... [ 만료일자: {} ]", blackUserInfo.getEndDate());
                        throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5111, MessageFormat.format(EscrowApiResult.ORDER_CREATE_ERROR_5111.getMessage(), blackUserInfo.getEndDate()));
                    }
                }
            }
        } else {
            if (user.getUserType() != USER_TYPE_3 // (비즈니스 회원 제외) 회원이
                    && EscrowStringUtils.isEmpty(user.getMobile1())) { // 휴대폰번호가 없을때
                log.info("(비지니스회원 제외) 회원 휴대폰번호 없을때 본인인증 미수행 ... [isCertificate={}, userClassify={}]", user.getIsCertificate(), user.getUserClassify());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
            }

            // 본인인증여부 false && 점유인증여부 false 이면 인증 실패
            if (user.getUserType() != USER_TYPE_3
                    && !user.getIsCertificate() && !user.getIsSmsCert()) {
                log.info("본인인증/본인확인 실패 ... [isCertificate={}, isSmsCert={}, userClassify={}]", user.getIsCertificate(), user.getIsSmsCert(), user.getUserClassify());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
            }

            // 주문서에서 본인인증 받은 토큰 유효성 재검증
            if (EscrowStringUtils.isNotEmpty(certicate.getAuthenticationSuccessToken())) {
                try {
                    userCertificationResult = authService.verifySuccessToken(certicate).getIsAuthenticationResult();
                } catch (Exception e) {
                    log.info("회원 본인인증 토큰 유효성 검증 실패 ... [successToken={}, userClassify={}]", certicate.getAuthenticationSuccessToken(), user.getUserClassify());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
                }
            } else {
                CertificationMethod requiredCertificationMethod = RequiredCertificationMethodDecider.requiredCertificationMethod(user, purchaseProdType);
                if (requiredCertificationMethod == CertificationMethod.CAPTCHA_CERT) {
                    try {
                        CaptchaValidParam captchaValidParam = new CaptchaValidParam();
                        captchaValidParam.setCaptchaId(certicate.getCaptchaId());
                        captchaValidParam.setCaptchaText(certicate.getCaptchaText());
                        userCertificationResult = captchaAdaptor.validation(captchaValidParam);
                    } catch (Exception e) {
                        log.info("캡챠인증 유효성 검증 실패 ... [captchaId={}, captchaText={}]", certicate.getCaptchaId(), certicate.getCaptchaText());
                        throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
                    }
                }
            }

            //성인상품 OR 전통주
            if (purchaseProdType.isAdultLimit() || purchaseProdType.isLocalLiquor()) {
                //전통주는 개인회원만 구매 가능
                if (purchaseProdType.isLocalLiquor() && user.getUserClassify() != USER_CLASSIFY_10) {
                    log.info("개인회원 아닌 회원의 전통주 구매 ... [isLocalLiquor={}, userClassify={}]", purchaseProdType.isLocalLiquor(), user.getUserClassify());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5070, EscrowApiResult.ORDER_CREATE_ERROR_5070.getMessage());
                }
                //본인인증 여부 확인
                if (!user.getIsCertificate()) {
                    log.info("성인상품,전통주 구매시 본인 인증 확인 실패 ... [isAdultLimit={}, isLocalLiquor={}, isCertificate={}", purchaseProdType.isAdultLimit(), purchaseProdType.isLocalLiquor(), user.getIsCertificate());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
                }
                //성인인증 여부 확인
                if (!user.getIsAdult()) {
                    log.info("성인상품,전통주 구매시 성인 인증 확인 실패 ... [isAdultLimit={}, isLocalLiquor={}]", purchaseProdType.isAdultLimit(), purchaseProdType.isLocalLiquor());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
                }

            }
            //NPU 상품 구매 시, 본인인증 확인 실패
            if (purchaseProdType.isContainNpu() && !user.getIsCertificate()) {
                log.info("NPU 상품 구매시 본인 인증 확인 실패 ... [isContainNpu={}, isCertificate={}]", purchaseProdType.isContainNpu(), user.getIsCertificate());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
            }
            //본인인증 상품 구매 시, 본인인증 확인 실패
            if (purchaseProdType.isContainIcp() && !user.getIsCertificate()) {
                log.info("본인인증 상품 구매시 본인 인증 확인 실패 ... [isContainIcp={}, isCertificate={}]", purchaseProdType.isContainIcp(), user.getIsCertificate());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
            }
        }
        if (!userCertificationResult) {
            log.info("본인/성인 인증 실패 ... [mid={}]", user.getMid());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5031, EscrowApiResult.ORDER_CREATE_ERROR_5031.getMessage());
        }
    }
}
