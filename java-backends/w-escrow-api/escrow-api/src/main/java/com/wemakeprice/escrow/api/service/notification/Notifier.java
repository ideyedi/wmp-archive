package com.wemakeprice.escrow.api.service.notification;

import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;

public interface Notifier {

    void send(NotificationType notificationType, PaymentOrder paymentOrder, String sendTo, StringBuilder logInfoStr);
}
