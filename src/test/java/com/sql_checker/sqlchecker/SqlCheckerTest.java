package com.sql_checker.sqlchecker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlFormatterTest {

    private SqlFormatter formatter;

    @BeforeEach
    void setUp() {
        formatter = new SqlFormatter();
    }

    @Test
    void testBasicSelect() {
        String input = "select * from users where id = 1";
        String result = formatter.format(input);
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    void testUppercaseKeywords() {
        String input = "select id from users where id = 1";
        String result = formatter.uppercaseKeywords(input);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    void testEmptyInput() {
        assertEquals("", formatter.format(""));
        assertEquals("", formatter.format("   "));
        assertEquals("", formatter.format(null));
    }

    @Test
    void testMultipleKeywords() {
        String input = "SELECT name, age FROM users WHERE age > 18 ORDER BY age DESC";
        String result = formatter.format(input);
        assertTrue(result.contains("ORDER BY"));
        assertTrue(result.contains("WHERE"));
    }
}

class SqlValidatorTest {

    private SqlValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SqlValidator();
    }

    @Test
    void testValidSelect() {
        var result = validator.validate("SELECT * FROM users WHERE id = 1");
        assertTrue(result.valid());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void testEmptyQuery() {
        var result = validator.validate("");
        assertFalse(result.valid());
        assertFalse(result.errors().isEmpty());
    }

    @Test
    void testUnbalancedParentheses() {
        var result = validator.validate("SELECT * FROM users WHERE id IN (1, 2, 3");
        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("parenthesis")));
    }

    @Test
    void testUnclosedString() {
        var result = validator.validate("SELECT * FROM users WHERE name = 'John");
        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("string literal")));
    }

    @Test
    void testHavingWithoutGroupBy() {
        var result = validator.validate("SELECT name FROM users HAVING count > 1");
        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("HAVING")));
    }

    @Test
    void testInvalidOperator() {
        var result = validator.validate("SELECT * FROM users WHERE id == 1");
        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("==")));
    }

    @Test
    void testValidInsert() {
        var result = validator.validate("INSERT INTO users (name, age) VALUES ('John', 25)");
        assertTrue(result.valid());
    }

    @Test
    void testUnknownStatement() {
        var result = validator.validate("MERGE INTO users");
        assertFalse(result.valid());
    }
}
