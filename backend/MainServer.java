import service.AIService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import exception.InvalidInputException;
import exception.QuizNotFoundException;
import exception.StorageFullException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import model.Chapter;
import model.Lecturer;
import model.QuizQuestion;
import model.User;
import service.DataManager;

public class MainServer {

    private static final int PORT = 8080;
    private static final DataManager dataManager = new DataManager();
    private static final AIService aiService = new AIService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Routes
        server.createContext("/api/login", MainServer::handleLogin);
        server.createContext("/api/chapters", MainServer::handleChapters);
        server.createContext("/api/quizzes", MainServer::handleQuizzes);
        server.createContext("/api/createQuiz", MainServer::handleCreateQuiz);
        server.createContext("/api/createChapter", MainServer::handleCreateChapter);
        server.createContext("/api/aiExplain", MainServer::handleAiExplain);
        server.createContext("/api/aiHomework", MainServer::handleAiHomework);

        // Static Frontend Files (index.html, student.html, lecturer.html, style.css, app.js)
        server.createContext("/", MainServer::handleStaticFiles);

        server.setExecutor(null);
        server.start();
        System.out.println("Server running at http://localhost:" + PORT + "/index.html");
    }

    // ==========================================
    // 1. LOGIN (/api/login)
    // ==========================================
    private static void handleLogin(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        String userId = extractJsonValue(body, "userId");
        String password = extractJsonValue(body, "password");

        try {
            User user = dataManager.authenticate(userId, password);
            String role = (user instanceof Lecturer) ? "LECTURER" : "STUDENT";
            String json = "{"
                    + "\"success\":true,"
                    + "\"userId\":\"" + escapeJson(user.getId()) + "\","
                    + "\"name\":\"" + escapeJson(user.getName()) + "\","
                    + "\"role\":\"" + role + "\","
                    + "\"permissions\":\"" + escapeJson(user.getRolePermissions()) + "\""
                    + "}";
            sendJson(exchange, 200, json);
        } catch (InvalidInputException e) {
            sendJson(exchange, 401, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 2. GET ALL CHAPTERS (/api/chapters)
    // ==========================================
    private static void handleChapters(HttpExchange exchange) throws IOException {
        try {
            Chapter[] chapters = dataManager.getAllChapters();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < chapters.length; i++) {
                Chapter c = chapters[i];
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"chapterId\":\"").append(escapeJson(c.getChapterId())).append("\",")
                  .append("\"title\":\"").append(escapeJson(c.getTitle())).append("\",")
                  .append("\"notes\":\"").append(escapeJson(c.getNotes())).append("\",")
                  .append("\"exercisePrompt\":\"").append(escapeJson(c.getExercisePrompt())).append("\",")
                  .append("\"exerciseAnswer\":\"").append(escapeJson(c.getExerciseAnswer())).append("\"")
                  .append("}");
            }
            sb.append("]");
            sendJson(exchange, 200, sb.toString());
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 3. CREATE CHAPTER (/api/createChapter)
    // ==========================================
    private static void handleCreateChapter(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        try {
            Chapter chapter = new Chapter(
                    extractJsonValue(body, "chapterId"),
                    extractJsonValue(body, "title"),
                    extractJsonValue(body, "notes"),
                    extractJsonValue(body, "exercisePrompt"),
                    extractJsonValue(body, "exerciseAnswer")
            );
            dataManager.addChapter(chapter);
            sendJson(exchange, 200, "{\"success\":true,\"message\":\"Chapter saved!\"}");
        } catch (InvalidInputException | StorageFullException e) {
            sendJson(exchange, 400, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 4. GET QUIZZES (/api/quizzes?chapterId=CH01)
    // ==========================================
    private static void handleQuizzes(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            QuizQuestion[] questions;

            if (query != null && query.startsWith("chapterId=")) {
                String chapterId = query.substring("chapterId=".length());
                questions = dataManager.getQuestionsByChapter(chapterId);
            } else {
                questions = dataManager.getAllQuestions();
            }

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < questions.length; i++) {
                QuizQuestion q = questions[i];
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"questionId\":\"").append(escapeJson(q.getQuestionId())).append("\",")
                  .append("\"chapterId\":\"").append(escapeJson(q.getChapterId())).append("\",")
                  .append("\"questionText\":\"").append(escapeJson(q.getQuestionText())).append("\",")
                  .append("\"optionA\":\"").append(escapeJson(q.getOptionA())).append("\",")
                  .append("\"optionB\":\"").append(escapeJson(q.getOptionB())).append("\",")
                  .append("\"optionC\":\"").append(escapeJson(q.getOptionC())).append("\",")
                  .append("\"optionD\":\"").append(escapeJson(q.getOptionD())).append("\",")
                  .append("\"correctOption\":\"").append(escapeJson(q.getCorrectOption())).append("\",")
                  .append("\"explanation\":\"").append(escapeJson(q.getExplanation())).append("\"")
                  .append("}");
            }
            sb.append("]");
            sendJson(exchange, 200, sb.toString());
        } catch (QuizNotFoundException e) {
            sendJson(exchange, 404, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 5. CREATE QUIZ QUESTION (/api/createQuiz)
    // ==========================================
    private static void handleCreateQuiz(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        try {
            QuizQuestion q = new QuizQuestion(
                    extractJsonValue(body, "questionId"),
                    extractJsonValue(body, "chapterId"),
                    extractJsonValue(body, "questionText"),
                    extractJsonValue(body, "optionA"),
                    extractJsonValue(body, "optionB"),
                    extractJsonValue(body, "optionC"),
                    extractJsonValue(body, "optionD"),
                    extractJsonValue(body, "correctOption"),
                    extractJsonValue(body, "explanation")
            );
            dataManager.addQuestion(q);
            sendJson(exchange, 200, "{\"success\":true,\"message\":\"Quiz question saved!\"}");
        } catch (InvalidInputException | StorageFullException | QuizNotFoundException e) {
            sendJson(exchange, 400, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 6. AI EXPLAIN WRONG ANSWER (/api/aiExplain)
    // ==========================================
    private static void handleAiExplain(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        String topic = extractJsonValue(body, "topic");
        String question = extractJsonValue(body, "question");
        String studentAnswer = extractJsonValue(body, "studentAnswer");
        String correctAnswer = extractJsonValue(body, "correctAnswer");

        try {
            String reply = aiService.explainWrongAnswer(topic, question, studentAnswer, correctAnswer);
            sendJson(exchange, 200, "{\"reply\":\"" + escapeJson(reply) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // 7. AI HOMEWORK ASSISTANT (/api/aiHomework)
    // ==========================================
    private static void handleAiHomework(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        String topic = extractJsonValue(body, "topic");
        String question = extractJsonValue(body, "question");

        try {
            String reply = aiService.askHomeworkAssistant(topic, question);
            sendJson(exchange, 200, "{\"reply\":\"" + escapeJson(reply) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // ==========================================
    // STATIC FRONTEND SERVER (frontend/)
    // ==========================================
    private static void handleStaticFiles(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        File file = new File("frontend" + path);
        if (!file.exists() || file.isDirectory()) {
            String notFound = "404 Not Found";
            exchange.sendResponseHeaders(404, notFound.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound.getBytes(StandardCharsets.UTF_8));
            }
            return;
        }

        String contentType = "text/plain";
        if (path.endsWith(".html")) contentType = "text/html; charset=UTF-8";
        else if (path.endsWith(".css")) contentType = "text/css; charset=UTF-8";
        else if (path.endsWith(".js")) contentType = "application/javascript; charset=UTF-8";

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, file.length());
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = exchange.getResponseBody()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }
    }

    // ==========================================
    // HELPER METHODS (No java.util.* Collections)
    // ==========================================
    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Extracts a string value for a given JSON key without using java.util.Map
    private static String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return "";

        int colonIndex = json.indexOf(":", keyIndex + search.length());
        if (colonIndex == -1) return "";

        int startQuote = json.indexOf("\"", colonIndex + 1);
        if (startQuote == -1) return "";

        StringBuilder value = new StringBuilder();
        boolean escaped = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                switch (c) {
                    case 'n': value.append('\n'); break;
                    case 'r': value.append('\r'); break;
                    case 't': value.append('\t'); break;
                    case '"': value.append('"'); break;
                    case '\\': value.append('\\'); break;
                    default: value.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                value.append(c);
            }
        }
        return value.toString();
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}