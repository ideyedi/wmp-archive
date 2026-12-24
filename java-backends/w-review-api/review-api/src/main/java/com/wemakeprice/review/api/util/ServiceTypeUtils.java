package com.wemakeprice.review.api.util;

public class ServiceTypeUtils {

    private ServiceTypeUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * front-web 에서 넘어오는 header 의 wmp-user-agent-type 을 가지고 판단한다.
     * hidden price 종료로 무조건 위메프(1) 리턴
     */
    public static Integer getServiceCodeFromUserAgent(String agentInfo) {
        return 1;
    }
}
