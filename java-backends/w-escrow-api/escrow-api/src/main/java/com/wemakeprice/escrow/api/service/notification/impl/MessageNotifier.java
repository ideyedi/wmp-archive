package com.wemakeprice.escrow.api.service.notification.impl;

import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getDateFormat;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getPriceFormat;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getProdNameForMessage;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.isMobileNumberValidate;
import static com.wemakeprice.escrow.common.dto.notification.NotificationConstants.MESSAGE_CHANNEL_E;
import static com.wemakeprice.escrow.common.dto.notification.NotificationConstants.MESSAGE_PUSH_1;
import static com.wemakeprice.escrow.common.dto.notification.NotificationConstants.SERVICE_ESCROW_API;

import com.wemakeprice.escrow.api.mapper.order.MessageMailMapper;
import com.wemakeprice.escrow.api.service.notification.Notifier;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.notification.MessageInfo;
import com.wemakeprice.escrow.common.dto.notification.MessageTemplateType;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.notification.ResponseMessageMail;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.dto.user.UserStatus;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.util.WmpMaskingUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class MessageNotifier implements Notifier {

    private final MessageMailMapper messageMailMapper;
    private final ResourceClient resourceClient;
    private final CryptoService cryptoService;

    @Value("${front-web-url.mobile}")
    private String frontMWebUrl;

    @Override
    public void send(NotificationType notificationType, PaymentOrder paymentOrder, String sendTo, StringBuilder logInfoStr) {
        // 선물하기 SNS로 전달한 경우 전화번호 없으므로 문자 전송 스킵.
        if (paymentOrder.isGiftBySNS()) {
            logInfoStr.append("\n선물하기 SNS로 전달");
            return;
        }

        // 주문완료 메시지 전송
        sendOrderMessage(notificationType, paymentOrder, sendTo, logInfoStr);

        // 선물하기 메시지 전송
        if (paymentOrder.isGift()) {
            sendGiftMessage(paymentOrder, logInfoStr);
        }
    }

    /**
     * 주문 완료 메시지 (주문자에게 전송)
     */
    private void sendOrderMessage(NotificationType notificationType, PaymentOrder paymentOrder, String sendTo, StringBuilder logInfoStr) {
        MessageTemplateType messageTemplate = getMessageTemplate(notificationType, paymentOrder);
        if (messageTemplate == null) {
            logInfoStr.append("\nmessageTemplate is null")
                .append("\nsendMsgMailType[").append(notificationType.getCode())
                .append("]nonmemberOrderYn[").append(paymentOrder.getPurchase().getNonmemberOrderYn())
                .append("]ParentMethodCd[").append(paymentOrder.getPayment().getParentMethodCd().getName()).append("]");
            return;
        }

        logInfoStr.append("\nmessageTemplate : ").append(messageTemplate).append("(").append(messageTemplate.getCode()).append(")");

        sendTo = StringUtils.isEmpty(sendTo) ? cryptoService.decryptMobile(paymentOrder.getPurchase().getBuyerPhone()) : sendTo;
        if (!isMobileNumberValidate(sendTo)) {
            logInfoStr.append("\nMobileNumber is invalid : ").append(sendTo);
            return;
        }

        MessageInfo messageInfo = getMessageInfo(paymentOrder, messageTemplate, sendTo);
        if (messageInfo == null) {
            logInfoStr.append("\n- Message 정보 설정 실패");
            return;
        }

        // 문자 메시지 발송
        try {
            // 무통장 입금 요청일경우 Push로 발송되도록 수정
            ApiName apiName = MessageTemplateType.isVBankOrder(messageInfo.getTemplateCode()) ? ApiName.SEND_PUSH : ApiName.SEND_MESSAGE;

            // WStyle 앱 내 주문일 경우 v-message 사용
            boolean isWStyle = WmpAppName.W_Style.equals(paymentOrder.getPurchase().getAppNm());
            if (isWStyle) {
                resourceClient.postForResponseEntity(ApiType.V_SHIPPING.getId(), messageInfo, apiName.getPath(), Void.class);
                logInfoStr.append("\n- WStyle Message has no response.");
                return;
            }

            @SuppressWarnings("unchecked")
            ResponseObject<ResponseMessageMail> response = resourceClient.postForResponseObject(ApiType.MESSAGE.getId(), messageInfo
                , apiName.getPath(), new ParameterizedTypeReference<ResponseObject<ResponseMessageMail>>() {});
            logInfoStr.append("\nMessage response.getData() : ").append(response.getData().toString());

        } catch (Exception e) {
            logInfoStr.append("\n- send message error : ").append(ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 선물하기 메시지 (선물 수령자에게 전송)
     */
    private void sendGiftMessage(PaymentOrder paymentOrder, StringBuilder logInfoStr) {
        logInfoStr.append("\n>> 선물하기 Message 전송");

        MessageTemplateType messageTemplate = MessageTemplateType.GIFT_RECEIVE;
        String sendTo = paymentOrder.getShippingAddress().getPhone();
        if (!isMobileNumberValidate(sendTo)) {
            logInfoStr.append("\n선물하기 받는 사람 휴대폰번호 오류 : ").append(sendTo);
            return;
        }

        MessageInfo messageInfo = getMessageInfo(paymentOrder, messageTemplate, sendTo);
        if (messageInfo == null) {
            logInfoStr.append("\n- 선물하기 Message 정보 설정 실패");
            return;
        }

        try {
            @SuppressWarnings("unchecked")
            ResponseObject<ResponseMessageMail> response = resourceClient.postForResponseObject(ApiType.MESSAGE.getId(), messageInfo
                , ApiName.SEND_MESSAGE.getPath(), new ParameterizedTypeReference<ResponseObject<ResponseMessageMail>>() {});
            logInfoStr.append("\n선물하기 Message response.getData() : ").append(response.getData().toString());

        } catch (Exception e) {
            logInfoStr.append("\n- 선물하기 send message error : ").append(ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 문자 템플릿 가져오기
     */
    private MessageTemplateType getMessageTemplate(NotificationType notificationType, PaymentOrder paymentOrder) {
        boolean isNoMember = UserStatus.isNonUser(paymentOrder.getPurchase().getNonmemberOrderYn());
        boolean isVBank = ParentMethodCd.VBANK.equals(paymentOrder.getPayment().getParentMethodCd());
        boolean isTicketProd = paymentOrder.hasTicketOrLocalProduct();

        return MessageTemplateType.from(notificationType, isNoMember, isVBank, isTicketProd);
    }

    /**
     * Message 정보 설정
     */
    private MessageInfo getMessageInfo(PaymentOrder paymentOrder, MessageTemplateType messageTemplate, String sendTo) {

        try {
            Purchase purchase = paymentOrder.getPurchase();

            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setService(SERVICE_ESCROW_API);
            messageInfo.setTemplateCode(messageTemplate.getCode());
            messageInfo.setCallTo(sendTo);
            messageInfo.setTemplateArg(getTemplateArgs(paymentOrder, messageTemplate));

            if (MessageTemplateType.isVBankOrder(messageTemplate)) {
                /* 원더톡 발송하기 위한 추가 인자값 설정 */
                messageInfo.setMid(purchase.getMid());
                messageInfo.setChannel(MESSAGE_CHANNEL_E);
                messageInfo.setPushMode(MESSAGE_PUSH_1);
                messageInfo.setAppName(purchase.getAppNm());
            }
            return messageInfo;

        } catch (Exception e) {
            log.error(" - Message 정보 설정 실패", e);
            return null;
        }
    }

    private List<String> getTemplateArgs(PaymentOrder paymentOrder, MessageTemplateType messageTemplate) {
        Purchase purchase = paymentOrder.getPurchase();
        Payment payment = paymentOrder.getPayment();
        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();

        String buyerNm = cryptoService.decryptName(purchase.getBuyerNm());
        String prodName = getProdNameForMessage(paymentOrder);

        List<String> templateArg = new ArrayList<>();
        switch (messageTemplate) {
            // 비회원 주문완료(무통장 주문외)
            case NOMEMBER_ORDER_COMPLETE:
                templateArg.add(0, WmpMaskingUtils.maskingUserName(buyerNm));  // 고객명
                templateArg.add(1, prodName);   // 상품명
                templateArg.add(2, String.valueOf(purchase.getPurchaseNo()));   // 구매번호
                templateArg.add(3, EscrowStringUtils.phoneNumberHyphenAdd(cryptoService.decryptMobile(purchase.getBuyerPhone()), "N")); // 휴대폰번호
                break;

            // 무통장 주문완료
            case VBANK_ORDER:
            case VBANK_ORDER_TICKET:
                String bankNm = messageMailMapper.selectPaymentMethod(payment.getParentMethodCd().getName(), payment.getMethodCd()).getMethodNm();

                templateArg.add(0, WmpMaskingUtils.maskingUserName(buyerNm));  // 고객명
                templateArg.add(1, String.valueOf(purchase.getPurchaseNo())); // 구매번호
                templateArg.add(2, prodName);   // 상품명
                templateArg.add(3, getPriceFormat(paymentSeed.getPgAmount()) + "원");   // 입금액
                templateArg.add(4, bankNm);   // 은행명
                templateArg.add(5, payment.getVbankNo());   // 계좌번호
                templateArg.add(6, getDateFormat(payment.getVbankExpireDt()));   // 입금기한
                break;

            case VBANK_COMPLTE:
                templateArg.add(0, WmpMaskingUtils.maskingUserName(buyerNm));  // 고객명
                templateArg.add(1, String.valueOf(purchase.getPurchaseNo())); // 구매번호
                templateArg.add(2, prodName);   // 상품명
                templateArg.add(3, getPriceFormat(paymentSeed.getPgAmount()) + "원");   // 입금액
                break;

            case VBANK_EXPIRED:
                templateArg.add(0, WmpMaskingUtils.maskingUserName(buyerNm));  // 고객명
                templateArg.add(1, String.valueOf(purchase.getPurchaseNo())); // 구매번호
                templateArg.add(2, prodName);   // 상품명
                break;

            case GIFT_RECEIVE:
                Gift gift = paymentOrder.getGift();

                templateArg.add(0, buyerNm); // 고객명 (주문자)
                templateArg.add(1, gift.getReceiverNm()); // 받는 사람
                templateArg.add(2, prodName); // 상품명
                templateArg.add(3, frontMWebUrl + gift.getGiftReceivePagePath()); // 선물받기 URL
                templateArg.add(4, formatGiftReceiveLimitDt(gift.getReceiveLimitDtAsLocalDate())); // 선물받기 기한 날짜
                break;

            default: break;
        }

        return templateArg;
    }

    private String formatGiftReceiveLimitDt(LocalDate receiveLimitDt) {
        return receiveLimitDt.format(DateTimeFormatter.ofPattern(DateTimeUtils.SHORT_KOREAN_DATE))
            + " (" + receiveLimitDt.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN)
            + ")";
    }
}
