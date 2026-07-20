package com.example.lance;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConnector {
    private static final String URL = "jdbc:mysql://localhost:3306/lance_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        String createDB = "CREATE DATABASE IF NOT EXISTS lance_db";
        String useDB = "USE lance_db";

        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                email VARCHAR(100) NOT NULL,
                role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
                address VARCHAR(500),
                phone VARCHAR(20),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String createProductsTable = """
            CREATE TABLE IF NOT EXISTS products (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                description TEXT,
                price DECIMAL(10,2) NOT NULL,
                stock INT NOT NULL DEFAULT 0,
                category VARCHAR(50),
                image_path VARCHAR(500),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String createOrdersTable = """
            CREATE TABLE IF NOT EXISTS orders (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                product_id INT NOT NULL,
                quantity INT NOT NULL,
                total_price DECIMAL(10,2) NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'ON THE WAY',
                order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (product_id) REFERENCES products(id)
            )
        """;

            String insertDefaultAdmin = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE password = VALUES(password)";

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                USER, PASSWORD
            );
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(createDB);
            stmt.executeUpdate(useDB);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createProductsTable);
            stmt.executeUpdate(createOrdersTable);

            try {
                stmt.executeUpdate("ALTER TABLE products ADD COLUMN image_path VARCHAR(500) AFTER category");
            } catch (SQLException ignored) {
            }

            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN address VARCHAR(500) AFTER role");
            } catch (SQLException ignored) {
            }

            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN phone VARCHAR(20) AFTER address");
            } catch (SQLException ignored) {
            }

            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN customer_type VARCHAR(20) DEFAULT 'REGULAR' AFTER phone");
            } catch (SQLException ignored) {
            }

            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN customer_id_number VARCHAR(50) DEFAULT NULL AFTER customer_type");
            } catch (SQLException ignored) {
            }

            var adminStmt = conn.prepareStatement(insertDefaultAdmin);
            adminStmt.setString(1, "admin");
            adminStmt.setString(2, "admin123");
            adminStmt.setString(3, "admin@lance.com");
            adminStmt.setString(4, "ADMIN");
            adminStmt.executeUpdate();
            adminStmt.close();

            var countRs = stmt.executeQuery("SELECT COUNT(*) FROM products");
            countRs.next();
            if (countRs.getInt(1) == 0) {
                countRs.close();
                insertDefaultProducts(conn);
            } else {
                countRs.close();
            }

            matchProductImages(conn);

            stmt.close();
            conn.close();
            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }

    private static void insertDefaultProducts(Connection conn) throws SQLException {
        String sql = "INSERT INTO products (name, description, price, stock, category) VALUES (?, ?, ?, ?, ?)";
        String[][] products = {
            {"Bass Strings (Roundwound)", "Set of 4 stainless steel roundwound bass strings", "22.99", "70", "Bass Guitar"},
            {"Bass Strings (Flatwound)", "Set of 4 flatwound bass strings for vintage tone", "26.99", "40", "Bass Guitar"},
            {"Bass Strings (Nickel)", "Set of 4 nickel-plated roundwound bass strings", "19.99", "65", "Bass Guitar"},
            {"Bass Strings (5-String)", "Set of 5 long scale bass strings for 5-string bass", "27.99", "35", "Bass Guitar"},
            {"Bass Strings (Short Scale)", "Set of 4 short scale strings for 30 inch bass", "21.99", "30", "Bass Guitar"},
            {"Bass Guitar Picks (Heavy)", "Pack of 12 heavy gauge bass picks 1.5mm", "6.99", "90", "Bass Guitar"},
            {"Bass Guitar Picks (Medium)", "Pack of 12 medium gauge bass picks 1.0mm", "6.99", "80", "Bass Guitar"},
            {"Bass Strap (Padded)", "Wide padded leather bass guitar strap", "24.99", "40", "Bass Guitar"},
            {"Bass Tuner Pedal", "Chromatic bass tuner pedal with bypass", "34.99", "25", "Bass Guitar"},
            {"Bass Preamp Pedal", "Active bass preamp and DI pedal", "59.99", "15", "Bass Guitar"},
            {"Bass Distortion Pedal", "Bass overdrive and distortion effects pedal", "49.99", "18", "Bass Guitar"},
            {"Bass Compressor Pedal", "Bass compressor and limiter pedal", "54.99", "20", "Bass Guitar"},
            {"Bass Guitar Cable", "15ft braided shielded instrument cable for bass", "12.99", "60", "Bass Guitar"},
            {"Bass Fretboard Cleaner", "Fretboard oil and cleaning solution for bass", "9.99", "50", "Bass Guitar"},
            {"Bass Setup Kit", "Complete bass guitar setup and maintenance kit", "18.99", "30", "Bass Guitar"},
            {"Guitar Strings (Steel)", "Set of 6 steel acoustic guitar strings", "12.99", "100", "Strings"},
            {"Guitar Strings (Nylon)", "Set of 6 nylon classical guitar strings", "11.99", "80", "Strings"},
            {"Electric Guitar Strings", "Nickel wound set of 6 electric guitar strings", "13.99", "90", "Strings"},
            {"Violin Strings Set", "Full set of 4 violin strings (A-E-A-D)", "24.99", "40", "Strings"},
            {"Ukulele Strings", "Set of 4 nylon ukulele strings", "7.99", "70", "Strings"},
            {"Drum Sticks (Hickory)", "Pair of 5A hickory drum sticks", "8.99", "120", "Percussion"},
            {"Drum Brushes", "Retractable wire drum brushes", "14.99", "40", "Percussion"},
            {"Snare Wires", "20-strand snare wire for 14 inch snare", "11.99", "50", "Percussion"},
            {"Drum Heads (Snare)", "14 inch coated batter drum head", "15.99", "45", "Percussion"},
            {"Hi-Hat Cymbal 14 inch", "Brass hi-hat cymbals pair", "59.99", "15", "Percussion"},
            {"Crash Cymbal 16 inch", "Brass crash cymbal", "49.99", "18", "Percussion"},
            {"Guitar Pick Set", "Pack of 12 assorted picks", "5.99", "150", "Accessories"},
            {"Guitar Capo", "Trigger-style capo for acoustic/electric", "12.99", "60", "Accessories"},
            {"Guitar Tuner Clip-On", "Digital chromatic clip-on tuner", "9.99", "80", "Accessories"},
            {"Guitar Strap (Leather)", "Adjustable leather guitar strap", "19.99", "35", "Accessories"},
            {"Piano Pedals (Sustain)", "Universal sustain pedal with polarity switch", "14.99", "40", "Keyboard"},
            {"Keyboard Stand (Z)", "Adjustable Z-style keyboard stand", "39.99", "20", "Keyboard"},
            {"Keyboard Bench", "Padded adjustable keyboard bench", "34.99", "25", "Keyboard"},
            {"Clarinet Reeds (Box)", "Box of 10 Bb clarinet reeds strength 2", "18.99", "50", "Woodwinds"},
            {"Saxophone Reeds (Alto)", "Box of 10 Alto sax reeds strength 2.5", "19.99", "45", "Woodwinds"},
            {"Trumpet Mouthpiece", "Standard cup mouthpiece for trumpet", "15.99", "35", "Brass"},
            {"Valve Oil", "Light machine oil for brass valve instruments", "6.99", "100", "Brass"},
            {"Microphone Stand", "Adjustable boom microphone stand", "22.99", "40", "Audio"},
            {"XLR Cable (10ft)", "Balanced XLR microphone cable", "9.99", "70", "Audio"},
            {"Music Stand (Foldable)", "Adjustable folding metal music stand", "18.99", "45", "Accessories"},
            {"House and Lot", "Residential house and lot package - 3 bedroom, 2 bathroom, 100sqm lot area", "1500000.00", "5", "Real Estate"},
            {"Keyboard Keys", "Replacement mechanical keyboard keycap set - ANSI layout", "14.99", "60", "Keyboard"}
        };

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] p : products) {
                ps.setString(1, p[0]);
                ps.setString(2, p[1]);
                ps.setDouble(3, Double.parseDouble(p[2]));
                ps.setInt(4, Integer.parseInt(p[3]));
                ps.setString(5, p[4]);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
            System.out.println("Default products inserted successfully!");
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static void matchProductImages(Connection conn) throws SQLException {
        File imageFolder = new File(System.getProperty("user.dir"), "../images");
        if (!imageFolder.exists() || !imageFolder.isDirectory()) {
            return;
        }

        File[] imageFiles = imageFolder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".png") || name.toLowerCase().endsWith(".jpg")
                        || name.toLowerCase().endsWith(".jpeg") || name.toLowerCase().endsWith(".webp"));
        if (imageFiles == null || imageFiles.length == 0) return;

        Map<String, String> imageNameToPath = new HashMap<>();
        for (File f : imageFiles) {
            String nameWithoutExt = f.getName().replaceFirst("(?i)\\.(png|jpg|jpeg|webp)$", "");
            imageNameToPath.put(nameWithoutExt.toLowerCase(), f.getAbsolutePath().replace("\\", "/"));
        }

        var rs = conn.createStatement().executeQuery("SELECT id, name, image_path FROM products");
        PreparedStatement updatePs = conn.prepareStatement("UPDATE products SET image_path = ? WHERE id = ?");
        int matched = 0;

        while (rs.next()) {
            int id = rs.getInt("id");
            String productName = rs.getString("name");
            String existingPath = rs.getString("image_path");

            if (existingPath != null && !existingPath.isEmpty()) continue;

            String normalizedName = productName.toLowerCase();
            String imagePath = null;

            if (imageNameToPath.containsKey(normalizedName)) {
                imagePath = imageNameToPath.get(normalizedName);
            } else {
                for (Map.Entry<String, String> entry : imageNameToPath.entrySet()) {
                    String imgName = entry.getKey();
                    if (normalizedName.contains(imgName) || imgName.contains(normalizedName)) {
                        imagePath = entry.getValue();
                        break;
                    }
                }
            }

            if (imagePath == null) {
                for (Map.Entry<String, String> entry : imageNameToPath.entrySet()) {
                    String imgName = entry.getKey();
                    String[] imgWords = imgName.split("\\s+");
                    int matchCount = 0;
                    for (String word : imgWords) {
                        if (word.length() > 3 && normalizedName.contains(word)) {
                            matchCount++;
                        }
                    }
                    if (matchCount >= 2) {
                        imagePath = entry.getValue();
                        break;
                    }
                }
            }

            if (imagePath != null) {
                updatePs.setString(1, imagePath);
                updatePs.setInt(2, id);
                updatePs.addBatch();
                matched++;
                System.out.println("Matched image: " + productName + " -> " + new File(imagePath).getName());
            }
        }

        if (matched > 0) {
            updatePs.executeBatch();
            System.out.println("Matched " + matched + " product image(s).");
        }
        rs.close();
        updatePs.close();
    }
}
