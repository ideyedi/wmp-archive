package com.wemakeprice.order.api.v1.ordersheet.display;

import com.wemakeprice.escrow.api.service.user.UserHelper;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CertificationMethod;
import org.springframework.util.StringUtils;

public class RequiredCertificationMethodDecider {
    private RequiredCertificationMethodDecider() {
    }

    public static CertificationMethod requiredCertificationMethod(OrderSheetDisplayControlRequest request) {
        // 비회원이면 본인인증 노출
        if (UserHelper.isNotMember(request.getMid())) {
            return CertificationMethod.IDENTITY_CERT;
        }

        // 1. 성인제한 상품 OR 전통주 상품
        if (request.isAdultLimit() || request.isLocalLiquor()) {
            // 본인인증 여부 와 성인인증 여부 체크
            if (!request.isCertificate() || !request.isAdult()) {
                return CertificationMethod.IDENTITY_CERT;
            }
        }
        // 2. NPU 전용상품
        if (request.isContainNpu()) {
            if (!request.isCertificate()) {
                return CertificationMethod.IDENTITY_CERT;
            }
        }
        // 3. 본인인증 상품
        if (request.isContainIcp()) {
            // 본인인증 상품인 경우 기존 본인인증 고객은 캡챠 인증
            if (request.isCertificate() && !StringUtils.isEmpty(request.getMobile1())) {
                return CertificationMethod.CAPTCHA_CERT;
            } else {
                return CertificationMethod.IDENTITY_CERT;
            }
        }
        // 4. 그 외 상품
        // 비즈니스 회원 (사업자/판매자 는 인증받지 않음)
        if (request.isBusinessMember()) {
            return CertificationMethod.NONE;
        } else {
            // 휴대폰번호가 없는 사업자/판매자 제외 회원은 인증여부와 관계없이 본인인증
            if (StringUtils.isEmpty(request.getMobile1())) {
                return CertificationMethod.IDENTITY_CERT;
            }
            // 휴대번호가 있는 일반회원
            if (!request.isCertificate() && !request.isSmsCert()) {
                if (request.getMobile1().startsWith("01")) {  // 휴대폰 번호가 01로 시작할 때에만 점유인증
                    return CertificationMethod.SMS_CERT;
                } else {    // 본인인증
                    return CertificationMethod.IDENTITY_CERT;
                }
            }
        }
        return CertificationMethod.NONE;
    }

    public static CertificationMethod requiredCertificationMethod(User user, PurchaseProdType purchaseProdType) {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(user.getMid());
        request.setBusinessMember(user.isBusinessMember());
        request.setMobile1(user.getMobile1());
        request.setCertificate(user.getIsCertificate() != null && user.getIsCertificate());
        request.setAdult(user.getIsAdult() != null && user.getIsAdult());
        request.setSmsCert(user.getIsSmsCert() != null && user.getIsSmsCert());
        request.setAdultLimit(purchaseProdType.isAdultLimit());
        request.setLocalLiquor(purchaseProdType.isLocalLiquor());
        request.setContainNpu(purchaseProdType.isContainNpu());
        request.setContainIcp(purchaseProdType.isContainIcp());
        return requiredCertificationMethod(request);
    }
}
