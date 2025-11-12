package com.finance.infra.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;

public class DateUtil {
    /**
     * Получает начало текущего месяца
     * @return LocalDateTime первого дня текущего месяца в 00:00:00
     */
    public static LocalDateTime getStartOfCurrentMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.with(TemporalAdjusters.firstDayOfMonth());
        return firstDay.atStartOfDay();
    }

    /**
     * Получает конец текущего месяца
     * @return LocalDateTime последнего дня текущего месяца в 23:59:59
     */
    public static LocalDateTime getEndOfCurrentMonth() {
        LocalDate today = LocalDate.now();
        LocalDate lastDay = today.with(TemporalAdjusters.lastDayOfMonth());
        return lastDay.atTime(23, 59, 59);
    }

    /**
     * Получает начало дня
     * @param date дата
     * @return LocalDateTime с временем 00:00:00
     */
    public static LocalDateTime getStartOfDay(LocalDate date) {
        return date.atStartOfDay();
    }

    /**
     * Получает конец дня
     * @param date дата
     * @return LocalDateTime с временем 23:59:59
     */
    public static LocalDateTime getEndOfDay(LocalDate date) {
        return date.atTime(23, 59, 59);
    }

    /**
     * Получает начало указанного месяца и года 
     * @param year год
     * @param month месяц (1-12)
     * @return LocalDateTime первого дня месяца
     */
    public static LocalDateTime getStartOfMonth(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        return ym.atDay(1).atStartOfDay();
    }

    /**
     * Получает конец укзанного месяца и года
     * @param year год
     * @param month месяц
     * @return LocalDateTime последнего месяца
     */
    public static LocalDateTime getEndOfMonth(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate lastDay = ym.atEndOfMonth();
        return lastDay.atTime(23, 59, 59);
    }

    /**
     * Преобразует LocalDateTime в строку (DD.MM.YYYY HH:mm:ss)
     * @param dateTime дата и время
     * @return отформатированная строка
     */
    public static String format(LocalDateTime dateTime) {
        return String.format("%02d.%02d.%04d %02d:%02d:%02d",
            dateTime.getDayOfMonth(),
            dateTime.getMonthValue(),
            dateTime.getYear(),
            dateTime.getHour(),
            dateTime.getMinute(),
            dateTime.getSecond());
    }
}
