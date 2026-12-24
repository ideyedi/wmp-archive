package com.wemakeprice.escrow.common.util;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import java.util.Calendar;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by escrow on 2017. 9. 5..
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderUtils {

    public static int getAge(String birth) {
        if (StringUtils.isEmpty(birth)) {
            return 999;
        }

        birth = birth.replace("-", "");
        int birthYear = Integer.parseInt(birth.substring(0, 4));
        int birthMonth = Integer.parseInt(birth.substring(4, 6));
        int birthDay = Integer.parseInt(birth.substring(6, 8));

        Calendar current = Calendar.getInstance();
        int currentYear = current.get(Calendar.YEAR);
        int currentMonth = current.get(Calendar.MONTH) + 1;
        int currentDay = current.get(Calendar.DAY_OF_MONTH);

        int age = currentYear - birthYear;
        // 생일 안 지난 경우 -1
        if (birthMonth * 100 + birthDay > currentMonth * 100 + currentDay)
            age--;

        return age;
    }

    /**
     * 가중치 별 랜덤함수
     */
    public static <E> E getWeightedRandom(Map<E, Double> weights, Random random) {
        E result = null;
        double bestValue = Double.MAX_VALUE;

        for (Entry<E, Double> entry : weights.entrySet()) {
            double value = -Math.log(random.nextDouble()) / entry.getValue();
            if (value < bestValue) {
                bestValue = value;
                result = entry.getKey();
            }
        }

        return result;
    }

    /**
     * 입력가능 문자에 대한 최소 / 최대 입력길이 체크
     * 정상일경우 true 반환
     */
    public static boolean isLengthCheck(String str, int minLength, int maxLength) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }

        int strLength = str.length();
        return minLength <= strLength && strLength <= maxLength;
    }

    /**
     * 입력가능 문자에 대한 패턴 확인
     * 정상일경우 true 리턴
     */
    public static boolean isPattern(String str, String... types) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }

        boolean result = true;
        if (!StringUtils.isBlank(str)) {
            StringBuilder regx = new StringBuilder("^[");
            if (types != null && types.length > 0) {
                for (String p : types) {
                    switch (p) {
                        case Constants.KOR:
                            regx.append(Constants.KOR_FORMAT);
                            break;
                        case Constants.ENG:
                            regx.append(Constants.ENG_FORMAT);
                            break;
                        case Constants.NUM:
                            regx.append(Constants.NUM_FORMAT);
                            break;
                        case Constants.SPC_1:
                            regx.append(Constants.SPC_1_FORMAT);
                            break;
                        case Constants.SPC_2:
                            regx.append(Constants.SPC_2_FORMAT);
                            break;
                        case Constants.SPC_3:
                            regx.append(Constants.SPC_3_FORMAT);
                            break;
                        default:
                            break;
                    }
                }
                regx.append("\\s]*$");
            }
            result = Pattern.matches(regx.toString(), str);
        }
        return result;
    }

    /**
     * [ESCROW-778] 배송지 상세주소 입력가능문자 체크 제거
     * 운영 중 이슈 발생 시, 입력불가문자를 추가할 예정
     *
     * @param str
     * @return {boolean} true: 에러검출(제한한 문자가 포함되어있음), false: 통과
     */
    public static boolean isLimitPattern(String str) {
        if (StringUtils.isNotEmpty(str) && StringUtils.isNotEmpty(Constants.LIMIT_SPC)) {
            return Pattern.matches(Constants.LIMIT_SPC_PATTERN, str);
        }
        return false;
    }

    /**
     * 위메프 앱 이름조회
     */
    @Deprecated
    public static String getWmpAppName() {
        String appName = WmpHeaders.getRequestHeader(WmpHeaderKey.WMP_APP_NAME);
        String appVersion = WmpHeaders.getRequestHeader(WmpHeaderKey.MOBILE_APP_VERSION);

        // Default WMP
        if (WmpAppName.WE_MAKE_PRICE.equalsIgnoreCase(appName) && EscrowStringUtils.isNotEmpty(appVersion)) {
            return WmpAppName.WE_MAKE_PRICE;
        } else {
            return "";
        }
    }

    /**
     * 위메프 앱 이름조회
     */
    public static String getWmpAppName(HttpServletRequest request) {
        String appName = request.getHeader(WmpHeaderKey.WMP_APP_NAME);
        String appVersion = request.getHeader(WmpHeaderKey.MOBILE_APP_VERSION);
        String userAgentType = request.getHeader(WmpHeaderKey.USER_AGENT_TYPE);
        if (UserAgentType.APP.name().equals(userAgentType) && WmpAppName.WE_MAKE_PRICE.equalsIgnoreCase(appName) && !ObjectUtils.isEmpty(appVersion)) {
            return WmpAppName.WE_MAKE_PRICE;
        } else {
            return "";
        }
    }

    /**
     * 제휴헤더 정보에서 제휴 코드 조회
     */
    public static Long getWmpAffiliateCd() {
        String affiliateHeaderStr = WmpHeaders.getRequestHeader(WmpHeaderKey.AFFILIATE_INFO);
        if (StringUtils.isEmpty(affiliateHeaderStr)) {
            return null;
        }

        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        return affiliateHeader != null ? affiliateHeader.getChannelId() : null;
    }
}
