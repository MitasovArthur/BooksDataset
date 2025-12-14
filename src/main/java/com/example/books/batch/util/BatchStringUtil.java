package com.example.books.batch.util;

public class BatchStringUtil {
    public static String clean(String input) {
        if (input == null) return "";

        String res = input.trim();

        if (res.startsWith("\"") && res.endsWith("\"") && res.length() >= 2) {
            res = res.substring(1, res.length() - 1);
        }

        res = res.replace("\\\"", "\"");

        res = res.replace("\"", "");

        res =
                res.replace("&amp;", "&")
                        .replace("&quot;", "'")
                        .replace("&lt;", "<")
                        .replace("&gt;", ">");

        return res.trim();
    }
}
