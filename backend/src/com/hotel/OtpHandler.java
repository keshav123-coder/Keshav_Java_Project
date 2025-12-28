package com.hotel;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Map;
import java.util.Random;

public class OtpHandler {

    public static class Generate implements HttpHandler {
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
            String mobile = params.get("mobile");

            if (mobile == null || mobile.isEmpty()) {
                Utils.sendJson(exchange, 400, "{\"error\": \"Missing mobile number\"}");
                return;
            }
            
            // Simulating OTP generation
            String otp = String.format("%04d", new Random().nextInt(10000));
            DataStore.otps.put(mobile, otp);
            
            // In real app, send via SMS. Here we just log it and return it for demo purposes.
            System.out.println("OTP for " + mobile + ": " + otp);

            Utils.sendJson(exchange, 200, "{\"message\": \"OTP sent\", \"otp\": \"" + otp + "\"}");
        }
    }

    public static class Verify implements HttpHandler {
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
            String mobile = params.get("mobile");
            String otp = params.get("otp");

            String storedOtp = DataStore.otps.get(mobile);
            
            if (storedOtp != null && storedOtp.equals(otp)) {
                // OTP Valid
                Utils.sendJson(exchange, 200, "{\"valid\": true}");
            } else {
                Utils.sendJson(exchange, 400, "{\"valid\": false, \"error\": \"Invalid OTP\"}");
            }
        }
    }
}
