package com.wemakeprice.escrow.api.service.notification;

import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MessageMailDto {

    private NotificationType type;
    private long purchaseNo;
    private PaymentOrder paymentOrder;

    @Builder.Default
    private boolean isSendMessage = true;
    @Builder.Default
    private boolean isSendMail = true;
    private String mailTo;

}
