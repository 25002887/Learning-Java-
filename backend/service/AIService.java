package aiservice;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AIService {

    private static final String API_URL =
            "https://api.anthropic.com/v1/messages";

    private static final String MODEL =
            "claude-haiku-4-5-20251001";

    private final String apiKey;

    public AIService() {
        apiKey = System.getenv("ANTHROPIC_API_KEY");
    }

    // Feature 1: Explain wrong answers
    public String explainWrongAnswer(
            String topic,
            String question,
            String studentAnswer,
            String correctAnswer) throws Exception {

        String prompt =
                "You are a friendly Java tutor for beginners. "
                + "Explain in simple language under 120 words.\n"
                + "Topic: " + topic + "\n"
                + "Question: " + question + "\n"
                + "Student answer: " + studentAnswer + "\n"
                + "Correct answer: " + correctAnswer + "\n"
                + "Explain why the answer is wrong and give one tip.";

        return askAI(prompt);
    }

    // Feature 2: Homework assistant
    public String askHomeworkAssistant(
            String topic,
            String question) throws Exception {

        String prompt =
                "You are a friendly Java FOP tutor for beginners. "
                + "The topic is " + topic + ". "
                + "Explain using simple language and small examples. "
                + "Give hints instead of complete homework solutions. "
                + "Keep your answer under 200 words.\n"
                + "Student question: " + question;

        return askAI(prompt);
    }

    // Send request to AI
    private String askAI(String prompt) throws Exception {

        if (apiKey == null || apiKey.isBlank()) {
            throw new Exception("API key is missing!");
        }

        String json =
                "{"
                + "\"model\":\"" + MODEL + "\","
                + "\"max_tokens\":600,"
                + "\"messages\":[{"
                + "\"role\":\"user\","
                + "\"content\":\"" + escapeJson(prompt) + "\""
                + "}]"
                + "}";

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception(
                    "API Error: " + response.statusCode()
                    + " " + response.body());
        }

        return extractText(response.body());
    }

    // Escape special JSON characters
    private String escapeJson(String text) {

        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Extract AI response
    private String extractText(String response) throws Exception {

        String key = "\"text\":\"";

        int start = response.indexOf(key);

        if (start == -1) {
            throw new Exception("No AI response found!");
        }

        start += key.length();

        StringBuilder result = new StringBuilder();

        boolean escaped = false;

        for (int i = start; i < response.length(); i++) {

            char c = response.charAt(i);

            if (escaped) {

                switch (c) {
                    case 'n': result.append('\n'); break;
                    case 't': result.append('\t'); break;
                    case 'r': result.append('\r'); break;
                    case '"': result.append('"'); break;
                    case '\\': result.append('\\'); break;
                    case '/': result.append('/'); break;
                    default: result.append(c);
                }

                escaped = false;

            } else if (c == '\\') {

                escaped = true;

            } else if (c == '"') {

                break;

            } else {

                result.append(c);
            }
        }

        return result.toString().trim();
    }

    // MAIN METHOD: Test the AI service
    public static void main(String[] args) {

        AIService ai = new AIService();

        try {

            System.out.println("=== FOP AI TUTOR ===");

            String answer = ai.askHomeworkAssistant(
                    "Arrays",
                    "How do I find the highest number in an array?"
            );

            System.out.println("\nAI Answer:");
            System.out.println(answer);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}



