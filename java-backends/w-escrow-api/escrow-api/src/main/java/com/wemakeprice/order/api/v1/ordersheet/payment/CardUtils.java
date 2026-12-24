package com.wemakeprice.order.api.v1.ordersheet.payment;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
public class CardUtils {
    public static boolean checkOverseaCard(String methodCd){
        return "W910".equals(methodCd) || "W920".equals(methodCd) ||  "W930".equals(methodCd) || "W940".equals(methodCd);
    }
}
