package com.wemakeprice.escrow.common.util;

import com.wemakeprice.escrow.common.dto.response.Parameter;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by we on 2017- 2- 22.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EscrowStringUtils {

    /**
     * str값이 NULL일경우 ""로 치환해서 리턴
     */
    public static String NVL(String str) {
        return NVL(str, "");
    }

    /**
     * null일경우 지정된 문자를 리턴한다.
     */
    public static String NVL(String str, String rtnStr) {
        if (str == null || str.trim().equals("")) {
            return rtnStr;
        } else {
            return str;
        }
    }

    /**
     * Object 공백 check
     */
    @Deprecated
    public static boolean isEmpty(Object object) {
        return ObjectUtils.isEmpty(object);
    }

    /**
     * Object 빈값여부
     */
    @Deprecated
    public static boolean isNotEmpty(Object object) {
        return !ObjectUtils.isEmpty(object);
    }

    /**
     * String 공백 check
     * @deprecated Use org.apache.commons.lang3.StringUtils
     */
    @Deprecated
    public static boolean isEmpty(String str) {
        return StringUtils.isEmpty(str);
    }

    /**
     * String 빈값여부
     * @deprecated Use org.apache.commons.lang3.StringUtils
     */
    @Deprecated
    public static boolean isNotEmpty(String str) {
        return !StringUtils.isEmpty(str);
    }


    public static String phoneNumberHyphenAdd(String num, String mask) {

        if (StringUtils.isBlank(num)) {
            return "";
        }

        final String phoneNumRegExp = "(\\d{3})(\\d{3,4})(\\d{4})";
        final String maskedReplacement = "$1-****-$3";
        final String nonMaskedReplacement = "$1-$2-$3";

        String formatNum;
        num = num.replace("-", "");

        switch (num.length()) {
            case 11:
                if ("Y".equals(mask)) {
                    formatNum = num.replaceAll(phoneNumRegExp, maskedReplacement);
                } else {
                    formatNum = num.replaceAll(phoneNumRegExp, nonMaskedReplacement);
                }
                break;

            case 12:
                if ("Y".equals(mask)) {
                    formatNum = num.replaceAll("(\\d{4})(\\d{4})(\\d{4})", maskedReplacement);
                } else {
                    formatNum = num.replaceAll("(\\d{4})(\\d{4})(\\d{4})", nonMaskedReplacement);
                }
                break;

            case 8:
                formatNum = num.replaceAll("(\\d{4})(\\d{4})", "$1-$2");
                break;

            default:
                if (num.indexOf("02") == 0) {
                    if ("Y".equals(mask)) {
                        formatNum = num.replaceAll("(\\d{2})(\\d{3,4})(\\d{4})", maskedReplacement);
                    } else {
                        formatNum = num.replaceAll("(\\d{2})(\\d{3,4})(\\d{4})", nonMaskedReplacement);
                    }
                } else {
                    if ("Y".equals(mask)) {
                        formatNum = num.replaceAll(phoneNumRegExp, maskedReplacement);
                    } else {
                        formatNum = num.replaceAll(phoneNumRegExp, nonMaskedReplacement);
                    }
                }
                break;
        }

        return formatNum;
    }

    public static String makeQueryString(List<Parameter> params) {
        StringBuilder result = new StringBuilder("?");
        for (Parameter parameter : params) {
            result.append(parameter.getKey())
                .append("=")
                .append(parameter.getValue())
                .append("&");
        }
        return result.toString();
    }

    /**
     * 개행문자(\r\n) 빈 값으로 치환
     */
    public static String spaceEscape(String str) {
        if (StringUtils.isEmpty(str)) {
            return "";
        }
        return str.replaceAll("(\r\n|\r|\n|\n\r)", "");
    }

    public static String droppingMessage(String message, int maxLength) {
        if (StringUtils.isEmpty(message)) {
            return message;
        }
        return message.substring(0, Math.min(message.length(), maxLength));
    }
}
