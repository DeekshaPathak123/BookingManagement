package com.example.booking.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimezoneUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static LocalDateTime convertToTimezone(Instant instant, String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(instant, zoneId);
            return zonedDateTime.toLocalDateTime();
        } catch (Exception e) {
            // Fallback to UTC
            return LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        }
    }

    public static String formatDateInTimezone(Instant instant, String timezone) {
        LocalDateTime dateTime = convertToTimezone(instant, timezone);
        return dateTime.format(FORMATTER);
    }

    public static Instant convertFromTimezone(LocalDateTime localDateTime, String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZonedDateTime zonedDateTime = ZonedDateTime.of(localDateTime, zoneId);
            return zonedDateTime.toInstant();
        } catch (Exception e) {
            // Fallback to UTC
            return localDateTime.atZone(ZoneId.of("UTC")).toInstant();
        }
    }

    public static boolean isValidTimezone(String timezone) {
        try {
            ZoneId.of(timezone);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
