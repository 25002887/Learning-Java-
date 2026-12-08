package service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AIService {
    private static final String API_URL = "https://api.ilmu.ai/anthropic/v1/messages";
    private static final String MODEL_NAME = "ilmu-glm-5.3";

    private String apiKey;

    public AIService() {
        String envKey = System.getenv("ANTHROPIC_API_KEY");
        if (envKey == null || envKey.isEmpty()) {
            envKey = System.getenv("ILMU_API_KEY");
        }
        this.apiKey = envKey;
    }

    public AIService(String apiKey) {
        this.apiKey = apiKey;
    }

    public String askHomeworkAssistant(String topic, String studentQuestion) throws Exception {
        return generateHomeworkHelp(topic, studentQuestion);
    }

    public String generateHomeworkHelp(String topic, String studentQuestion) throws Exception {
        String prompt = "You are a helpful Java programming tutor for university students. "
                + "Topic: " + topic + ". Student Question: " + studentQuestion
                + ". Give a clear, concise explanation with a short Java code example.";
        return callAI(prompt);
    }

    public String explainWrongAnswer(String topic, String question, String studentAnswer, String correctAnswer) throws Exception {
        String prompt = "You are a helpful Java tutor. Topic: " + topic
                + ". Question: " + question
                + ". The student answered: '" + studentAnswer + "', which is incorrect. "
                + "The correct answer is: '" + correctAnswer + "'. Briefly explain why.";
        return callAI(prompt);
    }

    private String callAI(String prompt) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new Exception("API key is missing. Set ANTHROPIC_API_KEY in your terminal.");
        }

        String escapedPrompt = escapeJson(prompt);
        String jsonBody = "{"
                + "\"model\": \"" + MODEL_NAME + "\","
                + "\"max_tokens\": 1024,"
                + "\"messages\": [{\"role\": \"user\", \"content\": \"" + escapedPrompt + "\"}]"
                + "}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey.trim())
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new Exception("Network error (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }

        if (response.statusCode() != 200) {
            throw new Exception("API Error " + response.statusCode() + ": " + response.body());
        }

        return extractAnthropicText(response.body());
    }

    private String extractAnthropicText(String json) {
        int contentIndex = json.indexOf("\"content\"");
        if (contentIndex == -1) return json;

        int textKey = json.indexOf("\"text\"", contentIndex);
        if (textKey == -1) return json;

        int colonIndex = json.indexOf(":", textKey);
        int firstQuote = json.indexOf("\"", colonIndex + 1);
        if (firstQuote == -1) return json;

        StringBuilder result = new StringBuilder();
        boolean escaping = false;
        for (int i = firstQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaping) {
                if (c == 'n') result.append('\n');
                else if (c == 'r') result.append('\r');
                else if (c == 't') result.append('\t');
                else result.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '"') {
                break;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}