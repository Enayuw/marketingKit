package com.marketingkit.common.utils;

import com.marketingkit.common.constants.CommonConstants;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Date time utility class, provides common date time operation methods
 */
public class DateTimeUtil {
    public static final String UTC_8 = "Asia/Shanghai";

    public static LocalDateTime getUtc8Time(){
        return LocalDateTime.now(ZoneId.of(UTC_8));
    }

    /**
     * Get seconds from current time to next day midnight
     * 
     * @return remaining seconds
     */
    public static int getSecondsUntilNextDay() {
        LocalDateTime now = LocalDateTime.now();
        // Current milliseconds
        long currentMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        // Next day midnight milliseconds
        long tomorrowMillis = now.plusDays(1).toLocalDate().atStartOfDay()
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        // Convert to seconds and return
        return (int) (tomorrowMillis - currentMillis) / 1000;
    }

    public static String getNowTimeString(){
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(CommonConstants.DATE_TIME_FORMAT));
    }
    public static String getNowTimeString(LocalDateTime localDateTime){
        return localDateTime.format(DateTimeFormatter.ofPattern(CommonConstants.DATE_TIME_FORMAT));
    }

    public static Boolean isBefore(LocalDateTime localDateTime, String timeToCompare){
        LocalDateTime compare = LocalDateTime.parse(timeToCompare, DateTimeFormatter.ofPattern(CommonConstants.DATE_TIME_FORMAT));
        return localDateTime.isBefore(compare);
    }

    public static Boolean isBefore(LocalDateTime localDateTime, Date timeToCompare){
        LocalDateTime dateToCompare = LocalDateTime.ofInstant(timeToCompare.toInstant(), ZoneId.systemDefault());
        return localDateTime.isBefore(dateToCompare);
    }

    public static Boolean isBeforeMin(LocalDateTime localDateTime, Date timeToCompare, Integer min){
        LocalDateTime dateToCompare = LocalDateTime.ofInstant(timeToCompare.toInstant(), ZoneId.systemDefault());
        return localDateTime.isBefore(dateToCompare.plusMinutes(min));
    }
    
}
