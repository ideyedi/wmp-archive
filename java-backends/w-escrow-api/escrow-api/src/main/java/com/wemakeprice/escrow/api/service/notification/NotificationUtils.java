package com.wemakeprice.escrow.api.service.notification;

import static com.wemakeprice.escrow.common.dto.notification.NotificationConstants.MESSAGE_PROD_NAME_LENGTH;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public class NotificationUtils {

    private NotificationUtils() {}

    public static String getProdName(PaymentOrder paymentOrder) {
        return getProdName(paymentOrder, false);
    }

    public static String getProdNameForMessage(PaymentOrder paymentOrder) {
        return getProdName(paymentOrder, true);
    }

    /**
     * 문자메시지 일경우 상품명 14자 제한
     */
    private static String getProdName(PaymentOrder paymentOrder, boolean isMessage) {

        List<Bundle> bundleList = paymentOrder.getBundleList();
        if (CollectionUtils.isEmpty(bundleList)) {
            return "";
        }

        List<OrderProd> orderProdList = bundleList.get(0).getOrderProdList();
        if (CollectionUtils.isEmpty(orderProdList)) {
            return "";
        }

        String prodName = orderProdList.get(0).getProdNm();

        // 상품명 최대길이체크 - 문자일경우에만 길경우 잘라서 리턴
        if (isMessage && StringUtils.hasText(prodName) && prodName.length() > MESSAGE_PROD_NAME_LENGTH) {
            prodName = prodName.substring(0, MESSAGE_PROD_NAME_LENGTH) + "...";
        }
        return prodName;
    }

    /**
     * 금액포맷 설정(ex.10,000)
     */
    public static String getPriceFormat(long price) {
        if (price > 0) {
            return String.format("%,8d%n", price).trim();
        }
        return "0";
    }

    /**
     * 날짜포맷
     */
    public static String getDateFormat(String date) {
        String retFormat = "yyyy.MM.dd HH:mm";
        return DateTimeUtils.parseDate(DateTimeUtils.parseDate(date, DateTimeUtils.LONG_DATE_TIME), retFormat);
    }

    /**
     * 휴대폰번호 체크
     */
    public static boolean isMobileNumberValidate(String mobile) {
        if (StringUtils.isEmpty(mobile)) {
            return false;
        }

        String mobilePattern = "^01(?:0|1|[6-9])(?:\\d{3}|\\d{4})\\d{4}";
        return Pattern.matches(mobilePattern, mobile);
    }

    /**
     * 총 상품건수
     */
    public static String getTotalProdCount(List<Bundle> bundleList) {

        int totalProdCount = 0;
        if (!CollectionUtils.isEmpty(bundleList)) {
            for (Bundle bundle : bundleList) {
                if (!CollectionUtils.isEmpty(bundle.getOrderProdList())) {
                    totalProdCount += bundle.getOrderProdList().size();
                }
            }
        }
        return "(총 상품 " + totalProdCount + "건)";
    }

    /**
     * 결제수단 조회
     */
    public static String getParentMethodName(PaymentOrder paymentOrder) {

        ParentMethodCd parentMethodCd = paymentOrder.getPayment().getParentMethodCd();
        if (!ParentMethodCd.FREE.equals(parentMethodCd)) {
            return parentMethodCd.getViewName();
        }

        // 결제금액 0원이면서 포인트결제금액이 존재할경우
        return paymentOrder.getPurchase().getPointPaymentPrice() > 0 ? "포인트 전액결제" : "-";
    }
}
