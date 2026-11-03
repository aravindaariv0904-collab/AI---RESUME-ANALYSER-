package com.resumeanalyzer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.regex.Pattern;

public class ResumeAnalyzer {

    private static final String GEMINI_API_KEY = System.getenv("GEMINI_API_KEY");
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static final List<String> ALL_SKILLS = Arrays.asList(
            "Java", "Python", "React", "Node.js", "SQL", "Machine Learning", "C++",
            "JavaScript", "TypeScript", "HTML", "CSS", "Docker", "Kubernetes", "AWS",
            "Spring Boot", "REST API", "Microservices", "Git", "Angular", "Vue", "MongoDB"
    );

    public static String extractTextFromPdf(File pdfFile) {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String analyzeResume(String text, String targetRole) {
        String cleanText = text.toLowerCase().replaceAll("[^\\w\\s]", " ");

        // Extract skills
        List<String> detectedSkills = new ArrayList<>();
        for (String skill : ALL_SKILLS) {
            if (cleanText.contains(skill.toLowerCase())) {
                detectedSkills.add(skill);
            }
        }

        // Try Gemini if API key is set
        if (GEMINI_API_KEY != null && !GEMINI_API_KEY.trim().isEmpty() && !text.trim().isEmpty()) {
            try {
                return analyzeWithGemini(text, targetRole);
            } catch (Exception e) {
                System.err.println("Gemini analysis error, falling back to local processing: " + e.getMessage());
            }
        }

        return analyzeWithLocalFallback(cleanText, targetRole, detectedSkills);
    }

    private static String analyzeWithGemini(String text, String targetRole) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

        String prompt = "Analyze the following resume for the target role of '" + targetRole + "'. " +
                "Extract the candidate's skills, find missing skills required for this role, and provide actionable feedback. " +
                "Respond strictly in JSON format with keys: score (number), skills (array of strings), missingSkills (array of strings), summary (string), projectSuggestions (array of strings), hackathonsAndInternships (array of strings).\n\n" +
                "Resume content:\n" + (text.length() > 10000 ? text.substring(0, 10000) : text);

        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", prompt);
        
        JsonObject parts = new JsonObject();
        parts.add("parts", gson.toJsonTree(Collections.singletonList(textPart)));
        
        JsonObject content = new JsonObject();
        content.add("contents", gson.toJsonTree(Collections.singletonList(parts)));

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(content)))
                .build();

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
                String resultText = jsonResponse.getAsJsonArray("candidates")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("content")
                        .getAsJsonArray("parts")
                        .get(0).getAsJsonObject()
                        .get("text").getAsString();
                
                // Clean markdown json fences if any
                resultText = resultText.replaceAll("(?s)^```json\\s*", "").replaceAll("(?s)\\s*```$", "").trim();
                return resultText;
            } else if (response.statusCode() == 503 || response.statusCode() == 429) {
                System.err.println("API overloaded (status " + response.statusCode() + "). Retrying " + attempt + "/" + maxRetries + "...");
                if (attempt == maxRetries) {
                    throw new Exception("API request failed repeatedly with status: " + response.statusCode() + ". Body: " + response.body());
                }
                Thread.sleep(2000 * attempt); // exponential backoff
            } else {
                throw new Exception("API request failed with status: " + response.statusCode() + ". Body: " + response.body());
            }
        }
        throw new Exception("Failed to get response from API after retries.");
    }

    private static String analyzeWithLocalFallback(String cleanText, String targetRole, List<String> detectedSkills) {
        String targetRoleLower = targetRole.toLowerCase();
        
        // Define some basic requirements
        List<String> requiredSkills;
        if (targetRoleLower.contains("java") || targetRoleLower.contains("backend")) {
            requiredSkills = Arrays.asList("java", "spring boot", "sql", "rest api", "git");
        } else if (targetRoleLower.contains("frontend") || targetRoleLower.contains("react")) {
            requiredSkills = Arrays.asList("javascript", "react", "html", "css", "git");
        } else if (targetRoleLower.contains("data") || targetRoleLower.contains("machine learning")) {
            requiredSkills = Arrays.asList("python", "sql", "machine learning");
        } else {
            requiredSkills = Arrays.asList("git", "sql");
        }

        List<String> missingSkills = new ArrayList<>();
        int matchCount = 0;
        for (String req : requiredSkills) {
            if (cleanText.contains(req)) {
                matchCount++;
            } else {
                missingSkills.add(req);
            }
        }

        int score = 40; // Base score
        if (!requiredSkills.isEmpty()) {
            score += (matchCount * 40) / requiredSkills.size();
        }
        score += Math.min(20, detectedSkills.size() * 2); // Bonus for extra skills
        if (score > 100) score = 100;

        JsonObject result = new JsonObject();
        result.addProperty("score", score);
        result.add("skills", gson.toJsonTree(detectedSkills));
        result.add("missingSkills", gson.toJsonTree(missingSkills));
        result.addProperty("summary", "Your resume scored " + score + "/100 for the " + targetRole + " role. " +
                "Consider learning the missing skills to improve your chances. [Local Fallback Used]");
        result.add("projectSuggestions", gson.toJsonTree(Collections.singletonList("Build a pure Java application!")));
        result.add("hackathonsAndInternships", gson.toJsonTree(Collections.singletonList("Join a local Java hackathon")));

        return gson.toJson(result);
    }
}
