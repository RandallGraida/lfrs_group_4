package org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;

import org.example.lfrs_group_4_oop.feature.identity.api.support.PasswordService;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * PostgreSQL demo-data seeder. Production data is seeded only when explicitly enabled.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());
    private static final String ADMIN_EMAIL_DEFAULT = "admin@lfrs.test";
    private static final String ADMIN_AVATAR_DEFAULT = "uploads/placeholder-avatar.png";
    private final PasswordService passwordService = new PasswordService();

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) {
        String datasourceUrl = environment.getProperty("spring.datasource.url", "");
        if (shouldSeedSqliteDatabase(environment.getActiveProfiles(), datasourceUrl)) {
            LOGGER.info("SQLite environment detected in Spring Boot. Initializing/seeding SQLite database...");
            DatabaseManager.initializeDatabase();
            return;
        }

        boolean seedDemoData = Boolean.parseBoolean(environment.getProperty("LFRS_SEED_DEMO_DATA", "false"));
        if (!shouldSeedPostgresDatabase(environment.getActiveProfiles(), datasourceUrl, seedDemoData)) {
            LOGGER.info("Skipping PostgreSQL demo seeding. Set LFRS_SEED_DEMO_DATA=true for an explicit, one-time seed.");
            return;
        }

        String seedPassword = requiredSeedPassword();

        LOGGER.info("PostgreSQL environment detected. Verifying database seed data...");
        try (Connection conn = dataSource.getConnection()) {
            createPostgresTables(conn);
            seedCategories(conn);
            seedUsers(conn, seedPassword);
            seedOriginalItems(conn);
            seedOriginalClaim(conn);
            seedHistoricalItems(conn);
            migrateRetentionSchema(conn);
            seedArchivedItems(conn);
            resetSequences(conn);

            LOGGER.info("PostgreSQL database seed validation check finished successfully.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error verifying/seeding PostgreSQL database", e);
        }
    }

    static boolean shouldSeedPostgresDatabase(String[] activeProfiles, String datasourceUrl, boolean seedDemoData) {
        return !Arrays.asList(activeProfiles).contains("test")
                && datasourceUrl != null
                && datasourceUrl.startsWith("jdbc:postgresql:")
                && seedDemoData;
    }

    static boolean shouldSeedSqliteDatabase(String[] activeProfiles, String datasourceUrl) {
        return !Arrays.asList(activeProfiles).contains("test")
                && datasourceUrl != null
                && datasourceUrl.startsWith("jdbc:sqlite:");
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
                ",is_high_value BOOLEAN" +
            ")",
            "CREATE TABLE IF NOT EXISTS archived_items (" +
                "id SERIAL PRIMARY KEY," +
                "original_item_id INT UNIQUE NOT NULL," +
                "title VARCHAR(255) NOT NULL, description TEXT NOT NULL, image_path TEXT," +
                "date_reported TIMESTAMP NOT NULL, status VARCHAR(50) NOT NULL, location VARCHAR(255)," +
                "category_name VARCHAR(100), reporter_name VARCHAR(255)," +
                "is_high_value BOOLEAN NOT NULL, archived_at TIMESTAMP NOT NULL" +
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

    private void migrateRetentionSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE items ADD COLUMN IF NOT EXISTS is_high_value BOOLEAN");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_retention ON items(status, date_reported, is_high_value)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_archived_items_archived_at ON archived_items(archived_at)");
            stmt.execute("INSERT INTO categories(category_name) VALUES ('Others') ON CONFLICT(category_name) DO NOTHING");
            stmt.execute("""
                    UPDATE items SET category_id=(SELECT id FROM categories WHERE category_name='Others' LIMIT 1)
                    WHERE category_id IN (SELECT id FROM categories WHERE category_name IN
                    ('Other','Bags & Accessories','Books & Notebooks','Sport Equipment','Sports Equipment','Test Category'))
                    """);
            stmt.execute("""
                    DELETE FROM categories WHERE category_name IN
                    ('Other','Bags & Accessories','Books & Notebooks','Sport Equipment','Sports Equipment','Test Category')
                    """);
            stmt.execute("UPDATE items SET is_high_value=false WHERE status <> 'Lost' AND is_high_value IS NULL");
            stmt.execute("""
                    UPDATE items SET is_high_value=true WHERE status='Lost' AND is_high_value IS NULL AND
                    LOWER(title || ' ' || description) ~ '(phone|iphone|passport|birth certificate|national id|student id|license|certificate)'
                    """);
            stmt.execute("""
                    UPDATE items SET is_high_value=false WHERE status='Lost' AND is_high_value IS NULL AND
                    LOWER(title || ' ' || description) ~ '(umbrella|water bottle|notebook|shirt)'
                    """);
        }
    }

    private void seedCategories(Connection conn) throws SQLException {
        LOGGER.info("Verifying default categories...");
        for (SeedData.SeedCategory category : SeedData.categories()) {
            if (reservedIdOwnedBy(conn, "categories", category.id(), "category_name", category.name())) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO categories (id, category_name) VALUES (?, ?) " +
                                "ON CONFLICT (id) DO UPDATE SET category_name = EXCLUDED.category_name")) {
                    stmt.setInt(1, category.id());
                    stmt.setString(2, category.name());
                    stmt.executeUpdate();
                }
            } else {
                LOGGER.log(Level.WARNING, "Preserving non-seed category occupying reserved seed id {0}.", category.id());
                upsertCategoryByName(conn, category);
            }
        }
    }

    private String requiredSeedPassword() {
        String password = environment.getProperty("LFRS_SEED_PASSWORD", "");
        if (password.length() < 8) {
            throw new IllegalStateException("LFRS_SEED_PASSWORD must be at least 8 characters when demo seeding is enabled.");
        }
        return password;
    }

    private void seedUsers(Connection conn, String seedPassword) throws SQLException {
        LOGGER.info("Verifying default users and Administrator account...");
        String adminName = environment.getProperty("LFRS_ADMIN_NAME", "LFRS Test Administrator");
        String adminEmail = environment.getProperty("LFRS_ADMIN_EMAIL", ADMIN_EMAIL_DEFAULT);
        String adminAvatar = environment.getProperty("LFRS_ADMIN_AVATAR_PATH", ADMIN_AVATAR_DEFAULT);

        for (SeedData.SeedUser user : SeedData.users(adminName, adminEmail, seedPassword, adminAvatar)) {
            if (reservedIdOwnedBy(conn, "users", user.id(), "email", user.email())) {
                upsertUserById(conn, user);
            } else {
                LOGGER.log(Level.WARNING, "Preserving non-seed user occupying reserved seed id {0}.", user.id());
                upsertUserByEmail(conn, user);
            }
        }
    }

    private void seedOriginalItems(Connection conn) throws SQLException {
        for (SeedData.SeedItem item : SeedData.originalItems()) {
            upsertSeedItem(conn, item);
        }
    }

    private void seedOriginalClaim(Connection conn) throws SQLException {
        SeedData.SeedClaimant claimant = SeedData.originalClaimant();
        upsertSeedClaimant(conn, claimant);
        upsertSeedClaim(conn, SeedData.originalClaim());
    }

    private void seedHistoricalItems(Connection conn) throws SQLException {
        if (historicalDataExists(conn)) {
            LOGGER.info("Historical database seed data already exists. Skipping historical item seeding.");
            return;
        }
        LOGGER.info("Seeding historical lost-and-found item data...");
        SeedData.GeneratedSeed seed = SeedData.generatedHistoricalItems();
        for (SeedData.SeedItem item : seed.items()) {
            upsertSeedItem(conn, item);
        }
        for (SeedData.SeedClaimant claimant : seed.claimants()) {
            upsertSeedClaimant(conn, claimant);
        }
        for (SeedData.SeedClaim claim : seed.claims()) {
            upsertSeedClaim(conn, claim);
        }

        LOGGER.log(Level.INFO, "Verified {0} historical seed items spanning 5 years.", seed.items().size());
    }

    private void seedArchivedItems(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO archived_items
                (original_item_id, title, description, image_path, date_reported, status, location,
                 category_name, reporter_name, is_high_value, archived_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (original_item_id) DO UPDATE SET
                    title = EXCLUDED.title,
                    description = EXCLUDED.description,
                    image_path = EXCLUDED.image_path,
                    date_reported = EXCLUDED.date_reported,
                    status = EXCLUDED.status,
                    location = EXCLUDED.location,
                    category_name = EXCLUDED.category_name,
                    reporter_name = EXCLUDED.reporter_name,
                    is_high_value = EXCLUDED.is_high_value,
                    archived_at = EXCLUDED.archived_at
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (SeedData.SeedArchivedItem item : SeedData.archivedItems()) {
                stmt.setInt(1, item.originalItemId());
                stmt.setString(2, item.title());
                stmt.setString(3, item.description());
                stmt.setString(4, item.imagePath());
                stmt.setTimestamp(5, Timestamp.valueOf(item.dateReported()));
                stmt.setString(6, item.status());
                stmt.setString(7, item.location());
                stmt.setString(8, item.categoryName());
                stmt.setString(9, item.reporterName());
                stmt.setBoolean(10, item.highValue());
                stmt.setTimestamp(11, Timestamp.valueOf(item.archivedAt()));
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
        LOGGER.log(Level.INFO, "Verified {0} archived high-value seed records.", SeedData.TOTAL_ARCHIVED_ITEMS);
    }

    private boolean reservedIdOwnedBy(Connection conn, String table, int id, String keyColumn, String keyValue) throws SQLException {
        String sql = "SELECT " + keyColumn + " FROM " + table + " WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return !rs.next() || keyValue.equals(rs.getString(1));
            }
        }
    }

    private void upsertCategoryByName(Connection conn, SeedData.SeedCategory category) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO categories (category_name) VALUES (?) " +
                        "ON CONFLICT (category_name) DO UPDATE SET category_name = EXCLUDED.category_name")) {
            stmt.setString(1, category.name());
            stmt.executeUpdate();
        }
    }

    private void upsertUserById(Connection conn, SeedData.SeedUser user) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO users (id, name, email, password, role, student_no, program, section, avatar_path) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, email = EXCLUDED.email, " +
                                "password = EXCLUDED.password, role = EXCLUDED.role, student_no = EXCLUDED.student_no, " +
                        "program = EXCLUDED.program, section = EXCLUDED.section, avatar_path = EXCLUDED.avatar_path")) {
            bindUser(stmt, user, true);
            stmt.executeUpdate();
        }
    }

    private void upsertUserByEmail(Connection conn, SeedData.SeedUser user) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO users (name, email, password, role, student_no, program, section, avatar_path) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (email) DO UPDATE SET name = EXCLUDED.name, password = EXCLUDED.password, " +
                        "role = EXCLUDED.role, student_no = EXCLUDED.student_no, program = EXCLUDED.program, " +
                        "section = EXCLUDED.section, avatar_path = EXCLUDED.avatar_path")) {
            bindUser(stmt, user, false);
            stmt.executeUpdate();
        }
    }

    private void bindUser(PreparedStatement stmt, SeedData.SeedUser user, boolean includeId) throws SQLException {
        int index = 1;
        if (includeId) {
            stmt.setInt(index++, user.id());
        }
        stmt.setString(index++, user.name());
        stmt.setString(index++, user.email());
        stmt.setString(index++, passwordService.encode(user.password()));
        stmt.setString(index++, user.role());
        stmt.setString(index++, user.studentNo());
        stmt.setString(index++, user.program());
        stmt.setString(index++, user.section());
        stmt.setString(index, user.avatarPath());
    }

    private void upsertSeedItem(Connection conn, SeedData.SeedItem item) throws SQLException {
        if (!reservedIdOwnedBy(conn, "items", item.id(), "title", item.title())) {
            LOGGER.log(Level.WARNING, "Preserving non-seed item occupying reserved seed id {0}.", item.id());
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO items (id, title, description, image_path, date_reported, status, location, category_id, reporter_id) " +
                        "VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP), ?, ?, ?, ?) " +
                        "ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, description = EXCLUDED.description, " +
                        "image_path = EXCLUDED.image_path, date_reported = EXCLUDED.date_reported, status = EXCLUDED.status, " +
                        "location = EXCLUDED.location, category_id = EXCLUDED.category_id, reporter_id = EXCLUDED.reporter_id")) {
            stmt.setInt(1, item.id());
            stmt.setString(2, item.title());
            stmt.setString(3, item.description());
            stmt.setString(4, item.imagePath());
            stmt.setTimestamp(5, item.dateReported() == null ? null : Timestamp.valueOf(item.dateReported()));
            stmt.setString(6, item.status());
            stmt.setString(7, item.location());
            stmt.setInt(8, item.categoryId());
            stmt.setInt(9, item.reporterId());
            stmt.executeUpdate();
        }
    }

    private void upsertSeedClaimant(Connection conn, SeedData.SeedClaimant claimant) throws SQLException {
        if (!reservedIdOwnedBy(conn, "claimants", claimant.id(), "id_number", claimant.idNumber())) {
            LOGGER.log(Level.WARNING, "Preserving non-seed claimant occupying reserved seed id {0}.", claimant.id());
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO claimants (id, name, id_number) VALUES (?, ?, ?) " +
                        "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, id_number = EXCLUDED.id_number")) {
            stmt.setInt(1, claimant.id());
            stmt.setString(2, claimant.name());
            stmt.setString(3, claimant.idNumber());
            stmt.executeUpdate();
        }
    }

    private void upsertSeedClaim(Connection conn, SeedData.SeedClaim claim) throws SQLException {
        if (!reservedIdOwnedBy(conn, "claims", claim.id(), "item_id", String.valueOf(claim.itemId()))) {
            LOGGER.log(Level.WARNING, "Preserving non-seed claim occupying reserved seed id {0}.", claim.id());
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO claims (id, item_id, claimant_id, claim_date) VALUES (?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP)) " +
                        "ON CONFLICT (id) DO UPDATE SET item_id = EXCLUDED.item_id, claimant_id = EXCLUDED.claimant_id, " +
                        "claim_date = EXCLUDED.claim_date")) {
            stmt.setInt(1, claim.id());
            stmt.setInt(2, claim.itemId());
            stmt.setInt(3, claim.claimantId());
            stmt.setTimestamp(4, claim.claimDate() == null ? null : Timestamp.valueOf(claim.claimDate()));
            stmt.executeUpdate();
        }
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
