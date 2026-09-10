package org.leo.goanno.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期格式化工具类（JDK 原生实现）。
 *
 * <p>本类用于替代 commons-lang 2.x 的 {@code org.apache.commons.lang.time.DateFormatUtils}，
 * 避免依赖 GoLand 2026.2 中标记为 internal 的 commons-lang 兼容垫片。
 */
public final class DateFormatUtils {

    private DateFormatUtils() {
        // 工具类不允许实例化
    }

    /**
     * 按指定模式格式化日期。
     *
     * <p>SimpleDateFormat 本身不是线程安全的，因此每次调用都新建实例，
     * 保证在多线程（如多个 IDE 任务并发触发）下不会出现格式化结果错乱。
     *
     * @param date    待格式化日期
     * @param pattern SimpleDateFormat 模式串，例如 yyyy-MM-dd HH:mm:ss
     * @return 格式化后的字符串
     */
    public static String format(Date date, String pattern) {
        return new SimpleDateFormat(pattern).format(date);
    }
}
