package com.wemakeprice.escrow.common.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;

/**
 * Created by hoons on 2017. 2. 2..
 */

public class DateTimeUtils extends org.joda.time.DateTimeUtils {

    private DateTimeUtils() {}

    public static boolean isBetween(DateTime from, DateTime to) {
        return from.isBeforeNow() && to.isAfterNow();
    }

    public static DateTime parseFormatedStrToDate(String formatStr, String dateStr) {
        return DateTimeFormat.forPattern(formatStr).parseDateTime(dateStr);
    }


    public static String parseDateStrToDateStr(String dateStr, String oldFormatStr, String newFormatStr) {
        LocalDateTime datetime = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(oldFormatStr));
        return datetime.format(DateTimeFormatter.ofPattern(newFormatStr));
    }

    /**
     * yyyyMMdd
     */
    public static final String SHORT_DIGIT_DATE = "yyyyMMdd";

    /**
     * yyyy-MM-dd
     */
    public static final String SHORT_DATE = "yyyy-MM-dd";

    /**
     * yyyy-MM-dd HH:mm:ss
     */
    public static final String LONG_DATE_TIME = "yyyy-MM-dd HH:mm:ss";


    /**
     * MM/DD HH:mm
     */
    public static final String SHOT_DATE_TIME3 = "yyyy.MM.dd HH:mm";

    /**
     * HH
     */
    public static final String HOUR_TIME = "HH";

    public static final String SHORT_KOREAN_DATE = "yyyy년 MM월 dd일";


    /**
     * 지정한 다양한 파싱 패턴을 이용하여 문자열로 표현되는 날짜를 파싱한다.
     *
     * @param str           파싱할 날짜(<tt>null</tt>이 아님)
     * @param parsePatterns 파싱하는데 사용하는 날짜 형식 패턴. <tt>null</tt>이 아님. {@link SimpleDateFormat}을 참고.
     * @return 파싱된 날짜
     * @throws IllegalArgumentException 문자열로 된 날짜 또는 패턴이 <tt>null</tt>인 경우
     * @throws ParseException           패턴이 적합하지 않은 경우
     */
    public static Date parseDate(String str, String... parsePatterns) {
        try {
            if (parsePatterns.length == 0) {
                return org.apache.commons.lang3.time.DateUtils.parseDate(str, SHORT_DIGIT_DATE);
            } else {
                return org.apache.commons.lang3.time.DateUtils.parseDate(str, parsePatterns);
            }
        } catch (ParseException e) {
            throw new DateParseException(str, e);
        }
    }

    /**
     * 날짜에 지정한 만큼의 일수를 추가한다. 원본 객체를 변경되지 않으며 반환값은 새로운 객체다.
     *
     * @param date   날짜(<tt>null</tt>이 아님)
     * @param amount 추가할 양(음수도 가능)
     * @return 일수를 추가한 새로운 날짜 객체
     * @throws IllegalArgumentException 날짜가 <tt>null</tt>인 경우
     */
    public static Date addDays(Date date, int amount) {
        return org.apache.commons.lang3.time.DateUtils.addDays(date, amount);
    }


    /**
     * 날짜에 지정한 만큼의 분을 추가한다. 원본 객체를 변경되지 않으며 반환값은 새로운 객체다.
     *
     * @param date   날짜(<tt>null</tt>이 아님)
     * @param amount 추가할 양(음수도 가능)
     * @return 분을 추가한 새로운 날짜 객체
     * @throws IllegalArgumentException 날짜가 <tt>null</tt>인 경우
     */
    public static Date addMinutes(Date date, int amount) {
        return org.apache.commons.lang3.time.DateUtils.addMinutes(date, amount);
    }

    /**
     * 지정한 날짜의 이전 일수를 뺀 날짜를 반환한다.
     *
     * @param date   기준 날짜
     * @param before 이전 일수
     * @return 지정한 날짜의 이전 일수를 뺀 날짜
     */
    public static Date before(Date date, int before) {
        return org.apache.commons.lang3.time.DateUtils.addDays(date, -before);
    }

    /**
     * 지정한 날짜의 다음 일수를 더한 날짜를 반환한다.
     *
     * @param date  기준 날짜
     * @param after 다음 일수
     * @return 지정한 날짜의 다음 일수를 뺀 날짜
     */
    public static Date after(Date date, int after) {
        return org.apache.commons.lang3.time.DateUtils.addDays(date, after);
    }

    /**
     * 지정한 날자를 패턴에 맞도록 문자열 날짜로 변환한다.
     *
     * @param date    날짜
     * @param pattern 패턴 (예; YYYYMMDD)
     * @return 문자열 날짜
     */
    public static String parseDate(Date date, String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.US);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return formatter.format(calendar.getTime());
    }

    /**
     * 두 날짜간의 날짜수를 반환한다. 이 메소드는 윤년이 적용하여 계산한다.
     * <pre>
     * long date = DateUtils.getDiffDays("20080501",DateUtils.getCurrentYyyymmdd())
     * </pre>
     *
     * @param startStr 시작 날짜
     * @param endStr   끝 날짜
     * @return 일수
     */
    public static long getDiffDays(String startStr, String endStr) {
        GregorianCalendar start = getGregorianCalendar(startStr);
        GregorianCalendar end = getGregorianCalendar(endStr);
        return getDiffDays(start.getTime(), end.getTime());
    }

    public static long getDiffDays(Date start, Date end) {
        return (end.getTime() - start.getTime()) / 86400000;
    }

    /**
     * 두 날짜간의 차이를 초수를 반환한다. 이 메소드는 윤년을 적용하여 계산한다.
     *
     * @param from 시작 날짜
     * @param to   끝 날짜
     * @return 초수
     */
    public static long getDiffSeconds(Date from, Date to) {
        return (to.getTime() - from.getTime()) / 1000;
    }

    /**
     * "yyyyMMdd" 문자열 형식의 날짜를 {@link Calendar} 형식으로 변환한다.
     * <pre>
     * Calendar cal = DateUtils.getGregorianCalendar(DateUtil.getCurrentYyyymmdd());
     * </pre>
     *
     * @param yyyymmdd 날짜
     * @return GregorianCalendar
     */
    public static GregorianCalendar getGregorianCalendar(String yyyymmdd) {
        int yyyy = Integer.parseInt(yyyymmdd.substring(0, 4));
        int mm = Integer.parseInt(yyyymmdd.substring(4, 6));
        int dd = Integer.parseInt(yyyymmdd.substring(6, 8));
        return new GregorianCalendar(yyyy, mm - 1, dd, 0, 0, 0);
    }

    /**
     * 현재 날짜를 "yyyyMM" 형태로 변환한다.
     * <pre>
     * String today = DateUtils.getCurrentYyyymm();
     * </pre>
     *
     * @return yyyyMM
     */
    public static String getCurrentYyyymm() {
        return getCurrentDateTime().substring(0, 6);
    }

    /**
     * 현재 날짜와 시각을 "yyyyMMddhhmmss" 형태로 변환한다.
     * <pre>
     * String today = DateUtils.getCurrentDateTime();
     * </pre>
     *
     * @return yyyyMMddhhmmss 형식의 문자열 날짜
     */
    public static String getCurrentDateTime() {
        Date today = new Date();
        Locale currentLocale = new Locale("KOREAN", "KOREA");
        String pattern = "yyyyMMddHHmmss";
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, currentLocale);
        return formatter.format(today);
    }

    public static Date getCurrentDate() {
        return new Date();
    }

    // 오늘 날짜
    public static String getToday() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 오늘 날짜 반환
     * YYYYMMdd 형식
     * @return
     */
    public static String getTodayBasicFormat() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }

    /**
     * String -> LocalDate 변환
     */
    public static LocalDate parseToLocalDate(String date, String pattern) {
        if (date.length() > pattern.length()) {
            return LocalDate.parse(date.substring(0, pattern.length()), DateTimeFormatter.ofPattern(pattern));
        } else {
            return LocalDate.parse(date, DateTimeFormatter.ofPattern(pattern));
        }
    }

    /**
     * LocalDate -> String 변환
     */
    public static String formatToString(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * LocalDate -> String 변환 yyyyMMdd 형태
     */
    public static String shortDigitDateFormatToString(LocalDate date) {
        return formatToString(date, SHORT_DIGIT_DATE);
    }

}
