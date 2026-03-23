package com.sql_checker.sqlchecker;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class SqlValidator {

    public record ValidationResult(boolean valid, List<String> errors) {
        public static ValidationResult ok() {
            return new ValidationResult(true, List.of());
        }
        public static ValidationResult fail(List<String> errors) {
            return new ValidationResult(false, errors);
        }
    }

    public ValidationResult validate(String sql) {
        if (sql == null || sql.isBlank()) {
            return ValidationResult.fail(List.of("SQL query is empty."));
        }

        List<String> errors = new ArrayList<>();
        String upper = sql.trim().toUpperCase();

        checkStatementType(upper, errors);
        checkParenthesesBalance(sql, errors);
        checkStringLiterals(sql, errors);
        checkSelectStructure(upper, errors);
        checkCommonMistakes(upper, errors);

        return errors.isEmpty() ? ValidationResult.ok() : ValidationResult.fail(errors);
    }

    private void checkStatementType(String upper, List<String> errors) {
        boolean startsWithKnown =
                upper.startsWith("SELECT") ||
                upper.startsWith("INSERT") ||
                upper.startsWith("UPDATE") ||
                upper.startsWith("DELETE") ||
                upper.startsWith("CREATE") ||
                upper.startsWith("DROP")   ||
                upper.startsWith("ALTER")  ||
                upper.startsWith("WITH");

        if (!startsWithKnown) {
            errors.add("Unknown statement type. Expected SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, ALTER or WITH.");
        }
    }

    private void checkParenthesesBalance(String sql, List<String> errors) {
        int depth = 0;
        boolean inString = false;
        char stringChar = 0;

        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (!inString && (c == '\'' || c == '"')) {
                inString = true; stringChar = c;
            } else if (inString && c == stringChar) {
                inString = false;
            } else if (!inString) {
                if (c == '(') depth++;
                else if (c == ')') depth--;
                if (depth < 0) {
                    errors.add("Unexpected closing parenthesis ')' at position " + i + ".");
                    return;
                }
            }
        }
        if (depth > 0) {
            errors.add("Unclosed parenthesis: " + depth + " opening '(' without matching ')'.");
        }
    }

    private void checkStringLiterals(String sql, List<String> errors) {
        long singles = sql.chars().filter(c -> c == '\'').count();
        if (singles % 2 != 0) {
            errors.add("Unclosed string literal: odd number of single quotes (').");
        }
    }

    private void checkSelectStructure(String upper, List<String> errors) {
        if (!upper.startsWith("SELECT")) return;

        if (!upper.contains("FROM")) {
            // SELECT without FROM is valid (e.g. SELECT 1+1) – skip
            return;
        }

        // WHERE before FROM is a mistake
        int wherePos = upper.indexOf("WHERE");
        int fromPos  = upper.indexOf("FROM");
        if (wherePos != -1 && wherePos < fromPos) {
            errors.add("WHERE clause appears before FROM – incorrect clause order.");
        }

        // GROUP BY without aggregate or SELECT *
        if (upper.contains("GROUP BY") && !upper.contains("COUNT(")
                && !upper.contains("SUM(") && !upper.contains("AVG(")
                && !upper.contains("MAX(") && !upper.contains("MIN(")
                && !upper.contains("SELECT *")) {
            errors.add("GROUP BY used without any aggregate function (COUNT, SUM, AVG, MAX, MIN). This may be intentional.");
        }

        // HAVING without GROUP BY
        if (upper.contains("HAVING") && !upper.contains("GROUP BY")) {
            errors.add("HAVING clause used without GROUP BY.");
        }

        // ORDER BY position check
        int orderPos  = upper.indexOf("ORDER BY");
        int groupPos  = upper.indexOf("GROUP BY");
        int havingPos = upper.indexOf("HAVING");
        if (orderPos != -1 && groupPos != -1 && orderPos < groupPos) {
            errors.add("ORDER BY appears before GROUP BY – incorrect clause order.");
        }
        if (orderPos != -1 && havingPos != -1 && orderPos < havingPos) {
            errors.add("ORDER BY appears before HAVING – incorrect clause order.");
        }
    }

    private void checkCommonMistakes(String upper, List<String> errors) {
        // Double FROM
        if (Pattern.compile("FROM.*\\bFROM\\b").matcher(upper).find()) {
            errors.add("Possible duplicate FROM keyword detected.");
        }

        // SELECT SELECT
        if (upper.contains("SELECT SELECT")) {
            errors.add("Duplicate SELECT keyword detected.");
        }

        // Missing space before/after operators – basic check
        if (upper.contains("==")) {
            errors.add("Invalid operator '==' detected. Use '=' for equality in SQL.");
        }
    }
}
