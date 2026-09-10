package org.leo.goanno.utils;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommentUtils {
    public static List<String> findComment(String code, int line) {
        String []lines = code.split("\n");
        int commentFuncLine = line;
        for (int index = line; index < lines.length; index ++) {
            String lineCode = lines[index];
            if (StringUtils.isBlank(lineCode)) {
                continue;
            }

            String lineCodeInfo = StringUtils.trim(lineCode);
            if (lineCodeInfo.startsWith("//") || lineCodeInfo.startsWith("*") || lineCodeInfo.startsWith("/*")) {
                continue;
            }

            commentFuncLine = index;
            break;
        }

        List<String > comments = new ArrayList<>();
        for (int index = commentFuncLine - 1; index >= 0; index --) {
            String lineCode = lines[index];
            if (StringUtils.isBlank(lineCode)) {
                continue;
            }

            String lineCodeInfo = StringUtils.trim(lineCode);
            if (!lineCodeInfo.startsWith("//") && !lineCodeInfo.startsWith("*") && !lineCodeInfo.startsWith("/*")) {
                break;
            }

            comments.add(lineCode);
        }

        // revert array
        Collections.reverse(comments);
        return comments;
    }

    public static String mergeComment(String current, List<String> lasts) {
        String []currents = StringUtils.split(current, "\n");
        if (null == currents || currents.length == 0) {
            return current;
        }

        List<String> comments = new ArrayList<>();
        for (String currentLine : currents) {
            // find first
            String matchLine = "";

            String lineCodeInfo = StringUtils.trim(currentLine);
            if (lineCodeInfo.equals("//") || lineCodeInfo.equals("*") || lineCodeInfo.equals("/*") || lineCodeInfo.equals("/**") || lineCodeInfo.equals("/")) {
                comments.add(currentLine);
                continue;
            }

            for (String last : lasts) {
                if (last.startsWith(currentLine)) {
                    matchLine = last;
                    break;
                }
            }

            if (StringUtils.isEmpty(matchLine)) {
                comments.add(currentLine);
                continue;
            }

            lasts.remove(matchLine);
            comments.add(matchLine);
        }

        // 用 JDK 原生 String.join 替代 commons-lang：平台 shim 中的 lang2 StringUtils 继承自 lang3，
        // join 重载会因 Collection 同时满足 Iterable 而产生编译歧义（issues: 平台 2026.2）
        return String.join("\n", comments);
    }
}
