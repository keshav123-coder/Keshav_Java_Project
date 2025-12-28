package com.hotel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    // In-memory storage
    public static Map<String, User> users = new HashMap<>(); // username -> User
    public static List<Hotel> hotels = new ArrayList<>();
    public static List<Booking> bookings = new ArrayList<>(); // All bookings
    public static Map<String, String> otps = new HashMap<>(); // mobile -> otp

    public static void init() {
        // Seed Users
        users.put("guest", new User("guest", "123", "Guest User"));

        // Seed Hotels
        Hotel h1 = new Hotel("1", "Grand Hyatt", "Mumbai", "Luxury 5-star hotel near airport", 15000, "assets/hotel1.jpg");
        h1.addRoom(new Room("101", "Deluxe King", 18000, true, "assets/room1.jpg"));
        h1.addRoom(new Room("102", "Club King", 25000, true, "assets/room2.jpg"));
        h1.addRoom(new Room("103", "Suite", 45000, false, "assets/room3.jpg")); // Booked
        
        Hotel h2 = new Hotel("2", "Taj Lands End", "Bandra", "Sea view luxury hotel", 18000, "assets/hotel2.jpg");
        h2.addRoom(new Room("201", "Sea View King", 22000, true, "assets/room1.jpg"));
        h2.addRoom(new Room("202", "Luxury Suite", 50000, true, "assets/room2.jpg"));

        Hotel h3 = new Hotel("3", "Holiday Inn", "Andheri", "Business hotel with modern amenities", 6500, "assets/hotel3.jpg");
        h3.addRoom(new Room("301", "Standard", 7500, true, "assets/room3.jpg"));
        h3.addRoom(new Room("302", "Twin Bed", 8500, true, "assets/room1.jpg"));

        hotels.add(h1);
        hotels.add(h2);
        hotels.add(h3);
        
        System.out.println("DataStore initialized with " + hotels.size() + " hotels.");
    }

    // --- Models ---
    
    public static class User {
        public String username;
        public String password;
        public String name;

        public User(String username, String password, String name) {
            this.username = username;
            this.password = password;
            this.name = name;
        }
    }

    public static class Hotel {
        public String id;
        public String name;
        public String location;
        public String description;
        public double basePrice;
        public String image;
        public List<Room> rooms = new ArrayList<>();

        public Hotel(String id, String name, String location, String description, double basePrice, String image) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.description = description;
            this.basePrice = basePrice;
            this.image = image;
        }
        
        public void addRoom(Room r) {
            rooms.add(r);
        }
    }

    public static class Room {
        public String id;
        public String type;
        public double price;
        public boolean available;
        public String image;

        public Room(String id, String type, double price, boolean available, String image) {
            this.id = id;
            this.type = type;
            this.price = price;
            this.available = available;
            this.image = image;
        }
    }

    public static class Booking {
        public String id;
        public String username;
        public String hotelName;
        public String roomType;
        public String guestName;
        public String mobile;
        public String checkIn;
        public String checkOut;
        public int guests;

        public double totalAmount;
        public String paymentStatus;
        public String paymentMethod;

        public Booking(String username, String hotelName, String roomType, String guestName, String mobile, String checkIn, String checkOut, int guests, double totalAmount, String paymentStatus, String paymentMethod) {
            this.id = java.util.UUID.randomUUID().toString();
            this.username = username;
            this.hotelName = hotelName;
            this.roomType = roomType;
            this.guestName = guestName;
            this.mobile = mobile;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.guests = guests;
            this.totalAmount = totalAmount;
            this.paymentStatus = paymentStatus;
            this.paymentMethod = paymentMethod;
        }
    }
}
