package com.hotel;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

public class ProfileHandler {

    public static class GetProfile implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                Utils.sendJson(exchange, 204, "");
                return;
            }
            
            String query = exchange.getRequestURI().getQuery();
            String username = null;
            if (query != null && query.contains("username=")) {
                for (String param : query.split("&")) {
                    String[] pair = param.split("=");
                    if (pair.length == 2 && pair[0].equals("username")) {
                        username = pair[1];
                        break;
                    }
                }
            }

            if (username == null) {
                Utils.sendJson(exchange, 400, "{\"error\": \"Missing username\"}");
                return;
            }

            DataStore.User user = DataStore.users.get(username);
            if (user == null) {
                Utils.sendJson(exchange, 404, "{\"error\": \"User not found\"}");
                return;
            }

            final String finalUsername = username;

            // Find bookings
            List<DataStore.Booking> userBookings = DataStore.bookings.stream()
                .filter(b -> b.username.equals(finalUsername))
                .collect(Collectors.toList());

            StringBuilder json = new StringBuilder("{");
            json.append(Utils.jsonString("username", user.username)).append(",");
            json.append(Utils.jsonString("name", user.name)).append(",");
            
            json.append("\"bookings\": [");
            for (int i = 0; i < userBookings.size(); i++) {
                DataStore.Booking b = userBookings.get(i);
                json.append("{");
                json.append(Utils.jsonString("id", b.id)).append(",");
                json.append(Utils.jsonString("hotelName", b.hotelName)).append(",");
                json.append(Utils.jsonString("roomType", b.roomType)).append(",");
                json.append(Utils.jsonString("checkIn", b.checkIn)).append(",");
                json.append(Utils.jsonString("checkOut", b.checkOut)).append(",");
                json.append("\"guests\": ").append(b.guests).append(",");
                json.append(Utils.jsonString("guestName", b.guestName)).append(",");
                json.append("\"totalAmount\": ").append(b.totalAmount).append(",");
                json.append(Utils.jsonString("paymentStatus", b.paymentStatus)).append(",");
                json.append(Utils.jsonString("paymentMethod", b.paymentMethod)).append(",");
                json.append(Utils.jsonString("mobile", b.mobile));
                json.append("}");
                if (i < userBookings.size() - 1) json.append(",");
            }
            json.append("]");
            
            json.append("}");
            Utils.sendJson(exchange, 200, json.toString());
        }
    }
}
