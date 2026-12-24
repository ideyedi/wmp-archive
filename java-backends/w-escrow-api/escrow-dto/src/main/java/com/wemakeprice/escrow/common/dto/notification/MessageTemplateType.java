package com.wemakeprice.escrow.common.dto.notification;

import lombok.Getter;

public enum MessageTemplateType implements TemplateType {

    NOMEMBER_ORDER_COMPLETE("DEAL_MESSAGE_00010_ALT"),  // 비회원 주문완료
    VBANK_ORDER("DEAL_MESSAGE_00011_ALT"),              // 무통장 입금 요청
    VBANK_COMPLTE("DEAL_MESSAGE_00012_ALT"),            // 무통장 입금 완료
    VBANK_EXPIRED("DEAL_MESSAGE_00013_ALT"),            // 무통장 입금기한 초과(22시~09시 전송불가)
    VBANK_ORDER_TICKET("TICKET_MESSAGE_00095_ALT"),     // 무통장 입금 요청: 티켓
    GIFT_RECEIVE("PRESENT_MESSAGE_00001_LMS")           // 선물하기 티켓 수령
    ;

    @Getter
    private final String code;

    MessageTemplateType(String code) {
        this.code = code;
    }

    public static MessageTemplateType from(NotificationType notificationType, boolean isNoMember, boolean isVBank, boolean isTicketProd) {
        switch (notificationType) {
            case ORDER:
                // 무통장 입금
                if (isVBank) {
                    return isTicketProd ? VBANK_ORDER_TICKET : VBANK_ORDER;
                } else if (isNoMember){ // 주문 완료 - 주문 완료 메시지는 비회원만 발송
                    return NOMEMBER_ORDER_COMPLETE;
                }
                break;

            case VBANK_COMPLETE:
                return VBANK_COMPLTE;

            case VBANK_EXPIRED:
                return VBANK_EXPIRED;

            default: break;
        }
        return null;
    }

    public static boolean isVBankOrder(MessageTemplateType messageTemplate) {
        return MessageTemplateType.VBANK_ORDER.equals(messageTemplate)
            || MessageTemplateType.VBANK_ORDER_TICKET.equals(messageTemplate);
    }

    public static boolean isVBankOrder(String code) {
        return MessageTemplateType.VBANK_ORDER.getCode().equals(code)
            || MessageTemplateType.VBANK_ORDER_TICKET.getCode().equals(code);
    }
}
