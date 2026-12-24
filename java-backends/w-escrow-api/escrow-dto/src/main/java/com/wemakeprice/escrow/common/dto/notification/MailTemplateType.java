package com.wemakeprice.escrow.common.dto.notification;

import lombok.Getter;

public enum MailTemplateType implements TemplateType {

    // 비회원
    NOMEMBER_ORDER_COMPLETE("ORDER_COMPLETED_BE_00035_MAIL"),                   // 비회원 주문완료(무통장외 결제 완료된 경우)
    NOMEMBER_VBANK_ORDER("ORDER_DPAYMENT_BE_00031_MAIL"),                       // 비회원 무통장 주문시 입금 요청
    NOMEMBER_VBANK_COMPLETE("ORDER_COMPLETED_OK_BE_00033_MAIL"),                // 비회원 무통장 입금완료
    NOMEMBER_VBANK_EXPIRED("ORDER_CANCEL_BE_00037_MAIL"),                       // 무통장 입금만료

    // 회원
    MEMBER_ORDER_COMPLETE("ORDER_COMPLETED_00034_MAIL"),                        // 회원 주문완료(무통장외 결제완료된 경우)
    MEMBER_ORDER_COMPLETE_TICKET("ORDER_COMPLETED_ETICKET_00039_MAIL"),         // 회원 티켓 주문완료(무통장외 결제완료된 경우)
    MEMBER_VBANK_ORDER("ORDER_DPAYMENT_00040_MAIL"),                            // 회원 무통장 주문시 입금 요청
    MEMBER_VBANK_COMPLETE("ORDER_COMPLETED_OK_00032_MAIL"),                     // 회원 무통장 입금완료
    MEMBER_VBANK_COMPLETE_TICKET("ORDER_COMPLETED_ETICKET_VIRTUAL_00038_MAIL"), // 회원 티켓 무통장 입금완료
    MEMBER_VBANK_EXPIRED("ORDER_CANCEL_00036_MAIL"),                            // 무통장 입금만료

    // W-Style
    MEMBER_ORDER_COMPLETE_WSTYLE("WSTYLE_BASIC_ORDER_COMPLETE")                 // W-Style 회원 주문완료(무통장외 결제완료된 경우)
    ;

    @Getter
    private final String code;

    MailTemplateType(String code) {
        this.code = code;
    }

    public static MailTemplateType from(NotificationType notificationType, boolean isNoMember, boolean isVBank, boolean isTicketProd, boolean isWStyle) {
        if (isNoMember) {
            return fromNoMember(notificationType, isVBank);
        } else {
            return fromMember(notificationType, isVBank, isTicketProd, isWStyle);
        }
    }

    private static MailTemplateType fromNoMember(NotificationType notificationType, boolean isVBank) {
        switch (notificationType) {
            case ORDER:
                return isVBank ? NOMEMBER_VBANK_ORDER : NOMEMBER_ORDER_COMPLETE;

            case VBANK_COMPLETE:
                return NOMEMBER_VBANK_COMPLETE;

            case VBANK_EXPIRED:
                return NOMEMBER_VBANK_EXPIRED;

            default: break;
        }
        return null;
    }

    private static MailTemplateType fromMember(NotificationType notificationType, boolean isVBank, boolean isTicketProd, boolean isWStyle) {
        switch (notificationType) {
            case ORDER:
                if (isVBank) {
                    return MEMBER_VBANK_ORDER;
                } else if (isTicketProd) {
                    return MEMBER_ORDER_COMPLETE_TICKET;
                } else {
                    return isWStyle ? MEMBER_ORDER_COMPLETE_WSTYLE : MEMBER_ORDER_COMPLETE;
                }

            case VBANK_COMPLETE:
                return isTicketProd ? MEMBER_VBANK_COMPLETE_TICKET : MEMBER_VBANK_COMPLETE;

            case VBANK_EXPIRED:
                return MEMBER_VBANK_EXPIRED;

            default: break;
        }
        return null;
    }
}
