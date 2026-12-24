package com.wemakeprice.review.api.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.CharEncoding;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.web.util.UriUtils;

@Slf4j
public class WmpUriUtils {

    private WmpUriUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    public static String decode(String uri) {
        String result = "";
        try {
            result = UriUtils.decode(uri, CharEncoding.UTF_8);
        } catch (Exception e) {
            log.warn("decode Exception! errorStackTrace:{}", ExceptionUtils.getStackTrace(e));
            throw new RuntimeException("decode Exception!", e);
        }
        return result;
    }

    public static String encode(String uri) {
        String result = "";
        try {
            result = UriUtils.encode(uri, CharEncoding.UTF_8);
        } catch (Exception e) {
            log.warn("encode Exception! errorStackTrace:{}", ExceptionUtils.getStackTrace(e));
            throw new RuntimeException("encode Exception!", e);
        }
        return result;
    }
}
