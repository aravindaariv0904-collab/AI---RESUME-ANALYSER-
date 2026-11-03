package com.resumeanalyzer;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class App extends Application {

    private TextField roleField;
    private TextArea resultArea;
    private File selectedFile;
    private Label fileLabel;

    // JDBC Database Initialization
    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:resume_analysis.db");
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS analysis_history (\n"
                    + " id integer PRIMARY KEY AUTOINCREMENT,\n"
                    + " role text NOT NULL,\n"
                    + " filename text NOT NULL,\n"
                    + " result text NOT NULL\n"
                    + ");";
            stmt.execute(sql);
        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    private void saveResultToDatabase(String role, String filename, String result) {
        String sql = "INSERT INTO analysis_history(role, filename, result) VALUES(?,?,?)";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:resume_analysis.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, filename);
            pstmt.setString(3, result);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Failed to save to database: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        initDatabase();

        primaryStage.setTitle("AI Resume Analyzer Pro");

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        // "3D Background" Pro Style Approximation with CSS
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");

        Label titleLabel = new Label("AI Resume Analyzer");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: white;");

        // Input Box
        VBox inputBox = new VBox(15);
        inputBox.setPadding(new Insets(20));
        inputBox.setStyle("-fx-background-color: rgba(30, 41, 59, 0.8); -fx-background-radius: 15; -fx-border-color: #334155; -fx-border-radius: 15;");

        Label roleLabel = new Label("Target Role");
        roleLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        roleField = new TextField("Software Engineer");
        roleField.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-border-color: #334155; -fx-border-radius: 5; -fx-padding: 10;");

        Label uploadLabel = new Label("Upload Resume (PDF)");
        uploadLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-weight: bold;");

        HBox uploadBox = new HBox(10);
        uploadBox.setAlignment(Pos.CENTER_LEFT);
        Button uploadBtn = new Button("Select PDF");
        uploadBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
        
        fileLabel = new Label("No file selected");
        fileLabel.setStyle("-fx-text-fill: #94a3b8;");

        uploadBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                fileLabel.setText(selectedFile.getName());
            }
        });

        uploadBox.getChildren().addAll(uploadBtn, fileLabel);

        Button analyzeBtn = new Button("Analyze Resume with AI");
        analyzeBtn.setStyle("-fx-background-color: linear-gradient(to right, #2563eb, #4f46e5); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 12 20; -fx-background-radius: 8; -fx-cursor: hand;");
        analyzeBtn.setMaxWidth(Double.MAX_VALUE);

        analyzeBtn.setOnAction(e -> analyzeResume());

        inputBox.getChildren().addAll(roleLabel, roleField, uploadLabel, uploadBox, analyzeBtn);

        // Result Box
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setStyle("-fx-control-inner-background: #0f172a; -fx-text-fill: #10b981; -fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-border-color: #334155; -fx-border-radius: 8;");
        VBox.setVgrow(resultArea, Priority.ALWAYS);

        root.getChildren().addAll(titleLabel, inputBox, resultArea);

        Scene scene = new Scene(root, 800, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void analyzeResume() {
        if (selectedFile == null) {
            resultArea.setText("Please select a PDF file first.");
            return;
        }

        String targetRole = roleField.getText().trim();
        resultArea.setText("Analyzing with AI... Please wait.");

        new Thread(() -> {
            try {
                String text = ResumeAnalyzer.extractTextFromPdf(selectedFile);
                if (text == null || text.trim().isEmpty()) {
                    Platform.runLater(() -> resultArea.setText("Error: Could not extract text from the PDF."));
                    return;
                }

                String analysisResult = ResumeAnalyzer.analyzeResume(text, targetRole);

                // Save to JDBC Database
                saveResultToDatabase(targetRole, selectedFile.getName(), analysisResult);

                Platform.runLater(() -> resultArea.setText(analysisResult));
            } catch (Exception e) {
                Platform.runLater(() -> resultArea.setText("Error during analysis:\n" + e.getMessage()));
            }
        }).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
