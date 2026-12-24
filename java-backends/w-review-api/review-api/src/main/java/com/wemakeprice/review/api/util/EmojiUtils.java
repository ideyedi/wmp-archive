package com.wemakeprice.review.api.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by kihoonkim on 2016. 9. 2..
 */
public class EmojiUtils {

    private EmojiUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    // 4byte 이상의 utf8 문자열 삭제.
    public static String remove(String input) {
        return getRemoveString(input, "");
    }

    // 4byte 이상의 utf8 문자열 지정 문자로 변경.
    public static String replace(String input, String replaceStr) {
        return getRemoveString(input, replaceStr);
    }

    private static String getRemoveString(String input, String replaceStr) {
        Pattern emoticons = Pattern.compile("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+");
        Matcher emoticonsMatcher = emoticons.matcher(input);
        return emoticonsMatcher.replaceAll(replaceStr);
    }

    public static boolean isContainEmoji(String emoji) {
        Pattern rex = Pattern.compile("[\\x{10000}-\\x{10ffff}\ud800-\udfff]");
        Matcher rexMatcher = rex.matcher(emoji);
        return rexMatcher.find();
    }
}
