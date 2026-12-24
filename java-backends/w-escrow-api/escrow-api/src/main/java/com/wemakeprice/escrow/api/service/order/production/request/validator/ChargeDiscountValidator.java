package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.charge.ChargeDiscountConverter;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.cart.ChargeDiscount;
import com.wemakeprice.escrow.common.dto.common.PaymentAttr;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.support.discount.charge.ChargeDiscountAdaptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.marker.Markers;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Marker;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChargeDiscountValidator implements OrderRequestValidator {

    private final ChargeDiscountAdaptor chargeDiscountAdaptor;
    private static final Marker CHARGE_DISCOUNT_MARKER = Markers.append("logKey", "CHARGE_DISCOUNT_VALID");

    public void validate(OrderRequest request) {
        if (PaymentAttr.CHARGE_DISCOUNT.name().equals(request.getPayment().getAttr())) {
            chargeDiscountCheck(request);
        }
    }

    private void chargeDiscountCheck(OrderRequest request) {

        Payment payment = request.getPayment();
        String userStatus = request.getJoinNonuserParam().getUserStatus();

        // 신용카드 결제수단이면서, 청구할인 채널ID가 존재하는겨우에
        if (ObjectUtils.notEqual(payment.getParentMethodCd(), ParentMethodCd.CARD) || StringUtils.isBlank(payment.getDirectChannelId())) {
            log.error(CHARGE_DISCOUNT_MARKER, "결제수단 or 채널Id 오류 > payment[{}]", payment);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
        }

        // 비회원 청구할인 제한
        if ("Y".equals(userStatus)) {
            log.error(CHARGE_DISCOUNT_MARKER, "비회원 청구할인 주문 오류 > payment[{}]", payment);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
        }

        long prodNo = request.getOrderProds().stream()
                .map(orderProd -> orderProd.getProdNo())
                .findFirst().orElse(0L);

        List<ChargeDiscount> chargeDiscountList;

        try {
            chargeDiscountList = ChargeDiscountConverter.toChargeDiscount(chargeDiscountAdaptor.getChargeDiscount(prodNo, payment.getDirectChannelId()));
        } catch (IOException e) {
            log.error(CHARGE_DISCOUNT_MARKER, "chargeDiscountAdaptor error > prodNo[{}], payment[{}]", prodNo, payment);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
        }

        ChargeDiscount chargeDiscount = chargeDiscountList.stream()
                .filter(discount -> payment.getMethodCd().equals(discount.getCardCode()))
                .findFirst().orElse(null);

        if (chargeDiscount != null) {
            if (ObjectUtils.notEqual(chargeDiscount.getPgKind(), payment.getPgKind().getPgName())) {
                log.error(CHARGE_DISCOUNT_MARKER, "PgKind error > prodNo[{}], chargeDiscount[{}], payment[{}]", prodNo, chargeDiscount, payment);
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
            } else if (ObjectUtils.notEqual(chargeDiscount.getPgMid(), payment.getPgMid())) {
                log.error(CHARGE_DISCOUNT_MARKER, "PgMid error > prodNo[{}], chargeDiscount[{}], payment[{}]", prodNo, chargeDiscount, payment);
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
            }
        } else {
            log.error(CHARGE_DISCOUNT_MARKER, "chargeDiscount is null > prodNo[{}], chargeDiscountList[{}], payment[{}]", prodNo, chargeDiscountList, payment);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_DISCOUNT_USE);
        }
    }
}
