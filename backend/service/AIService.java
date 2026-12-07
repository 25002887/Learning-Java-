import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class AIService {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-haiku-5-5";
    private static final int MAX_TOKENS = 600;

    private final String apiKey;
    private final HttpClient client;

    public AIService() {
        this(System.getenv("ANTHROPIC_API_KEY"));
    }

    public AIService(String apiKey) {
        this.apiKey = apiKey;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    // ------------------------------------------------------------------
    // Feature 1: wrong-answer explanation
    // ------------------------------------------------------------------
    public String explainWrongAnswer(String topic, String question,
                                     String studentAnswer, String correctAnswer)
            throws AIServiceException {
        String system = "You are a friendly Java programming tutor for beginner students. "
                + "Explain in simple language, in under 120 words. Do not be condescending.";
        String user = "Topic: " + topic + "\n"
                + "Question: " + question + "\n"
                + "Student's answer: " + studentAnswer + "\n"
                + "Correct answer: " + correctAnswer + "\n\n"
                + "Explain why the student's answer is wrong, why the correct answer is right, "
                + "and give one short tip to remember it.";
        return callLLM(system, user);
    }

    // ------------------------------------------------------------------
    // Feature 2: homework assistant
    // ------------------------------------------------------------------
    public String askHomeworkAssistant(String topic, String studentQuestion)
            throws AIServiceException {
        String system = "You are a Java homework assistant for beginner students learning "
                + topic + ". Guide the student with hints, explanations and small examples. "
                + "Do NOT give the complete solution to a homework task; help them reach it "
                + "themselves. Keep answers under 200 words.";
        return callLLM(system, studentQuestion);
    }

    // ------------------------------------------------------------------
    // HTTP call
    // ------------------------------------------------------------------
    private String callLLM(String systemPrompt, String userMessage) throws AIServiceException {
        if (!isConfigured()) {
            throw new AIServiceException("API key not set. Set the ANTHROPIC_API_KEY environment variable.");
        }

        String json = "{"
                + "\"model\":\"" + MODEL + "\","
                + "\"max_tokens\":" + MAX_TOKENS + ","
                + "\"system\":\"" + escapeJson(systemPrompt) + "\","
                + "\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(userMessage) + "\"}]"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(30))
                .header("content-type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new AIServiceException("AI server returned error code " + response.statusCode() + ".");
            }
            String text = extractText(response.body());
            if (text.isEmpty()) {
                throw new AIServiceException("AI returned an empty response.");
            }
            return text;

        } catch (IOException e) {
            throw new AIServiceException("Network problem: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIServiceException("Request was interrupted.", e);
        }
    }

    // ------------------------------------------------------------------
    // Minimal JSON helpers (no external library needed)
    // ------------------------------------------------------------------
    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Pulls the value of the first "text" field out of the API's JSON reply. */
    private static String extractText(String body) {
        String key = "\"text\":\"";
        int start = body.indexOf(key);
        if (start < 0) return "";
        start += key.length();

        StringBuilder sb = new StringBuilder();
        for (int i = start; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '"') break;                       // end of string
            if (c == '\\' && i + 1 < body.length()) {
                char n = body.charAt(++i);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case '"': sb.append('"');  break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/');  break;
                    case 'u':
                        if (i + 4 < body.length()) {
                            sb.append((char) Integer.parseInt(body.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }
}



