package com.wemakeprice.review.api.util;

import com.wemakeprice.green.util.WmpMaskingUtils;
import com.wemakeprice.review.dto.model.OptionInfo;

import org.apache.commons.lang3.StringUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;

public class ReviewStringUtils {

    private ReviewStringUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * 옵션명 내에서 특수문자를 치환한다.
     * 치환 대상 ^ --> |
     *
     * @param optTitle
     * @return
     */
    public static String getReplaceOptTitle(String optTitle) {
        return optTitle.replace("^", "|");
    }

    /**
     * 이메일 형식의 아이디를 마스킹 처리한다.
     *
     * @param userId
     * @return
     */
    public static String getMaskingUserId(String userId) {
        return WmpMaskingUtils.cutEmailDomain(userId);
    }

    /**
     * 선택형 옵션 및 텍스트형 옵션을 하나의 문자열로 조합.
     *
     * @param optionInfo
     * @param isIncludeTextOption 문자열 조합시 텍스트형 옵션 타이틀을 포함할지 여부.
     * @return
     */
    public static String getFlattenOptionTitle(OptionInfo optionInfo, boolean isIncludeTextOption) {
        String pipeLine = " | ";
        String colon = " : ";
        List<String> arr = new LinkedList<>();
        if (StringUtils.isNotEmpty(optionInfo.getSopt1Val())) {
            arr.add(optionInfo.getSopt1Val());
        }
        if (StringUtils.isNotEmpty(optionInfo.getSopt2Val())) {
            arr.add(optionInfo.getSopt2Val());
        }

        // 텍스트 옵션을 포함하는 경우.
        if (isIncludeTextOption) {
            if (StringUtils.isNotEmpty(optionInfo.getTopt1Title())) {
                arr.add(optionInfo.getTopt1Title() + colon + optionInfo.getTopt1Val());
            }
            if (StringUtils.isNotEmpty(optionInfo.getTopt2Title())) {
                arr.add(optionInfo.getTopt2Title() + colon + optionInfo.getTopt2Val());
            }
        }

        return String.join(pipeLine, arr);
    }

    /**
     * 문자열을 받아서 1~5 글자의 패턴에 대해 반복이 감지되면 true 반환.
     * 구매후기 내용을 무의미하게 반복단어를 입력하는 경우를 방지하기 위함.
     *
     * @param content
     * @return
     */
    public static boolean doubleCheck(String content) {
        for (int i = 1; i <= 5; i++) {
            String tt = content.substring(0, i);
            if (ReviewStringUtils.dupl(content, tt)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 문자열 뒤집기
     *
     * @param content
     * @return
     */
    public static String reverse(String content) {
        StringBuilder stb = new StringBuilder(content);
        return stb.reverse().toString();
    }

    /**
     * 컨텐츠와 검출 대상 문자열을 받아서, 검출 대상 문자열이 5회 반복되는지 확인.
     * 검출 대상 문자열이 5회 이상 반복이면 true 를 반환.
     *
     * @param content
     * @param dupl
     * @return
     */
    public static boolean dupl(String content, String dupl) {
        for (int i = 0; i < 5; i++) {
            if (content.indexOf(dupl) == 0) {
                content = content.replaceFirst(Pattern.quote(dupl), "");
            } else {
                return false;
            }
        }
        return true;
    }
}
