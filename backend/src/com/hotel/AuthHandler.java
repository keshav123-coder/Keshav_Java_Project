package com.hotel;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Map;

public class AuthHandler {

    public static class Login implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                Utils.sendJson(exchange, 204, "");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Utils.sendJson(exchange, 405, "{\"error\": \"Method Not Allowed\"}");
                return;
            }

            String body = Utils.readBody(exchange);
            Map<String, String> params = Utils.parseFormOrJson(body);
            String username = params.get("username");
            String password = params.get("password");

            DataStore.User user = DataStore.users.get(username);
            
            if (user != null && user.password.equals(password)) {
                // Success
                String json = "{\"message\": \"Login successful\", \"username\": \"" + username + "\", \"name\": \"" + user.name + "\"}";
                Utils.sendJson(exchange, 200, json);
            } else {
                Utils.sendJson(exchange, 401, "{\"error\": \"Invalid credentials\"}");
            }
        }
    }

    public static class Register implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                Utils.sendJson(exchange, 204, "");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Utils.sendJson(exchange, 405, "{\"error\": \"Method Not Allowed\"}");
                return;
            }

            String body = Utils.readBody(exchange);
            Map<String, String> params = Utils.parseFormOrJson(body);
            String username = params.get("username");
            String password = params.get("password");
            String name = params.get("name");

            if (username == null || password == null) {
                Utils.sendJson(exchange, 400, "{\"error\": \"Missing fields\"}");
                return;
            }

            if (DataStore.users.containsKey(username)) {
                Utils.sendJson(exchange, 409, "{\"error\": \"User already exists\"}");
                return;
            }

            DataStore.User newUser = new DataStore.User(username, password, name);
            DataStore.users.put(username, newUser);

            String json = "{\"message\": \"User registered successfully\"}";
            Utils.sendJson(exchange, 201, json);
        }
    }
}
