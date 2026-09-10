package org.leo.goanno.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 字符串工具类（JDK 原生实现）。
 *
 * <p>本类用于替代 commons-lang 2.x 的 {@code org.apache.commons.lang.StringUtils}。
 * GoLand 2026.2 起，平台把 commons-lang 2.x 隔离进 {@code visibility="internal"} 的
 * content module（intellij.platform.util.commonsLangV2Shim），第三方插件依赖它随时可能失效，
 * 因此这里按 commons-lang 2.6 的原始语义重新实现项目实际用到的那些方法。
 *
 * <p>所有方法均为 null 安全，语义与 commons-lang 2.6 保持一致（尤其是 substring 的越界处理：
 * start &gt; end 时返回空串而不是抛异常）。
 */
public final class StringUtils {

    private StringUtils() {
        // 工具类不允许实例化
    }

    /**
     * 判断字符串是否为 null、空串或仅由空白字符组成。
     *
     * @param value 待判断字符串
     * @return 空白则返回 true
     */
    public static boolean isBlank(String value) {
        if (null == value || value.isEmpty()) {
            return true;
        }

        for (int index = 0; index < value.length(); index++) {
            if (!Character.isWhitespace(value.charAt(index))) {
                return false;
            }
        }

        return true;
    }

    /**
     * 判断字符串是否为 null 或空串（不校验空白字符）。
     *
     * @param value 待判断字符串
     * @return null 或长度为 0 时返回 true
     */
    public static boolean isEmpty(String value) {
        return null == value || value.isEmpty();
    }

    /**
     * 去除首尾空白字符，null 原样返回。
     *
     * @param value 待处理字符串
     * @return 去空白后的字符串，入参为 null 时返回 null
     */
    public static String trim(String value) {
        return null == value ? null : value.trim();
    }

    /**
     * 去除首尾空白字符，null 转为空串。
     *
     * @param value 待处理字符串
     * @return 去空白后的字符串，入参为 null 时返回空串
     */
    public static String trimToEmpty(String value) {
        return null == value ? "" : value.trim();
    }

    /**
     * null 安全的字符串相等判断。
     *
     * @param left  左侧字符串
     * @param right 右侧字符串
     * @return 同为 null 或内容相等时返回 true
     */
    public static boolean equals(String left, String right) {
        return null == left ? null == right : left.equals(right);
    }

    /**
     * 截取字符串的 [start, end) 区间，语义与 commons-lang 2.6 一致。
     *
     * <p>负数下标表示从末尾开始计算；end 超过长度时截断到末尾；
     * start &gt; end 时返回空串（而非抛出异常）。
     *
     * @param value 源字符串
     * @param start 起始下标（可负）
     * @param end   结束下标（可负）
     * @return 截取结果，入参为 null 时返回 null
     */
    public static String substring(String value, int start, int end) {
        if (null == value) {
            return null;
        }

        int length = value.length();
        int from = start < 0 ? length + start : start;
        int to = end < 0 ? length + end : end;

        if (to > length) {
            to = length;
        }

        if (from > to) {
            return "";
        }

        if (from < 0) {
            from = 0;
        }

        if (to < 0) {
            to = 0;
        }

        return value.substring(from, to);
    }

    /**
     * 从 start 截取到字符串末尾，语义与 commons-lang 2.6 一致。
     *
     * @param value 源字符串
     * @param start 起始下标（可负，表示从末尾计算）
     * @return 截取结果，入参为 null 时返回 null
     */
    public static String substring(String value, int start) {
        if (null == value) {
            return null;
        }

        int length = value.length();
        int from = start < 0 ? length + start : start;

        if (from < 0) {
            from = 0;
        }

        if (from > length) {
            return "";
        }

        return value.substring(from);
    }

    /**
     * 截取 open 与 close 之间第一次出现的子串。
     *
     * @param value 源字符串
     * @param open  起始标记
     * @param close 结束标记
     * @return 标记之间的内容，任一参数为 null/空串或未匹配时返回 null
     */
    public static String substringBetween(String value, String open, String close) {
        if (null == value || null == open || null == close || open.isEmpty() || close.isEmpty()) {
            return null;
        }

        int start = value.indexOf(open);
        if (start < 0) {
            return null;
        }

        int end = value.indexOf(close, start + open.length());
        if (end < 0) {
            return null;
        }

        return value.substring(start + open.length(), end);
    }

    /**
     * 按分隔字符集切分字符串，丢弃空片段（语义与 commons-lang 2.6 的 split 一致）。
     *
     * @param value          源字符串
     * @param separatorChars 分隔字符集合，为空时按空白字符切分
     * @return 切分结果，入参为 null 时返回 null
     */
    public static String[] split(String value, String separatorChars) {
        if (null == value) {
            return null;
        }

        if (value.isEmpty()) {
            return new String[0];
        }

        List<String> segments = new ArrayList<>();
        int start = 0;
        int index = 0;
        boolean matched = false;

        while (index < value.length()) {
            char current = value.charAt(index);
            boolean isSeparator = null == separatorChars
                    ? Character.isWhitespace(current)
                    : separatorChars.indexOf(current) >= 0;

            if (isSeparator) {
                if (matched) {
                    segments.add(value.substring(start, index));
                    matched = false;
                }

                start = index + 1;
            } else {
                matched = true;
            }

            index++;
        }

        if (matched) {
            segments.add(value.substring(start, index));
        }

        return segments.toArray(new String[0]);
    }
}
