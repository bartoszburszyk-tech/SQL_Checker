package com.sql_checker.sqlchecker;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import javafx.animation.FadeTransition;
import javafx.util.Duration;

public class MainController {

    @FXML private TextArea inputArea;
    @FXML private TextArea outputArea;
    @FXML private TextArea errorArea;
    @FXML private Label statusLabel;
    @FXML private Button formatButton;
    @FXML private Button validateButton;
    @FXML private Button saveButton;
    @FXML private Button clearButton;
    @FXML private Button copyButton;

    private final SqlFormatter formatter = new SqlFormatter();
    private final SqlValidator validator = new SqlValidator();

    @FXML
    public void initialize() {
        outputArea.setEditable(false);
        errorArea.setEditable(false);
        statusLabel.setText("Ready");
    }

    @FXML
    private void onFormat() {
        String sql = inputArea.getText();
        if (sql.isBlank()) {
            showError("Input is empty. Please enter a SQL query.");
            return;
        }
        String formatted = formatter.format(sql);
        formatted = formatter.uppercaseKeywords(formatted);
        outputArea.setText(formatted);
        errorArea.setText("Formatted successfully.");
        setStatus("Formatted", true);
    }

    @FXML
    private void onValidate() {
        String sql = inputArea.getText();
        if (sql.isBlank()) {
            showError("Input is empty. Please enter a SQL query.");
            return;
        }

        SqlValidator.ValidationResult result = validator.validate(sql);

        if (result.valid()) {
            errorArea.setText("No errors found. Query is syntactically valid.");
            setStatus("Valid SQL", true);
        } else {
            List<String> errors = result.errors();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < errors.size(); i++) {
                sb.append((i + 1)).append(". ").append(errors.get(i)).append("\n");
            }
            errorArea.setText(sb.toString().trim());
            setStatus("Invalid SQL – " + errors.size() + " error(s)", false);
        }
    }

    @FXML
    private void onSave() {
        String content = outputArea.getText();
        if (content.isBlank()) {
            showError("Nothing to save. Format your SQL first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Formatted SQL");
        fileChooser.setInitialFileName("formatted_query.sql");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("SQL Files", "*.sql")
        );

        Stage stage = (Stage) saveButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(content);
                errorArea.setText("File saved: " + file.getAbsolutePath());
                setStatus("Saved", true);
            } catch (IOException e) {
                showError("Failed to save file: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onClear() {
        inputArea.clear();
        outputArea.clear();
        errorArea.clear();
        statusLabel.setText("Ready");
        statusLabel.setStyle("-fx-text-fill: gray;");
    }

    @FXML
    private void onCopy() {
        String text = outputArea.getText();
        if (text.isBlank()) {
            showError("Nothing to copy. Format your SQL first.");
            return;
        }
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(text);
        clipboard.setContent(content);
        errorArea.setText("Copied to clipboard.");
        setStatus("Copied", true);
    }

    private void setStatus(String message, boolean ok) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-ok", "status-error", "status-neutral");
        statusLabel.getStyleClass().add(ok ? "status-ok" : "status-error");

        // Animacja fade
        FadeTransition fade = new FadeTransition(Duration.millis(200), statusLabel);
        fade.setFromValue(0.3);
        fade.setToValue(1.0);
        fade.play();
    }

    private void showError(String message) {
        errorArea.setText(message);
        setStatus("Error", false);
    }
}
