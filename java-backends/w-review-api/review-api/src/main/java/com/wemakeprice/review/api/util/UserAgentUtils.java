package com.wemakeprice.review.api.util;

public class UserAgentUtils {

    private UserAgentUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * front-web 에서 넘어오는 header 의 wmp-user-agent-type 을 가지고 판단한다.
     * PC, MWEB, APP, UNKNOWN 4가지가 오는데 UNKNOWN 의 경우 PC 로 처리.
     */
    public static Integer getUserAgentCd(String agentInfo) {
        if ("PC".equals(agentInfo)) {
            return 1;
        } else if ("MWEB".equals(agentInfo)) {
            return 3;
        } else if ("APP".equals(agentInfo) || "HIDDEN".equals(agentInfo)) {
            return 2;
        }
        return 1;
    }
}
