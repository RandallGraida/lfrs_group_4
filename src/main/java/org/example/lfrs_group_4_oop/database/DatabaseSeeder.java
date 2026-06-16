package org.example.lfrs_group_4_oop.database;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Production-ready PostgreSQL database seeder.
 * Runs automatically on startup to seed Admin credentials and default demo data.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long RANDOM_SEED = 42L;

    private static final String ADMIN_EMAIL_DEFAULT = "randall.graida@gmail.com";
    private static final String ADMIN_AVATAR_DEFAULT = "uploads/placeholder-avatar.png";

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) {
        if (isProdProfileActive()) {
            LOGGER.info("Production environment detected. Verifying database seed data...");
            try (Connection conn = dataSource.getConnection()) {
                createPostgresTables(conn);
                seedCategories(conn);
                seedUsers(conn);
                seedOriginalItems(conn);
                seedOriginalClaim(conn);
                seedHistoricalItems(conn);
                resetSequences(conn);

                LOGGER.info("Production database seed validation check finished successfully.");
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error verifying/seeding production database", e);
            }
        }
    }

    private boolean isProdProfileActive() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }

    private void createPostgresTables(Connection conn) throws SQLException {
        LOGGER.info("Verifying PostgreSQL database tables exist...");
        String[] tableQueries = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "email VARCHAR(255) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "role VARCHAR(50) DEFAULT 'Standard User'," +
                "student_no VARCHAR(50)," +
                "program VARCHAR(50)," +
                "section VARCHAR(50)," +
                "avatar_path TEXT" +
            ")",
            "CREATE TABLE IF NOT EXISTS categories (" +
                "id SERIAL PRIMARY KEY," +
                "category_name VARCHAR(100) UNIQUE NOT NULL" +
            ")",
            "CREATE TABLE IF NOT EXISTS items (" +
                "id SERIAL PRIMARY KEY," +
                "title VARCHAR(255) NOT NULL," +
                "description TEXT NOT NULL," +
                "image_path TEXT," +
                "date_reported TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "status VARCHAR(50) NOT NULL," +
                "location VARCHAR(255)," +
                "category_id INT REFERENCES categories (id)," +
                "reporter_id INT REFERENCES users (id)" +
            ")",
            "CREATE TABLE IF NOT EXISTS claimants (" +
                "id SERIAL PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "id_number VARCHAR(100) UNIQUE NOT NULL" +
            ")",
            "CREATE TABLE IF NOT EXISTS claims (" +
                "id SERIAL PRIMARY KEY," +
                "item_id INT REFERENCES items (id)," +
                "claimant_id INT REFERENCES claimants (id)," +
                "claim_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String q : tableQueries) {
                stmt.executeUpdate(q);
            }
        }
    }

    private void seedCategories(Connection conn) throws SQLException {
        LOGGER.info("Verifying default categories...");
        String[] categories = {
            "Electronics", "Documents", "Personal Items", "Other",
            "Clothing", "Bags & Accessories", "Books & Notebooks", "Sports Equipment"
        };
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO categories (category_name) VALUES (?) ON CONFLICT (category_name) DO NOTHING")) {
            for (String category : categories) {
                stmt.setString(1, category);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void seedUsers(Connection conn) throws SQLException {
        LOGGER.info("Verifying default users and Administrator account...");
        String adminName = environment.getProperty("LFRS_ADMIN_NAME", "Randall Graida");
        String adminEmail = environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT);
        String adminPassword = environment.getProperty("LFRS_ADMIN_PASSWORD", "randall123");
        String adminAvatar = environment.getProperty("LFRS_ADMIN_AVATAR_PATH", ADMIN_AVATAR_DEFAULT);

        Object[][] users = {
            {adminName, adminEmail, adminPassword, "Administrator", "ADMIN-001", "ADMIN", "001", adminAvatar},
            {"John Doe", "john.doe@example.com", "john123", "Standard User", "2023-00001", "BSIT", "3A", null},
            {"Jane Smith", "jane.smith@example.com", "jane123", "Standard User", "2023-00002", "BSCS", "2B", null},
            {"Carlos Reyes", "carlos.reyes@example.com", "carlos123", "Standard User", "2022-00010", "BSIT", "4A", null},
            {"Maria Santos", "maria.santos@example.com", "maria123", "Standard User", "2023-00015", "BSCS", "1A", null},
            {"Ahmed Khan", "ahmed.khan@example.com", "ahmed123", "Standard User", "2022-00022", "BSBA", "2C", null},
            {"Sofia Cruz", "sofia.cruz@example.com", "sofia123", "Standard User", "2024-00003", "BSA", "1B", null},
            {"David Park", "david.park@example.com", "david123", "Standard User", "2023-00030", "BSIT", "2A", null},
            {"Elena Rivera", "elena.rivera@example.com", "elena123", "Standard User", "2024-00008", "BSCS", "3B", null}
        };

        String sql = "INSERT INTO users (name, email, password, role, student_no, program, section, avatar_path) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (email) DO UPDATE SET " +
                "name = EXCLUDED.name, " +
                "password = CASE WHEN EXCLUDED.email = ? THEN EXCLUDED.password ELSE users.password END, " +
                "role = CASE WHEN EXCLUDED.email = ? THEN 'Administrator' ELSE users.role END, " +
                "student_no = COALESCE(users.student_no, EXCLUDED.student_no), " +
                "program = COALESCE(users.program, EXCLUDED.program), " +
                "section = COALESCE(users.section, EXCLUDED.section), " +
                "avatar_path = COALESCE(users.avatar_path, EXCLUDED.avatar_path)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Object[] user : users) {
                stmt.setString(1, (String) user[0]);
                stmt.setString(2, (String) user[1]);
                stmt.setString(3, (String) user[2]);
                stmt.setString(4, (String) user[3]);
                stmt.setString(5, (String) user[4]);
                stmt.setString(6, (String) user[5]);
                stmt.setString(7, (String) user[6]);
                stmt.setString(8, (String) user[7]);
                stmt.setString(9, adminEmail);
                stmt.setString(10, adminEmail);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void seedOriginalItems(Connection conn) throws SQLException {
        if (rowExists(conn, "items", "title = 'Lost iPhone 13'")) {
            return;
        }

        Map<String, Integer> categories = loadCategoryIds(conn);
        Map<String, Integer> users = loadUserIds(conn);
        Object[][] items = {
            {"Lost iPhone 13", "i remember this was lost on my seat at the airport at 3pm", "Lost", "Airport", "Electronics", "john.doe@example.com"},
            {"Found MacBook Pro", "Silver MacBook Pro found near the cafeteria entrance. Seems to have a custom sticker on the back.", "Found", "Cafeteria", "Electronics", "jane.smith@example.com"},
            {"Lost Blue Wallet", "Blue leather wallet containing some cash and student ID. I lost it after my workout session.", "Lost", "Gym", "Personal Items", "jane.smith@example.com"},
            {"Found Keys", "A set of keys with a red Lego keychain. Found them on the ground in the parking lot.", "Found", "Parking Lot", "Other", environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT)},
            {"Claimed Passport", "International Passport. I left it at the student center while filling out forms.", "Claimed", "Student Center", "Documents", environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT)},
            {"Lost Water Bottle", "Black insulated water bottle. Left it on the desk in Room 302.", "Lost", "Room 302", "Other", "john.doe@example.com"},
            {"Found Calculator", "Scientific Calculator found on a desk in the science lab.", "Found", "Science Lab", "Electronics", environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT)},
            {"Claimed ID Card", "Student ID Card. Dropped it near the Admin Office.", "Claimed", "Admin Office", "Documents", "jane.smith@example.com"},
            {"Lost Umbrella", "Black folding umbrella. Forgotten near the main gate when it stopped raining.", "Lost", "Main Gate", "Other", "john.doe@example.com"},
            {"Found Earbuds", "White wireless earbuds found on a table in the library reading room.", "Found", "Library", "Electronics", "jane.smith@example.com"}
        };

        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO items (title, description, status, location, category_id, reporter_id) " +
                "VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING")) {
            for (Object[] item : items) {
                stmt.setString(1, (String) item[0]);
                stmt.setString(2, (String) item[1]);
                stmt.setString(3, (String) item[2]);
                stmt.setString(4, (String) item[3]);
                stmt.setInt(5, categories.get(item[4]));
                stmt.setInt(6, users.get(item[5]));
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void seedOriginalClaim(Connection conn) throws SQLException {
        int itemId = findId(conn, "items", "title", "Claimed Passport");
        int claimantId = seedClaimant(conn, "Alice Brown", "ID123456");
        seedClaim(conn, itemId, claimantId, Timestamp.valueOf(LocalDateTime.now()));
    }

    private void seedHistoricalItems(Connection conn) throws SQLException {
        if (historicalDataExists(conn)) {
            return;
        }

        LOGGER.info("Seeding historical lost-and-found item data...");
        Random random = new Random(RANDOM_SEED);
        String[] titles = getItemTitles();
        String[] descriptions = getItemDescriptions();
        String[] locations = getLocations();
        String[] categoryNames = {
            "Electronics", "Documents", "Personal Items", "Other",
            "Clothing", "Bags & Accessories", "Books & Notebooks", "Sports Equipment"
        };
        String[] reporterEmails = {
            environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT),
            "john.doe@example.com", "jane.smith@example.com", "carlos.reyes@example.com",
            "maria.santos@example.com", "ahmed.khan@example.com", "sofia.cruz@example.com",
            "david.park@example.com", "elena.rivera@example.com"
        };

        Map<String, Integer> categories = loadCategoryIds(conn);
        Map<String, Integer> users = loadUserIds(conn);
        YearMonth current = YearMonth.of(2021, 5);
        YearMonth end = YearMonth.of(2026, 5);
        int seeded = 0;

        try (PreparedStatement itemStmt = conn.prepareStatement(
                "INSERT INTO items (title, description, date_reported, status, location, category_id, reporter_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id")) {
            while (!current.isAfter(end)) {
                int itemsThisMonth = calculateMonthlyItemCount(current, random);
                for (int i = 0; i < itemsThisMonth; i++) {
                    int titleIdx = random.nextInt(titles.length);
                    String status = pickWeightedStatus(current, random);
                    Timestamp dateReported = Timestamp.valueOf(generateRandomDate(current, random));

                    itemStmt.setString(1, titles[titleIdx]);
                    itemStmt.setString(2, descriptions[titleIdx]);
                    itemStmt.setTimestamp(3, dateReported);
                    itemStmt.setString(4, status);
                    itemStmt.setString(5, locations[random.nextInt(locations.length)]);
                    itemStmt.setInt(6, categories.get(categoryNames[random.nextInt(categoryNames.length)]));
                    itemStmt.setInt(7, users.get(reporterEmails[random.nextInt(reporterEmails.length)]));

                    try (ResultSet rs = itemStmt.executeQuery()) {
                        if (rs.next() && "Claimed".equals(status)) {
                            int claimantId = seedGeneratedClaimant(conn, seeded + 2, random);
                            seedClaim(conn, rs.getInt(1), claimantId, dateReported);
                        }
                    }
                    seeded++;
                }
                current = current.plusMonths(1);
            }
        }

        LOGGER.log(Level.INFO, "Seeded {0} historical items spanning 5 years.", seeded);
    }

    private boolean historicalDataExists(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM items WHERE date_reported < '2026-01-01'")) {
            return rs.next() && rs.getInt(1) > 500;
        }
    }

    private int seedGeneratedClaimant(Connection conn, int seedValue, Random random) throws SQLException {
        String[] firstNames = {"Miguel", "Anna", "Leo", "Clara", "James", "Yuki", "Omar", "Priya", "Nathan", "Lisa",
                "Kevin", "Mei", "Roberto", "Hannah", "Sam", "Diana", "Felix", "Grace", "Amir", "Chloe"};
        String[] lastNames = {"Garcia", "Lee", "Torres", "Nguyen", "Williams", "Tanaka", "Hassan", "Sharma", "Chen", "Martin",
                "Brown", "Kim", "Santos", "Miller", "Davis", "Lopez", "Wang", "Taylor", "Ali", "Anderson"};
        String claimantName = firstNames[random.nextInt(firstNames.length)] + " " + lastNames[random.nextInt(lastNames.length)];
        String idNumber = String.format("ID%06d", 100000 + seedValue);
        return seedClaimant(conn, claimantName, idNumber);
    }

    private int seedClaimant(Connection conn, String name, String idNumber) throws SQLException {
        String sql = "INSERT INTO claimants (name, id_number) VALUES (?, ?) " +
                "ON CONFLICT (id_number) DO UPDATE SET name = EXCLUDED.name RETURNING id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, idNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return findId(conn, "claimants", "id_number", idNumber);
    }

    private void seedClaim(Connection conn, int itemId, int claimantId, Timestamp claimDate) throws SQLException {
        String sql = "INSERT INTO claims (item_id, claimant_id, claim_date) VALUES (?, ?, ?) ON CONFLICT DO NOTHING";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, claimantId);
            stmt.setTimestamp(3, claimDate);
            stmt.executeUpdate();
        }
    }

    private Map<String, Integer> loadCategoryIds(Connection conn) throws SQLException {
        Map<String, Integer> ids = new HashMap<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, category_name FROM categories")) {
            while (rs.next()) {
                ids.put(rs.getString("category_name"), rs.getInt("id"));
            }
        }
        return ids;
    }

    private Map<String, Integer> loadUserIds(Connection conn) throws SQLException {
        Map<String, Integer> ids = new HashMap<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, email FROM users")) {
            while (rs.next()) {
                ids.put(rs.getString("email"), rs.getInt("id"));
            }
        }
        return ids;
    }

    private int findId(Connection conn, String table, String column, String value) throws SQLException {
        String sql = "SELECT id FROM " + table + " WHERE " + column + " = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, value);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Unable to find " + table + " row where " + column + " = " + value);
    }

    private boolean rowExists(Connection conn, String table, String predicate) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1 FROM " + table + " WHERE " + predicate + " LIMIT 1")) {
            return rs.next();
        }
    }

    private void resetSequences(Connection conn) throws SQLException {
        resetSequence(conn, "users", "id");
        resetSequence(conn, "categories", "id");
        resetSequence(conn, "items", "id");
        resetSequence(conn, "claimants", "id");
        resetSequence(conn, "claims", "id");
    }

    private void resetSequence(Connection conn, String table, String column) throws SQLException {
        String sql = "SELECT setval(pg_get_serial_sequence('" + table + "', '" + column + "'), coalesce(max(" + column + "), 1)) FROM " + table;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private int calculateMonthlyItemCount(YearMonth month, Random random) {
        int base = 8 + random.nextInt(5);
        int monthVal = month.getMonthValue();
        if (monthVal == 6 || monthVal == 9 || monthVal == 12) {
            base += 3 + random.nextInt(3);
        } else if (monthVal == 4 || monthVal == 8) {
            base -= 2 + random.nextInt(2);
        }
        return Math.max(5, base);
    }

    private LocalDateTime generateRandomDate(YearMonth month, Random random) {
        return LocalDateTime.of(
                month.getYear(),
                month.getMonthValue(),
                1 + random.nextInt(28),
                7 + random.nextInt(15),
                random.nextInt(60),
                random.nextInt(60)
        );
    }

    private String pickWeightedStatus(YearMonth month, Random random) {
        YearMonth now = YearMonth.of(2026, 5);
        long monthsAgo = java.time.temporal.ChronoUnit.MONTHS.between(month, now);
        int roll = random.nextInt(100);
        if (monthsAgo > 6) {
            if (roll < 35) return "Lost";
            if (roll < 65) return "Found";
            return "Claimed";
        }
        if (roll < 50) return "Lost";
        if (roll < 85) return "Found";
        return "Claimed";
    }

    private String[] getItemTitles() {
        return new String[] {
            "iPhone with Cracked Screen", "Samsung Galaxy Phone", "Wireless Bluetooth Headphones", "iPad Mini",
            "USB Flash Drive 32GB", "Laptop Charger", "Apple Watch", "Power Bank", "Student ID Card", "National ID",
            "Class Schedule Printout", "Library Card", "Medical Certificate", "Enrollment Form", "Black Leather Wallet",
            "Brown Bifold Wallet", "Prescription Eyeglasses", "House Keys with Keychain", "Car Key Fob",
            "Stainless Steel Water Bottle", "Tumbler with Sticker", "Folding Umbrella", "Transparent Pencil Case",
            "Scientific Calculator", "Art Supplies Pouch", "USB-C Dongle", "Lunch Box Container", "Blue Denim Jacket",
            "Black Hoodie", "White Lab Coat", "PE Uniform Shirt", "Gray Beanie Hat", "Black Backpack", "Canvas Tote Bag",
            "Sling Bag with Patches", "Laptop Sleeve", "Drawstring Gym Bag", "Calculus Textbook", "Blue Spiral Notebook",
            "Java Programming Book", "Chemistry Lab Manual", "Brown Leather Journal", "Badminton Racket", "Basketball",
            "Yoga Mat", "Swimming Goggles", "Tennis Ball Can"
        };
    }

    private String[] getItemDescriptions() {
        return new String[] {
            "An iPhone with a visibly cracked screen and a blue silicone case. Found near the entrance.",
            "A Samsung Galaxy phone with a transparent case. The lock screen shows a beach wallpaper.",
            "Over-ear wireless headphones, black with silver accents. Found resting on a bench.",
            "A space gray iPad Mini with a folding keyboard case attached to it.",
            "A black SanDisk 32GB USB flash drive found plugged into a library computer.",
            "A white laptop charger with USB-C connector, possibly for a MacBook.",
            "A silver Apple Watch with a navy blue sport band. Found on a bathroom counter.",
            "A 10000mAh white power bank with a short charging cable attached.",
            "A PUP student ID card. The name and photo are partially visible.",
            "A national ID card found tucked between seat cushions in the lobby.",
            "A printed class schedule for the current semester, folded in half.",
            "A library borrowing card with several stamps. Found on the returns desk.",
            "A medical certificate from the university clinic, dated recently.",
            "An enrollment form with personal details filled out. Found near the registrar.",
            "A black leather wallet with a few cards and some cash inside.",
            "A brown bifold wallet with a Velcro closure. Contains a student ID.",
            "Prescription eyeglasses with black rectangular frames in a hard case.",
            "A set of house keys on a ring with a small plush bear keychain.",
            "A silver car key fob for a Toyota. Found on the ground near the parking area.",
            "A stainless steel insulated water bottle, matte black finish.",
            "A clear tumbler with assorted anime stickers on it. Still has liquid inside.",
            "A compact folding umbrella, dark navy blue. Left hanging on a chair.",
            "A transparent zippered pencil case containing pens, highlighters, and an eraser.",
            "A Casio scientific calculator, model fx-991ES. Found on a classroom desk.",
            "A small pouch filled with colored pencils, markers, and a glue stick.",
            "A silver USB-C to HDMI dongle. Found near the projector setup area.",
            "A rectangular lunch box container with a blue lid, still sealed.",
            "A blue denim jacket, size medium, with a small embroidered flower on the collar.",
            "A plain black hoodie, size large, left draped over a chair in the study hall.",
            "A white lab coat with a name stitched on the pocket. Found in the science building.",
            "A maroon PE uniform shirt with the university logo, size small.",
            "A gray knitted beanie hat found on the floor near the main staircase.",
            "A black JanSport backpack with a water bottle pocket. Contains a notebook inside.",
            "A beige canvas tote bag with a 'Save the Earth' print. Found hanging on a hook.",
            "A dark green sling bag covered in travel patches. Found near the coffee shop.",
            "A padded 14-inch laptop sleeve, gray neoprene material.",
            "A red drawstring gym bag with a white Nike logo, containing gym clothes.",
            "A hardcover Calculus textbook by Stewart, 8th edition. Has highlighting inside.",
            "A blue spiral-bound notebook with course notes written in neat handwriting.",
            "A 'Head First Java' programming book with sticky notes marking several chapters.",
            "A chemistry lab manual with the student name written on the cover.",
            "A brown leather-bound journal with lined pages, about half filled with writing.",
            "A Yonex badminton racket with a torn grip, stored in a cloth cover.",
            "An orange Molten basketball, slightly deflated. Found on the outdoor court.",
            "A rolled-up purple yoga mat with a carrying strap. Left in the multipurpose hall.",
            "A pair of Speedo swimming goggles with tinted lenses, found in the locker room.",
            "A sealed can of three Penn tennis balls, left on a bench near the tennis court."
        };
    }

    private String[] getLocations() {
        return new String[] {
            "Main Library", "Cafeteria", "Student Center", "Gymnasium", "Parking Lot A", "Parking Lot B",
            "Science Building", "Engineering Building", "Admin Office", "Room 201", "Room 302", "Room 405",
            "Computer Lab 1", "Computer Lab 2", "Auditorium", "Main Gate", "Registrar Office", "PE Field",
            "Swimming Pool Area", "Outdoor Court"
        };
    }
}
