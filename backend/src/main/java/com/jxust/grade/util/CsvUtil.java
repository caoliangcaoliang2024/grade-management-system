package com.jxust.grade.util;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * CSV 导出工具（带 UTF-8 BOM，Excel 可直接打开）
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static void write(HttpServletResponse response, String filename, List<String> headers,
                             List<List<String>> rows) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);

        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println(String.join(",", headers.stream().map(CsvUtil::escape).toList()));
        for (List<String> row : rows) {
            writer.println(String.join(",", row.stream().map(CsvUtil::escape).toList()));
        }
        writer.flush();
    }

    private static String escape(String value) {
        String v = value == null ? "" : value;
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}