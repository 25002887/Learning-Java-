import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MainServer {

    public static void main(String[] args) throws IOException {
        // Start server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 1. Serves HTML, CSS, and JS files from the frontend/ folder
        server.createContext("/", MainServer::handleFrontendFiles);

        // 2. Test endpoint to verify Java backend is connected
        server.createContext("/api/test", exchange -> {
            sendResponse(exchange, 200, "Java Backend is connected and running!");
        });

        // 3. Placeholder API routes (Member 2 & 3 logic will plug in here)
        server.createContext("/api/login", MainServer::handleLogin);
        server.createContext("/api/chapters", MainServer::handleChapters);
        server.createContext("/api/createQuiz", MainServer::handleCreateQuiz);
        server.createContext("/api/submitQuiz", MainServer::handleSubmitQuiz);
        server.createContext("/api/aiExplain", MainServer::handleAiExplain);
        server.createContext("/api/aiHomework", MainServer::handleAiHomework);

        server.setExecutor(null);
        server.start();
        System.out.println("Server started! Open http://localhost:8080/index.html in your browser.");
    }

    // Loads files from frontend/ folder when browser visits localhost:8080
    private static void handleFrontendFiles(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        File file = new File("frontend" + path);
        if (file.exists() && !file.isDirectory()) {
            String contentType = getContentType(path);
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        } else {
            sendResponse(exchange, 404, "404 Not Found: " + path);
        }
    }

    // --- API HANDLERS (Ready for DataManager & AIService) ---

    private static void handleLogin(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        // TODO: Connect to Member 2's DataManager.authenticate(id, password)
        sendResponse(exchange, 200, "{\"status\":\"ok\",\"message\":\"Login endpoint reached\",\"received\":\"" + body + "\"}");
    }

    private static void handleChapters(HttpExchange exchange) throws IOException {
        // TODO: Connect to Member 2's DataManager.getAllChapters()
        sendResponse(exchange, 200, "[]");
    }

    private static void handleCreateQuiz(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        // TODO: Connect to Member 2's DataManager.addQuestion(...) + catch custom exceptions
        sendResponse(exchange, 200, "{\"status\":\"ok\",\"message\":\"Quiz saved\"}");
    }

    private static void handleSubmitQuiz(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        // TODO: Connect to Member 3's quiz grading logic
        sendResponse(exchange, 200, "{\"status\":\"ok\",\"score\":0}");
    }

    private static void handleAiExplain(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        // TODO: Connect to Member 3's AIService.explainWrongAnswer(...)
        sendResponse(exchange, 200, "{\"reply\":\"AI wrong-answer explanation will appear here.\"}");
    }

    private static void handleAiHomework(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        // TODO: Connect to Member 3's AIService.helpWithHomework(...)
        sendResponse(exchange, 200, "{\"reply\":\"AI homework help will appear here.\"}");
    }

    // --- HELPER METHODS ---

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        return "text/plain; charset=UTF-8";
    }
}
