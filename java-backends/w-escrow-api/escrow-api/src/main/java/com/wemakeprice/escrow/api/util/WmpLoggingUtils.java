package com.wemakeprice.escrow.api.util;

import net.logstash.logback.marker.LogstashMarker;
import net.logstash.logback.marker.Markers;

public class WmpLoggingUtils {
    private static final String PREFIX = "escrow-api";


    /**
     * 정적 유틸 클래스. 인스턴스 생성 및 상속 불가.<p>
     * 하지만 prefix를 설정하기 위해 Bean으로는 등록 된다.
     */
    private WmpLoggingUtils() {
    }

    /**
     * Object의 Member변수들을 Field로 추가.<p>
     * getter가 있는 멤버만 필드로 변환된다.
     *
     * @see Markers#appendFields(Object)
     */
    public static LogstashMarker addFields(Object object) {
        /**
         * prefix를 추가하기 위해 기존의 Markers.appendEntries(Map) 대신 Markers.append(String, Object)}를 사용.
         */
        return Markers.append(PREFIX, object);
    }

    /**
     * 지정한 FieldName에 Object값을 갖는 Field 추가.
     *
     * @see Markers#append(String, Object)
     */
    public static LogstashMarker addField(String fieldName, Object object) {
        return Markers.append(addPrefix(fieldName), object);
    }

    /**
     * 필드명 앞에 prefix 추가.
     */
    private static String addPrefix(String fieldName) {
        return String.join(".", PREFIX, fieldName);
    }

}