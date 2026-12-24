package com.wemakeprice.order.create.validator;

import static com.wemakeprice.escrow.common.Constants.ENG;
import static com.wemakeprice.escrow.common.Constants.KOR;
import static com.wemakeprice.escrow.common.Constants.NUM;
import static com.wemakeprice.escrow.common.Constants.SPC_3;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.ShipDoorAccess;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.order.create.validator.input.CouponInputValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderRequestInputValidator {

    private final CouponInputValidator couponInputValidator;

    /**
     * 주문서 입력 문자에 대한 Validation
     */
    public void validate(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();

        /* 보내는사람 체크 */
        validateSenderName(paymentOrder.getPurchase());

        /* 받는사람 자릿수 체크 */
        validateReceiverName(shippingAddress);

        /* 연락처 자릿수 체크 */
        validatePhone(shippingAddress);

        /* 배송지 주소 체크 */
        validateAddress(shippingAddress);

        /* 배송시 요청사항(직접입력시) 체크 */
        validateShippingMessage(shippingAddress);

        /* 출입방법 체크 */
        validateShippingDoorAccess(shippingAddress);

        couponInputValidator.validate(orderRequest);
    }

    private void validateSenderName(Purchase purchase) {
        if (StringUtils.isEmpty(purchase.getSenderNm())) {
            return;
        }

        // 자릿수 체크
        if (!OrderUtils.isLengthCheck(purchase.getSenderNm(), 1, 16)) {
            log.info("보내는사람 최소(1) 혹은 최대(16) 자릿수 초과  senderNm : {}", purchase.getSenderNm());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5037);
        }
        // 입력가능문자 체크
        if (!OrderUtils.isPattern(purchase.getSenderNm(), KOR, ENG, NUM, SPC_3)) {
            log.info("보내는사람 입력 불가능 문자 저장 senderNm: {}", purchase.getSenderNm());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5038);
        }
    }

    private void validateReceiverName(ShippingAddress shippingAddress) {
        if (!OrderUtils.isLengthCheck(shippingAddress.getReceiverName(), 2, 20)) {
            log.info("받는사람 최소(2) 혹은 최대(20) 자릿수 초과 receiverName: {}", shippingAddress.getReceiverName());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5039);
        }
        // 받는사람 입력가능문자 체크
        if (!OrderUtils.isPattern(shippingAddress.getReceiverName(), KOR, ENG, NUM, SPC_3)) {
            log.info("받는사람 입력 불가능 문자 저장 receiverName: {}", shippingAddress.getReceiverName());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5040);
        }
    }

    private void validatePhone(ShippingAddress shippingAddress) {
        if (!OrderUtils.isLengthCheck(shippingAddress.getPhone(), 9, 12)) {
            log.info("연락처 최소(9) 혹은 최대(12) 자릿수 초과  phone: {}", shippingAddress.getPhone());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5041, EscrowApiResult.ORDER_CREATE_ERROR_5041.getMessage());
        }
        // 연락처 입력가능문자 체크
        if (!OrderUtils.isPattern(shippingAddress.getPhone(), NUM)) {
            log.info("연락처 입력 불가능 문자 저장 phone: {}", shippingAddress.getPhone());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5042, EscrowApiResult.ORDER_CREATE_ERROR_5042.getMessage());
        }
    }

    private void validateAddress(ShippingAddress shippingAddress) {
        // 상세주소 자릿수체크
        if (!OrderUtils.isLengthCheck(shippingAddress.getAddr2(), 1, 100)) {
            log.info("상세주소 최소(1) 혹은 최대(100) 자릿수 초과  addr2: {}", shippingAddress.getAddr2());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5043, EscrowApiResult.ORDER_CREATE_ERROR_5043.getMessage());
        }
        // [ESCROW-778] 배송지 상세주소 입력가능문자 체크 제거 (운영 중 이슈 발생 시, 입력불가문자를 추가할 예정)
        if (OrderUtils.isLimitPattern(shippingAddress.getAddr2())) {
            log.info("상세주소 입력 불가능 문자 저장  addr2: {}", shippingAddress.getAddr2());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5044, EscrowApiResult.ORDER_CREATE_ERROR_5044.getMessage());
        }

        // 도로명 주소가 존재할 경우 지번 상세주소와 도로명 상세주소가 일치 하지 않을 경우 예외처리
        if (StringUtils.isNotEmpty(shippingAddress.getRoadAddr1()) && !shippingAddress.getAddr2().equals(shippingAddress.getRoadAddr2())) {
            log.info("도로명 상세 주소와 지번 상세 주소가 불일치 {} ", shippingAddress);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5243, EscrowApiResult.ORDER_CREATE_ERROR_5243.getMessage());
        }
    }

    private void validateShippingMessage(ShippingAddress shippingAddress) {
        if (StringUtils.isEmpty(shippingAddress.getMessage())) {
            return;
        }

        // 자릿수 체크
        int maxLength = StringUtils.isEmpty(shippingAddress.getHopeDeliveryDate()) ? 50 : 28;
        if (!OrderUtils.isLengthCheck(shippingAddress.getMessage(), 1, maxLength)) {
            log.info("배송비요청사항 최소(1) 혹은 최대({}) 자릿수 초과 message=[{}] ", maxLength, shippingAddress.getMessage());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5045, EscrowApiResult.ORDER_CREATE_ERROR_5045.getMessage());
        }

        // 입력가능문자 체크
        if (!OrderUtils.isPattern(shippingAddress.getMessage(), KOR, ENG, NUM, SPC_3)) {
            log.info("배송시요청사항 입력 불가능 문자 저장 message=[{}] ", shippingAddress.getMessage());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5046, EscrowApiResult.ORDER_CREATE_ERROR_5046.getMessage());
        }
    }

    private void validateShippingDoorAccess(ShippingAddress shippingAddress) {
        ShipDoorAccess shipDoorAccess = ShipDoorAccess.find(shippingAddress.getDoorAccess());

        // 출입방법이 없거나 추가정보를 입력받지 않으면 리턴
        if (shipDoorAccess == null || !shipDoorAccess.isEnterExtra()) {
            return;
        }

        String doorAccessExtra = shippingAddress.getDoorAccessExtra();

        // 출입방법이 필수인 경우
        if (shipDoorAccess.isNeedExtra() && StringUtils.isBlank(doorAccessExtra)) {
            log.info("출입방법추가정보가 없음");
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5259, EscrowApiResult.ORDER_CREATE_ERROR_5259.getMessage());
        }

        if (StringUtils.isNotEmpty(doorAccessExtra)) {
            // 자릿수체크.
            if (!OrderUtils.isLengthCheck(doorAccessExtra, 0, 50)) {
                log.info("출입방법추가정보 최대(50) 자릿수 초과 message=[{}] ", shippingAddress.getDoorAccessExtra());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5256, EscrowApiResult.ORDER_CREATE_ERROR_5256.getMessage());
            }
            // 입력가능문자 체크
            if (!OrderUtils.isPattern(doorAccessExtra, KOR, ENG, NUM, SPC_3)) {
                log.info("출입방법추가정보 입력 불가능 문자 저장 message=[{}] ", shippingAddress.getDoorAccessExtra());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5257, EscrowApiResult.ORDER_CREATE_ERROR_5257.getMessage());
            }
        }
    }
}
