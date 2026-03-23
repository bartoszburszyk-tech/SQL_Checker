# SQL Formatter & Validator

A desktop application built with **JavaFX** for formatting and validating SQL queries. Features a clean dark-themed interface with split-panel editor, real-time diagnostics, and file export.

![Java](https://img.shields.io/badge/Java-25-orange.svg)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue.svg)
![Maven](https://img.shields.io/badge/Maven-3.9-red.svg)
![License](https://img.shields.io/badge/license-MIT-lightgrey.svg)

---

## Features

- **Format SQL** — automatically indents and uppercases SQL keywords
- **Validate SQL** — detects syntax errors:
  - Unbalanced parentheses
  - Unclosed string literals
  - Wrong clause order (WHERE before FROM, ORDER BY before GROUP BY)
  - HAVING without GROUP BY
  - Invalid operators (`==` instead of `=`)
  - Unknown statement types
- **Save to file** — exports formatted SQL as `.sql` file
- **Copy to clipboard** — one-click copy of formatted output
- **Dark theme** — GitHub-inspired dark UI
- **JUnit 5 tests** — unit tests for formatter and validator logic

---

## Project Structure

```
SQLchecker/
├── src/
│   ├── main/
│   │   ├── java/com/sql_checker/sqlchecker/
│   │   │   ├── MainApplication.java      # JavaFX entry point
│   │   │   ├── MainController.java       # UI controller
│   │   │   ├── SqlFormatter.java         # Formatting logic
│   │   │   ├── SqlValidator.java         # Validation logic
│   │   │   └── Launcher.java             # Launcher wrapper
│   │   └── resources/com/sql_checker/sqlchecker/
│   │       ├── main-view.fxml            # UI layout
│   │       └── dark-theme.css            # Dark theme stylesheet
│   └── test/
│       └── java/com/sql_checker/sqlchecker/
│           └── SqlCheckerTest.java       # JUnit 5 tests
└── pom.xml
```

---

## Requirements

- Java 17+
- Maven 3.9+

**Fedora/RHEL:**
```bash
sudo dnf install -y java-latest-openjdk maven
```

**Ubuntu/Debian:**
```bash
sudo apt install -y openjdk-17-jdk maven
```

---

## Build & Run

```bash
git clone https://github.com/YOUR_USERNAME/sql-formatter.git
cd sql-formatter/SQLchecker
mvn clean javafx:run
```

---

## Run Tests

```bash
mvn test
```

Expected output:
```
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## Usage

1. Paste your SQL query into the **INPUT** panel on the left
2. Click **Format SQL** to format and uppercase keywords
3. Click **Validate SQL** to check for syntax errors
4. View results in the **OUTPUT** panel and diagnostics in **DIAGNOSTICS**
5. Click **Save to file** to export as `.sql` file

### Example input:
```sql
select u.id,u.name,o.total from users u inner join orders o on u.id=o.user_id where o.total>100 and u.status='active' group by u.id order by o.total desc
```

### Example output:
```sql
SELECT u.id, u.name, o.total
FROM users u
INNER JOIN orders o
ON u.id = o.user_id
WHERE o.total > 100
    AND u.status = 'active'
GROUP BY u.id
ORDER BY o.total DESC
```

---

## Technologies

- **Java 25** — core language
- **JavaFX 21** — desktop UI framework
- **FXML** — declarative UI layout
- **CSS** — custom dark theme styling
- **Maven** — build and dependency management
- **JUnit 5** — unit testing

---

## Author

Bartosz Burszyk — [burszyk.bartosz@gmail.com](mailto:burszyk.bartosz@gmail.com)
