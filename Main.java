package src;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.Random;

public class Main {
    private static final int PORT = 8080;
    private static final Ledger ledger = new Ledger();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Contexts
        server.createContext("/api/issues/submit", new SubmitHandler());
        server.createContext("/api/issues/verify", new VerifyHandler());
        server.createContext("/api/issues/all", new GetAllHandler());
        server.createContext("/api/users/balance", new BalanceHandler());
        
        // Static File Context defaults to /
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Java Vanilla Server started on http://localhost:" + PORT);
    }

    // A simple method to extract a JSON field value (since we don't have Jackson/Gson)
    private static String extractJsonField(String json, String field) {
        String search = "\"" + field + "\":";
        int index = json.indexOf(search);
        if (index == -1) return null;
        index += search.length();
        
        // Skip whitespace
        while (Character.isWhitespace(json.charAt(index))) index++;
        
        if (json.charAt(index) == '"') {
            // String value
            int end = json.indexOf("\"", index + 1);
            return json.substring(index + 1, end).replace("\\\"", "\"");
        } else {
            // Number or boolean
            int end = index;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && !Character.isWhitespace(json.charAt(end))) {
                end++;
            }
            return json.substring(index, end);
        }
    }

    static class SubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendCors(exchange);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                byte[] bytes = exchange.getRequestBody().readAllBytes();
                String body = new String(bytes);

                String address = extractJsonField(body, "userAddress");
                String description = extractJsonField(body, "description");
                // Skipping base64 image parsing to save space in vanilla Java
                
                // MOCK Payment Verification
                System.out.println("Verifying x402 payment for: " + address);

                // MOCK AI Analysis
                String[] issues = {"Pothole detected", "Garbage detected", "Broken streetlight detected", "Infrastructure problem"};
                String aiAnalysis = issues[new Random().nextInt(issues.length)];
                
                // Save to Ledger
                try {
                    Report report = ledger.submitReport(address, description, aiAnalysis);
                    String response = "{\"status\":\"success\", \"message\":\"Report created\", \"id\":" + report.getId() + ", \"ai_analysis\":\"" + aiAnalysis + "\"}";
                    sendResponse(exchange, 200, response);
                } catch (Exception e) {
                    sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    static class VerifyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendCors(exchange);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                byte[] bytes = exchange.getRequestBody().readAllBytes();
                String body = new String(bytes);

                String idStr = extractJsonField(body, "id");
                String verifierAddress = extractJsonField(body, "verifierAddress");
                
                if (idStr != null && verifierAddress != null) {
                    try {
                        int id = Integer.parseInt(idStr);
                        String result = ledger.verifyReport(id, verifierAddress);
                        if ("Success".equals(result)) {
                            sendResponse(exchange, 200, "{\"status\":\"success\"}");
                        } else {
                            sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"" + result + "\"}");
                        }
                    } catch (Exception e) {
                        sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"Invalid ID format\"}");
                    }
                } else {
                    sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"Missing ID or verifierAddress\"}");
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    static class GetAllHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendCors(exchange);
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                String json = ledger.getAllReportsJson();
                sendResponse(exchange, 200, json);
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    static class BalanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendCors(exchange);
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.startsWith("address=")) {
                    String address = query.substring("address=".length());
                    int balance = ledger.getBalance(address);
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"balance\":" + balance + "}");
                } else {
                    sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"Missing address query parameter\"}");
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            File file = new File("public" + path);
            if (!file.exists() || file.isDirectory()) {
                sendResponse(exchange, 404, "404 Not Found");
                return;
            }

            String contentType = Files.probeContentType(file.toPath());
            if (path.endsWith(".js")) contentType = "application/javascript";
            if (path.endsWith(".css")) contentType = "text/css";

            exchange.getResponseHeaders().set("Content-Type", contentType != null ? contentType : "application/octet-stream");
            exchange.sendResponseHeaders(200, file.length());

            try (OutputStream os = exchange.getResponseBody(); FileInputStream fs = new FileInputStream(file)) {
                final byte[] buffer = new byte[0x10000];
                int count;
                while ((count = fs.read(buffer)) >= 0) {
                    os.write(buffer, 0, count);
                }
            }
        }
    }

    private static void sendCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(204, -1);
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes();
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
