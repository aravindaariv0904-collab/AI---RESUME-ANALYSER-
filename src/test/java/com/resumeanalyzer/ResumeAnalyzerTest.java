package com.resumeanalyzer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ResumeAnalyzerTest {

    private final Gson gson = new Gson();

    @Test
    @DisplayName("Test analyzeResume with Java Developer Role")
    void testAnalyzeResumeJavaDeveloper() {
        String mockResume = "Experienced software developer with skills in Java, Spring Boot, SQL, Git, and REST API. Built several microservices.";
        String role = "Java Developer";

        String resultJson = ResumeAnalyzer.analyzeResume(mockResume, role);
        assertNotNull(resultJson, "Result JSON should not be null");

        JsonObject result = gson.fromJson(resultJson, JsonObject.class);
        assertTrue(result.has("score"), "Response must contain 'score'");
        assertTrue(result.has("skills"), "Response must contain 'skills'");
        assertTrue(result.has("missingSkills"), "Response must contain 'missingSkills'");
        assertTrue(result.has("summary"), "Response must contain 'summary'");

        int score = result.get("score").getAsInt();
        assertTrue(score >= 0 && score <= 100, "Score should be between 0 and 100");
    }

    @Test
    @DisplayName("Test analyzeResume with Frontend Developer Role")
    void testAnalyzeResumeFrontendDeveloper() {
        String mockResume = "Frontend engineer skilled in JavaScript, React, HTML, and CSS. Familiar with Git. 3 years building responsive web apps.";
        String role = "Frontend Developer";

        String resultJson = ResumeAnalyzer.analyzeResume(mockResume, role);
        assertNotNull(resultJson);

        JsonObject result = gson.fromJson(resultJson, JsonObject.class);
        assertTrue(result.has("score"));
        assertTrue(result.has("skills"));
        int score = result.get("score").getAsInt();
        assertTrue(score >= 0 && score <= 100, "Score should be within valid range 0-100");
    }

    @Test
    @DisplayName("Test analyzeResume identifying Missing Skills / Valid JSON schema")
    void testMissingSkillsDetection() {
        String mockResume = "Basic Python developer with minimal experience.";
        String role = "Backend Java Developer";

        String resultJson = ResumeAnalyzer.analyzeResume(mockResume, role);
        assertNotNull(resultJson);

        JsonObject result = gson.fromJson(resultJson, JsonObject.class);
        assertTrue(result.has("missingSkills"), "Should contain missingSkills array");
        assertTrue(result.get("missingSkills").isJsonArray());
    }

    @Test
    @DisplayName("Test analyzeResume with Empty Resume Text")
    void testEmptyResumeText() {
        String mockResume = "";
        String role = "Software Engineer";

        String resultJson = ResumeAnalyzer.analyzeResume(mockResume, role);
        assertNotNull(resultJson);

        JsonObject result = gson.fromJson(resultJson, JsonObject.class);
        assertEquals(40, result.get("score").getAsInt(), "Empty resume base score should be 40 in fallback mode");
    }
}
