package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.support.dto.BooleanType;
import com.wemakeprice.order.discount.coupon.Coupon;
import com.wemakeprice.order.user.UserClassifyType;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class CommonCouponValidator implements OrderRequestValidator {

    public void validate(OrderRequest orderRequest) {
        List<Coupon> coupons = orderRequest.getCouponInfoCheckList();
        if (CollectionUtils.isEmpty(coupons)) {
            return;
        }

        for (Coupon coupon : coupons) {
            validate(orderRequest, coupon);
        }
    }

    private void validate(OrderRequest orderRequest, Coupon coupon) {
        log.info("validate coupon ... coupon={}", coupon);
        if (coupon.getIsCouponUse() == BooleanType.Y) {
            log.warn("장바구니 쿠폰 사용됨 ... coupon = [{}]", coupon);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
        }

        String methodCd = EscrowStringUtils.NVL(orderRequest.getPayment().getMethodCd());

        /* 할인쿠폰에 결제수단과 고객이 결제한 결제수단이 다를경우 */
        if (BooleanType.Y == coupon.getWpayYn() && !EasyPaymentMethodCd.isWonderPay(methodCd)) {
            log.info("USE_WDPY_ONLY_COUPON_ANOTHER_METHOD - 주문서 = {}, coupon = [{}], ", methodCd, coupon);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5240);
        }

        if (StringUtils.isEmpty(coupon.getPaymentMethod()) || methodCd.equals(coupon.getPaymentMethod())) {
            return;
        }

        // 할인쿠폰에 결제수단과 고객이 결제한 결제수단이 다를경우
        // 회원이 아닌 경우 원더페이에 대한 체크를 한다
        if (orderRequest.getUser().getUserClassifyType() != UserClassifyType.NORMAL && EasyPaymentMethodCd.isWonderPay(coupon.getPaymentMethod())) {
            log.info("WONDER PAY 사용 유효성 체크 실패(개인 회원 아님) ...  userClassify={}", orderRequest.getUser().getUserClassifyType());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5205);
        }

        // 주문서 결제수단 위메프페이 && 쿠폰 결제수단이 카드 이면 검증 제외
        if (!EasyPaymentMethodCd.isWonderPay(methodCd) || EasyPaymentMethodCd.findByCode(coupon.getPaymentMethod())) {
            log.info(" - 상품쿠폰 결제수단이 다름... 주문서={}, coupon = [{}]", methodCd, coupon);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5051);
        }
    }
}
