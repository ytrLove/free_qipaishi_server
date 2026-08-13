package com.qipaishi.common;

import com.qipaishi.vo.BillPageVO;
import com.qipaishi.vo.CouponPageVO;
import com.qipaishi.vo.OrderPageVO;
import com.qipaishi.vo.PreOrderVO;
import com.qipaishi.vo.RenewVO;
import com.qipaishi.vo.SaveOrderVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class DateUtil {

    private DateUtil() {
    }

    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
    public static final DateTimeFormatter NORMAL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter NORMAL_MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter NORMAL_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("yyyy/M/d");
    public static final DateTimeFormatter SLASH_DATE_MINUTE = DateTimeFormatter.ofPattern("yyyy/M/d HH:mm");

    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DISPLAY, NORMAL, NORMAL_MINUTE, NORMAL_DATE, SLASH_DATE_MINUTE
    );

    public static LocalDateTime parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String t = text.trim();
        if (t.contains("/")) {
            t = t.replace("/", "-");
        }
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDateTime.parse(t, formatter);
            } catch (Exception ignored) {
            }
        }
        try {
            return LocalDate.parse(t, DateTimeFormatter.ofPattern("yyyy-M-d")).atStartOfDay();
        } catch (Exception e) {
            throw new BizException(400, "时间格式错误: " + text);
        }
    }

    public static String display(LocalDateTime time) {
        return time == null ? null : DISPLAY.format(time);
    }

    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        return java.time.Duration.between(start, end).toMinutes();
    }

    public static PreOrderVO normalize(PreOrderVO vo) {
        if (vo.getStartTime() != null && vo.getStartTime().contains("/")) {
            vo.setStartTime(vo.getStartTime().replace("/", "-"));
        }
        if (vo.getEndTime() != null && vo.getEndTime().contains("/")) {
            vo.setEndTime(vo.getEndTime().replace("/", "-"));
        }
        return vo;
    }

    public static SaveOrderVO normalize(SaveOrderVO vo) {
        if (vo.getStartTime() != null && vo.getStartTime().contains("/")) {
            vo.setStartTime(vo.getStartTime().replace("/", "-"));
        }
        if (vo.getEndTime() != null && vo.getEndTime().contains("/")) {
            vo.setEndTime(vo.getEndTime().replace("/", "-"));
        }
        return vo;
    }

    public static RenewVO normalize(RenewVO vo) {
        if (vo.getEndTime() != null && vo.getEndTime().contains("/")) {
            vo.setEndTime(vo.getEndTime().replace("/", "-"));
        }
        return vo;
    }

    public static OrderPageVO normalize(OrderPageVO vo) {
        return vo;
    }

    public static CouponPageVO normalize(CouponPageVO vo) {
        if (vo.getStartTime() != null && vo.getStartTime().contains("/")) {
            vo.setStartTime(vo.getStartTime().replace("/", "-"));
        }
        if (vo.getEndTime() != null && vo.getEndTime().contains("/")) {
            vo.setEndTime(vo.getEndTime().replace("/", "-"));
        }
        return vo;
    }

    public static BillPageVO normalize(BillPageVO vo) {
        if (vo.getStartTime() != null && vo.getStartTime().contains("/")) {
            vo.setStartTime(vo.getStartTime().replace("/", "-"));
        }
        if (vo.getEndTime() != null && vo.getEndTime().contains("/")) {
            vo.setEndTime(vo.getEndTime().replace("/", "-"));
        }
        return vo;
    }

    public static List<Integer> toIntList(String csv) {
        List<Integer> result = new ArrayList<>();
        if (csv == null || csv.isBlank()) {
            return result;
        }
        for (String part : csv.split(",")) {
            try {
                result.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public static boolean timeInSlot(LocalTime time, String slot) {
        List<Integer> hours = toIntList(slot);
        return hours.isEmpty() || hours.contains(time.getHour());
    }
}
