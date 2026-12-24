package com.wemakeprice.escrow.common.dto.notification;

import lombok.Getter;

/**
 * 메일/메시지 발송 유형
 */
public enum NotificationType {

    ORDER("O"),
    VBANK_COMPLETE("VC"),
    VBANK_EXPIRED("VE")
    ;

    @Getter
    private final String code;

    NotificationType(String code) {
        this.code = code;
    }

    public static boolean isVBank(NotificationType notificationType) {
        return NotificationType.VBANK_COMPLETE.equals(notificationType)
            || NotificationType.VBANK_EXPIRED.equals(notificationType);
    }
}
