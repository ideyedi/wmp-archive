package com.wemakeprice.order.util;

public class BooleanUtil {
    /**
     * "1","0","Y","N"으로 된 db값을 boolean으로 변환
     * @param code
     * @return
     */
    public static boolean convertFromDBCode(String code) {
        if ("1".equals(code)) {
            return true;
        }

        if ("Y".equals(code)) {
            return true;
        }

        if ("0".equals(code)) {
            return false;
        }

        if ("N".equals(code)) {
            return false;
        }
        return false;
    }
}