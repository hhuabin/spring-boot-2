package com.springboot2.common.utils.date;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * @author hhuabin
 * @description
 * @date 2026-11-27 16:07
 */
public class DateUtils {

    /** 工具类，禁止实例化 */
    private DateUtils() {}

    /** 默认时区 */
    public static final ZoneId DEFAULT_ZONE_ID = ZoneId.of("Asia/Shanghai");

    /** 默认日期格式 */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 默认日期时间格式 */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 默认日期格式化器 */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    /** 默认日期时间格式化器 */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

    /************************ 日期 -> 字符串 ************************/

    /** 日期转字符串，使用默认格式 */
    public static String formatDate(LocalDate date) {
        return formatDate(date, DATE_FORMATTER);
    }

    /**
     * 日期转字符串，自定义格式
     *
     * @param date 日期
     * @param pattern 日期格式
     * @return 格式化后的字符串
     * @throws IllegalArgumentException 日期格式 pattern 不合法
     */
    public static String formatDate(LocalDate date, String pattern) {
        return formatDate(date, getFormatter(pattern, DATE_FORMATTER));
    }

    private static String formatDate(LocalDate date, DateTimeFormatter formatter) {
        return date == null ? "" : date.format(formatter);
    }

    /** 日期时间转字符串，使用默认格式 */
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DATE_TIME_FORMATTER);
    }

    /**
     * 日期时间转字符串，自定义格式
     *
     * @param dateTime 日期时间
     * @param pattern 日期时间格式
     * @return 格式化后的字符串
     * @throws IllegalArgumentException 日期格式 pattern 不合法
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        return formatDateTime(dateTime, getFormatter(pattern, DATE_TIME_FORMATTER));
    }

    private static String formatDateTime(LocalDateTime dateTime, DateTimeFormatter formatter) {
        return dateTime == null ? "" : dateTime.format(formatter);
    }


    /************************ 字符串 -> 日期 ************************/

    /**
     * 字符串转 LocalDate，使用默认格式
     *
     * @param text 日期字符串
     * @return LocalDate
     * @throws DateTimeParseException 日期字符串解析失败
     */
    public static LocalDate parseDate(String text) {
        return parseDate(text, DATE_FORMATTER);
    }

    /**
     * 字符串转 LocalDate，自定义格式
     *
     * @param text 日期字符串
     * @param pattern 日期格式
     * @return LocalDate
     * @throws IllegalArgumentException 日期格式 pattern 不合法
     * @throws DateTimeParseException 日期字符串解析失败
     */
    public static LocalDate parseDate(String text, String pattern) {
        return parseDate(text, getFormatter(pattern, DATE_FORMATTER));
    }

    private static LocalDate parseDate(String text, DateTimeFormatter formatter) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), formatter);
    }

    /**
     * 字符串转 LocalDateTime，使用默认格式
     *
     * @param text 日期时间字符串
     * @return LocalDateTime
     * @throws DateTimeParseException 日期时间字符串解析失败
     */
    public static LocalDateTime parseDateTime(String text) {
        return parseDateTime(text, DATE_TIME_FORMATTER);
    }

    /**
     * 字符串转 LocalDateTime，自定义格式
     *
     * @param text 日期时间字符串
     * @param pattern 日期时间格式
     * @return LocalDateTime
     * @throws IllegalArgumentException 日期格式 pattern 不合法
     * @throws DateTimeParseException 日期时间字符串解析失败
     */
    public static LocalDateTime parseDateTime(String text, String pattern) {
        return parseDateTime(text, getFormatter(pattern, DATE_TIME_FORMATTER));
    }

    private static LocalDateTime parseDateTime(String text, DateTimeFormatter formatter) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(text.trim(), formatter);
    }


    /************************ 日期 -> 时间戳 ************************/

    /** LocalDate 转毫秒时间戳，默认时区 */
    public static Long localDateToEpochMilli(LocalDate date) {
        return localDateToEpochMilli(date, DEFAULT_ZONE_ID);
    }

    /** LocalDate 转毫秒时间戳，指定时区 */
    public static Long localDateToEpochMilli(LocalDate date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        return date.atStartOfDay(getZoneId(zoneId))
                .toInstant()
                .toEpochMilli();
    }

    /** LocalDateTime 转毫秒时间戳，默认时区 */
    public static Long localDateTimeToEpochMilli(LocalDateTime dateTime) {
        return localDateTimeToEpochMilli(dateTime, DEFAULT_ZONE_ID);
    }

    /** LocalDateTime 转毫秒时间戳，指定时区 */
    public static Long localDateTimeToEpochMilli(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.atZone(getZoneId(zoneId))
                .toInstant()
                .toEpochMilli();
    }


    /************************ 时间戳 -> 日期 ************************/

    /** 毫秒时间戳转 LocalDate，默认时区 */
    public static LocalDate epochMilliToLocalDate(long epochMilli) {
        return epochMilliToLocalDate(epochMilli, DEFAULT_ZONE_ID);
    }

    /** 毫秒时间戳转 LocalDate，指定时区 */
    public static LocalDate epochMilliToLocalDate(long epochMilli, ZoneId zoneId) {
        return Instant.ofEpochMilli(epochMilli)
                .atZone(getZoneId(zoneId))
                .toLocalDate();
    }

    /** 毫秒时间戳转 LocalDateTime，默认时区 */
    public static LocalDateTime epochMilliToLocalDateTime(long epochMilli) {
        return epochMilliToLocalDateTime(epochMilli, DEFAULT_ZONE_ID);
    }

    /** 毫秒时间戳转 LocalDateTime，指定时区 */
    public static LocalDateTime epochMilliToLocalDateTime(long epochMilli, ZoneId zoneId) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), getZoneId(zoneId));
    }


    /************************ 私有辅助方法 ************************/

    /**
     * 获取格式化器
     *
     * pattern 不合法将会抛错
     */
    private static DateTimeFormatter getFormatter(
            String pattern,
            DateTimeFormatter defaultFormatter
    ) {
        if (pattern == null || pattern.trim().isEmpty()) {
            return defaultFormatter;
        }

        try {
            return DateTimeFormatter.ofPattern(pattern);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("日期格式 pattern 不合法：" + pattern, e);
        }
    }

    /** 获取时区 */
    private static ZoneId getZoneId(ZoneId zoneId) {
        return zoneId == null ? DEFAULT_ZONE_ID : zoneId;
    }

}
