package com.sql_checker.sqlchecker;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlFormatter {

    private static final List<String> MAIN_KEYWORDS = Arrays.asList(
            "SELECT", "FROM", "WHERE", "JOIN", "LEFT JOIN", "RIGHT JOIN",
            "INNER JOIN", "OUTER JOIN", "FULL JOIN", "CROSS JOIN",
            "ON", "GROUP BY", "ORDER BY", "HAVING", "LIMIT", "OFFSET",
            "INSERT INTO", "VALUES", "UPDATE", "SET", "DELETE FROM",
            "CREATE TABLE", "DROP TABLE", "ALTER TABLE", "UNION", "UNION ALL",
            "EXCEPT", "INTERSECT", "WITH"
    );

    private static final List<String> INLINE_KEYWORDS = Arrays.asList(
            "AND", "OR", "NOT", "IN", "EXISTS", "BETWEEN", "LIKE", "IS NULL",
            "IS NOT NULL", "AS", "DISTINCT", "ALL", "CASE", "WHEN", "THEN",
            "ELSE", "END", "ASC", "DESC", "NULL", "TRUE", "FALSE"
    );

    public String format(String sql) {
        if (sql == null || sql.isBlank()) return "";

        sql = sql.trim();
        sql = normalizeWhitespace(sql);
        sql = breakOnMainKeywords(sql);
        sql = indentSubClauses(sql);

        return sql.trim();
    }

    private String normalizeWhitespace(String sql) {
        // Preserve string literals, collapse whitespace elsewhere
        StringBuilder result = new StringBuilder();
        boolean inString = false;
        char stringChar = 0;

        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (!inString && (c == '\'' || c == '"')) {
                inString = true;
                stringChar = c;
                result.append(c);
            } else if (inString && c == stringChar) {
                inString = false;
                result.append(c);
            } else if (!inString && Character.isWhitespace(c)) {
                if (result.length() > 0 && result.charAt(result.length() - 1) != ' ') {
                    result.append(' ');
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String breakOnMainKeywords(String sql) {
        // Sort by length descending to match longer keywords first
        List<String> sorted = MAIN_KEYWORDS.stream()
                .sorted((a, b) -> b.length() - a.length())
                .toList();

        for (String keyword : sorted) {
            String regex = "(?i)\\b" + Pattern.quote(keyword) + "\\b";
            sql = sql.replaceAll(regex, "\n" + keyword.toUpperCase());
        }
        return sql;
    }

    private String indentSubClauses(String sql) {
        String[] lines = sql.split("\n");
        StringBuilder result = new StringBuilder();

        for (String rawLine : lines) {
            final String line = rawLine.trim();
            if (line.isEmpty()) continue;

            boolean isMainKeyword = MAIN_KEYWORDS.stream()
                    .anyMatch(kw -> line.toUpperCase().startsWith(kw));

            if (isMainKeyword) {
                result.append(line).append("\n");
            } else {
                result.append("    ").append(line).append("\n");
            }
        }
        return result.toString();
    }

    public String uppercaseKeywords(String sql) {
        for (String kw : MAIN_KEYWORDS) {
            sql = sql.replaceAll("(?i)\\b" + Pattern.quote(kw) + "\\b", kw.toUpperCase());
        }
        for (String kw : INLINE_KEYWORDS) {
            sql = sql.replaceAll("(?i)\\b" + Pattern.quote(kw) + "\\b", kw.toUpperCase());
        }
        return sql;
    }
}
