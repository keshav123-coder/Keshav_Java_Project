    package com.hotel;

    import com.sun.net.httpserver.HttpServer;
    import com.sun.net.httpserver.HttpHandler;
    import com.sun.net.httpserver.HttpExchange;
    import java.io.IOException;
    import java.io.OutputStream;
    import java.net.InetSocketAddress;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.util.concurrent.Executors;

    public class Main {
        private static final int PORT = 8000;
        private static final String FRONTEND_DIR = "../../frontend"; // Relative to backend/src

        public static void main(String[] args) throws IOException {
            // Create HTTP Server
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // Initialize Data
            DataStore.init();

            // API Contexts
            server.createContext("/api/login", new AuthHandler.Login());
            server.createContext("/api/register", new AuthHandler.Register());
            server.createContext("/api/profile", new ProfileHandler.GetProfile());
            server.createContext("/api/hotels", new HotelHandler.ListHotels());
            server.createContext("/api/rooms", new HotelHandler.ListRooms());
            server.createContext("/api/book", new HotelHandler.BookRoom());
            
            server.createContext("/api/otp/generate", new OtpHandler.Generate());
            server.createContext("/api/otp/verify", new OtpHandler.Verify());

            server.createContext("/admin", new HotelHandler.AdminHandler());
            
            // Static File Context (Frontend)
            server.createContext("/", new StaticHandler());

            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            
            System.out.println("Server started on port " + PORT);
            System.out.println("Frontend accessible at http://localhost:" + PORT + "/index.html");
        }

        static class StaticHandler implements HttpHandler {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String path = exchange.getRequestURI().getPath();
                if (path.equals("/")) path = "/index.html"; // Default to index.html
                
                // Security check to prevent directory traversal
                if (path.contains("..")) {
                    String response = "403 Forbidden";
                    exchange.sendResponseHeaders(403, response.length());
                    try (OutputStream os = exchange.getResponseBody()) { os.write(response.getBytes()); }
                    return;
                }

                // Resolve file path
                // Running from 'backend/src' usually in IDE, but we will compile to 'backend/out' probably.
                // Let's assume we run from 'c:/Users/sahil/Keshav-Pro' or 'c:/Users/sahil/Keshav-Pro/backend'
                // Best is to use absolute path or careful relative path. 
                // We will run from 'c:/Users/sahil/Keshav-Pro'
                // So frontend is 'frontend/'
                
                if (path.startsWith("/")) path = path.substring(1);
                Path filePath = Paths.get("frontend", path);
                
                // Debugging
                System.out.println("Requested: " + path);
                System.out.println("Resolved: " + filePath.toAbsolutePath());
                
                if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                    String contentType = guessContentType(path);
                    exchange.getResponseHeaders().set("Content-Type", contentType);
                    exchange.sendResponseHeaders(200, Files.size(filePath));
                    try (OutputStream os = exchange.getResponseBody()) {
                        Files.copy(filePath, os);
                    }
                } else {
                    System.out.println("404 Not Found: " + filePath.toAbsolutePath());
                    String response = "404 Not Found: " + path;
                    exchange.sendResponseHeaders(404, response.length());
                    try (OutputStream os = exchange.getResponseBody()) { os.write(response.getBytes()); }
                }
            }

            private String guessContentType(String path) {
                if (path.endsWith(".html")) return "text/html";
                if (path.endsWith(".css")) return "text/css";
                if (path.endsWith(".js")) return "application/javascript";
                if (path.endsWith(".png")) return "image/png";
                if (path.endsWith(".jpg")) return "image/jpeg";
                return "application/octet-stream";
            }
        }
    }
