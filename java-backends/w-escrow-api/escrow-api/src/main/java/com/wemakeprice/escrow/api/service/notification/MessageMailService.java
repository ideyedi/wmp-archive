package com.wemakeprice.escrow.api.service.notification;

import com.wemakeprice.escrow.api.mapper.admin.CommonAdminTargetMapper;
import com.wemakeprice.escrow.api.mapper.order.MessageMailMapper;
import com.wemakeprice.escrow.common.dto.user.UserStatus;
import com.wemakeprice.escrow.common.model.Profiles;
import com.wemakeprice.escrow.common.dto.admin.CommonAdminTarget;
import com.wemakeprice.escrow.common.dto.admin.ManageKey;
import com.wemakeprice.escrow.common.dto.admin.TargetType;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.green.crypto.CryptoService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageMailService {

    private final CommonAdminTargetMapper commonAdminTargetMapper;
    private final MessageMailMapper messageMailMapper;
    private final Notifier messageNotifier;
    private final Notifier mailNotifier;
    private final CryptoService cryptoService;

    @Value("${sendMessageMail.message.enabled}")
    private boolean messageEnabled;
    @Value("${sendMessageMail.mail.enabled}")
    private boolean mailEnabled;
    @Value("${spring.profiles.active}")
    private String profilesActive;

    /**
     * 문자&메일발송 서비스
     * <p>
     * 1) 비회원 결제완료시(무통장외) - 문자, 메일
     * 2) 회원 결제완료시(무통장외) - 메일
     * 3) 회원/비회원 무통장 주문시 - 문자, 메일
     * 4) 회원/비회원 무통장 입금확인/입금만료시 - 문자, 메일
     * <p>
     * 추가사항)
     * - 티켓상품 포함된 주문의 경우 메시지 미발송
     * - 티켓상품 주문시 배송지정보 제외된 템플릿 적용(무통장외 결제수단 주문시, 무통장주문 입금확인시)
     */
    public void sendMessageMail(MessageMailDto dto) {
        NotificationType notificationType = dto.getType();
        long purchaseNo = dto.getPurchaseNo();
        boolean isSendMessage = dto.isSendMessage();
        boolean isSendMail = dto.isSendMail();

        StringBuilder logInfoStr = new StringBuilder();
        logInfoStr.append("\n>>>> 메시지/메일전송 START - { messageEnabled:").append(messageEnabled)
            .append(", mailEnabled:").append(mailEnabled).append(" }")
            .append("\n메시지/메일전송 대상정보 - { purchaseNo:").append(purchaseNo)
            .append(", isSendMessage:").append(isSendMessage)
            .append(", isSendMail:").append(isSendMail).append(" }");

        try {
            // 문자,메일 발송이 모두 없는 경우,
            if (!(isSendMessage && messageEnabled) && !(isSendMail && mailEnabled)) {
                return;
            }

            // 주문완료외 PaymentOrder값이 없을경우 주문정보 조회
            PaymentOrder paymentOrder = dto.getPaymentOrder();
            if (paymentOrder == null) {
                paymentOrder = getPaymentOrder(purchaseNo);
                if (paymentOrder == null) {
                    logInfoStr.append("\npaymentOrder is null..");
                    return;
                }
            }
            Purchase purchase = paymentOrder.getPurchase();

            /** 특정 MID 발송여부 체크 */
            boolean isSend = isSendMessage(profilesActive, String.valueOf(purchase.getMid()));
            logInfoStr.append("\n메일전송 mid check - { isSend:").append(isSend)
                .append(", NonmemberOrderYn:").append(purchase.getNonmemberOrderYn())
                .append(", profilesActive : ").append(profilesActive)
                .append(", mid : ").append(purchase.getMid()).append("}");

            if (!(isSend || UserStatus.isNonUser(purchase.getNonmemberOrderYn()))) {
                return;
            }

            /** 1. 문자발송 */
            logInfoStr.append("\n메시지 발송여부 체크 - { checkMessage:").append(isSendMessage).append(" }");
            String messageTo = cryptoService.decryptMobile(purchase.getBuyerPhone());
            if (isSendMessage && messageEnabled) {
                messageNotifier.send(notificationType, paymentOrder, messageTo, logInfoStr);
            }

            /** 2. 메일발송 */
            if (isSendMail && mailEnabled) {
                mailNotifier.send(notificationType, paymentOrder, dto.getMailTo(), logInfoStr);
            }
        } catch (Exception e) {
            log.error(" - 메시지/메일전송 실패 ... purchaseNo:{}", purchaseNo, e);
        } finally {
            logInfoStr.append("\n>>>> 메시지/메일전송 END");
            log.info(logInfoStr.toString());
        }
    }

    /**
     * 주문/결제정보 조회
     */
    private PaymentOrder getPaymentOrder(long purchaseNo) {

        /* Purchase 조회 */
        Purchase purchase = messageMailMapper.selectPurchase(purchaseNo);
        if (purchase == null) {
            return null;
        }

        long paymentNo = purchase.getPaymentNo();
        PaymentSeed paymentSeed = messageMailMapper.selectPaymentSeed(paymentNo);
        Payment payment = messageMailMapper.selectPayment(paymentNo);
        List<Bundle> bundleList = messageMailMapper.selectBundle(purchaseNo);
        for (Bundle bundle : bundleList) {
            Shipping shipping = messageMailMapper.selectShipping(bundle.getBundleNo());

            bundle.setShipping(shipping);
            bundle.setShippingAddress(messageMailMapper.selectShippingAddress(shipping.getShipAddrNo()));
            bundle.setOrderProdList(messageMailMapper.selectOrderProd(bundle.getBundleNo()));
        }
        // 마지막에 들어간것 기준으로 처리
        ShippingAddress shippingAddress = bundleList.get(bundleList.size() - 1).getShippingAddress();
        shippingAddress.setReceiverName(cryptoService.decryptName(shippingAddress.getReceiverName()));
        shippingAddress.setPhone(cryptoService.decryptMobile(shippingAddress.getPhone()));

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPurchase(purchase);
        paymentOrder.setPaymentSeed(paymentSeed);
        paymentOrder.setPayment(payment);
        paymentOrder.setBundleList(bundleList);
        paymentOrder.setShippingAddress(shippingAddress);

        return paymentOrder;
    }

    /**
     * 서버별 문자/메일 발송여부 Mid 체크
     */
    public boolean isSendMessage(String profile, String mid) {
        // prod는 발송
        if (!Profiles.findByCode(profile).isTest()) {
            return true;
        }

        CommonAdminTarget commonAdminTarget = new CommonAdminTarget();
        commonAdminTarget.setManageKey(ManageKey.TEST_MESSAGE_RECEIVER);
        commonAdminTarget.setTargetType(TargetType.MID);
        commonAdminTarget.setValues(Collections.singletonList(mid));
        return commonAdminTargetMapper.targetMatchCount(commonAdminTarget) > 0;
    }
}
