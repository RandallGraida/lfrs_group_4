package org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages database connections and initialization for the LFRS application using SQLite.
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DATABASE_URL = "jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db";
    private DatabaseManager() {
        // Utility class
    }

    /**
     * Establishes a connection to the SQLite database.
     * Enforces foreign key constraints for data integrity.
     * @return A Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        // Ensure the parent directory for the database file exists
        String path = "src/main/resources/org/example/lfrs_group_4_oop/database";
        java.io.File dir = new java.io.File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        Connection conn = DriverManager.getConnection(DATABASE_URL);
        // Enable Foreign Key enforcement for this connection
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Initializes the database by creating necessary tables if they do not exist.
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            createTables(stmt);
            seedUsers(stmt);
            seedCategories(stmt);
            seedOriginalItems(stmt);
            seedOriginalClaimant(stmt);
            seedOriginalClaim(stmt);
            stmt.executeBatch();

            // Generate 5 years of historical data
            seedHistoricalItems(conn);

            // Schema Migrations
            ensureItemsTitleColumnExists(conn);
            ensureUsersAvatarColumnExists(conn);
            migrateRetentionSchema(conn);
            seedArchivedItems(conn);

            LOGGER.info("Database initialized and seeded successfully.");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error initializing database", e);
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Table creation
    // ──────────────────────────────────────────────────────────────────

    private static void createTables(Statement stmt) throws SQLException {
        String[] tableCreationQueries = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT DEFAULT 'Standard User'," +
                "student_no TEXT," +
                "program TEXT," +
                "section TEXT," +
                "avatar_path TEXT" +
            ");",

            "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_name TEXT UNIQUE NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "description TEXT NOT NULL," +
                "image_path TEXT," +
                "date_reported DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "status TEXT NOT NULL," +
                "location TEXT," +
                "category_id INTEGER," +
                "reporter_id INTEGER," +
                "is_high_value BOOLEAN," +
                "FOREIGN KEY (category_id) REFERENCES categories (id)," +
                "FOREIGN KEY (reporter_id) REFERENCES users (id)" +
            ");",

            "CREATE TABLE IF NOT EXISTS claimants (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "id_number TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS claims (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "item_id INTEGER," +
                "claimant_id INTEGER," +
                "claim_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (item_id) REFERENCES items (id)," +
                "FOREIGN KEY (claimant_id) REFERENCES claimants (id)" +
            ");"
        };

        for (String query : tableCreationQueries) {
            stmt.addBatch(query);
        }
    }

    private static void migrateRetentionSchema(Connection conn) throws SQLException {
        boolean hasHighValue = false;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(items)")) {
            while (rs.next()) {
                hasHighValue |= "is_high_value".equalsIgnoreCase(rs.getString("name"));
            }
        }
        try (Statement stmt = conn.createStatement()) {
            if (!hasHighValue) {
                stmt.execute("ALTER TABLE items ADD COLUMN is_high_value BOOLEAN");
            }
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS archived_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        original_item_id INTEGER UNIQUE NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        image_path TEXT,
                        date_reported DATETIME NOT NULL,
                        status TEXT NOT NULL,
                        location TEXT,
                        category_name TEXT,
                        reporter_name TEXT,
                        is_high_value BOOLEAN NOT NULL,
                        archived_at DATETIME NOT NULL
                    )
                    """);
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_retention ON items(status, date_reported, is_high_value)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_archived_items_archived_at ON archived_items(archived_at)");
            migrateCategories(stmt);
            classifyExistingItems(stmt);
        }
    }

    private static void migrateCategories(Statement stmt) throws SQLException {
        stmt.execute("INSERT OR IGNORE INTO categories(category_name) VALUES ('Others')");
        stmt.execute("""
                UPDATE items SET category_id=(SELECT id FROM categories WHERE category_name='Others' LIMIT 1)
                WHERE category_id IN (
                    SELECT id FROM categories WHERE category_name IN
                    ('Other','Bags & Accessories','Books & Notebooks','Sport Equipment','Sports Equipment','Test Category')
                )
                """);
        stmt.execute("""
                DELETE FROM categories WHERE category_name IN
                ('Other','Bags & Accessories','Books & Notebooks','Sport Equipment','Sports Equipment','Test Category')
                """);
    }

    private static void classifyExistingItems(Statement stmt) throws SQLException {
        stmt.execute("UPDATE items SET is_high_value=0 WHERE status <> 'Lost' AND is_high_value IS NULL");
        stmt.execute("""
                UPDATE items SET is_high_value=1
                WHERE status='Lost' AND is_high_value IS NULL AND (
                    LOWER(title || ' ' || description) LIKE '%phone%' OR
                    LOWER(title || ' ' || description) LIKE '%iphone%' OR
                    LOWER(title || ' ' || description) LIKE '%passport%' OR
                    LOWER(title || ' ' || description) LIKE '%birth certificate%' OR
                    LOWER(title || ' ' || description) LIKE '%national id%' OR
                    LOWER(title || ' ' || description) LIKE '%student id%' OR
                    LOWER(title || ' ' || description) LIKE '%license%' OR
                    LOWER(title || ' ' || description) LIKE '%certificate%'
                )
                """);
        stmt.execute("""
                UPDATE items SET is_high_value=0
                WHERE status='Lost' AND is_high_value IS NULL AND (
                    LOWER(title || ' ' || description) LIKE '%umbrella%' OR
                    LOWER(title || ' ' || description) LIKE '%water bottle%' OR
                    LOWER(title || ' ' || description) LIKE '%notebook%' OR
                    LOWER(title || ' ' || description) LIKE '%shirt%'
                )
                """);
    }

    private static void seedArchivedItems(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO archived_items
                (original_item_id, title, description, image_path, date_reported, status, location,
                 category_name, reporter_name, is_high_value, archived_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(original_item_id) DO NOTHING
                """;
        try (java.sql.PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (SeedData.SeedArchivedItem item : SeedData.archivedItems()) {
                stmt.setInt(1, item.originalItemId());
                stmt.setString(2, item.title());
                stmt.setString(3, item.description());
                stmt.setString(4, item.imagePath());
                stmt.setString(5, SeedData.formatDate(item.dateReported()));
                stmt.setString(6, item.status());
                stmt.setString(7, item.location());
                stmt.setString(8, item.categoryName());
                stmt.setString(9, item.reporterName());
                stmt.setBoolean(10, item.highValue());
                stmt.setString(11, SeedData.formatDate(item.archivedAt()));
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // User seeding (IDs 1–9)
    // ──────────────────────────────────────────────────────────────────

    private static void seedUsers(Statement stmt) throws SQLException {
        for (SeedData.SeedUser user : SeedData.users("Randall Graida", "randall.graida@gmail.com", "randall123", null)) {
            stmt.addBatch(String.format(
                    "INSERT INTO users (id, name, email, password, role, student_no, program, section, avatar_path) " +
                            "VALUES (%d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', %s) " +
                            "ON CONFLICT(id) DO UPDATE SET name = excluded.name, email = excluded.email, " +
                            "password = excluded.password, role = excluded.role, student_no = excluded.student_no, " +
                            "program = excluded.program, section = excluded.section, avatar_path = excluded.avatar_path;",
                    user.id(), escapeSql(user.name()), escapeSql(user.email()), escapeSql(user.password()),
                    escapeSql(user.role()), escapeSql(user.studentNo()), escapeSql(user.program()),
                    escapeSql(user.section()), sqlLiteral(user.avatarPath())));
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Category seeding (IDs 1–8)
    // ──────────────────────────────────────────────────────────────────

    private static void seedCategories(Statement stmt) throws SQLException {
        for (SeedData.SeedCategory category : SeedData.categories()) {
            stmt.addBatch(String.format(
                    "UPDATE categories SET category_name = category_name || ' (user ' || id || ')' " +
                            "WHERE category_name = '%s' AND id <> %d;",
                    escapeSql(category.name()), category.id()));
            stmt.addBatch(String.format(
                    "INSERT OR IGNORE INTO categories (id, category_name) VALUES (%d, '%s');",
                    category.id(), escapeSql(category.name())));
            stmt.addBatch(String.format(
                    "UPDATE categories SET category_name = '%s' WHERE id = %d;",
                    escapeSql(category.name()), category.id()));
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Original 10 seed items (preserved exactly)
    // ──────────────────────────────────────────────────────────────────

    private static void seedOriginalItems(Statement stmt) throws SQLException {
        for (SeedData.SeedItem item : SeedData.originalItems()) {
            stmt.addBatch(seedItemSql(item));
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Original claimant & claim (preserved exactly)
    // ──────────────────────────────────────────────────────────────────

    private static void seedOriginalClaimant(Statement stmt) throws SQLException {
        SeedData.SeedClaimant claimant = SeedData.originalClaimant();
        stmt.addBatch(String.format(
                "INSERT INTO claimants (id, name, id_number) VALUES (%d, '%s', '%s') " +
                        "ON CONFLICT(id) DO UPDATE SET name = excluded.name, id_number = excluded.id_number;",
                claimant.id(), escapeSql(claimant.name()), escapeSql(claimant.idNumber())));
    }

    private static void seedOriginalClaim(Statement stmt) throws SQLException {
        SeedData.SeedClaim claim = SeedData.originalClaim();
        stmt.addBatch(String.format(
                "INSERT INTO claims (id, item_id, claimant_id, claim_date) VALUES (%d, %d, %d, CURRENT_TIMESTAMP) " +
                        "ON CONFLICT(id) DO UPDATE SET item_id = excluded.item_id, claimant_id = excluded.claimant_id;",
                claim.id(), claim.itemId(), claim.claimantId()));
    }

    // ──────────────────────────────────────────────────────────────────
    // 5-year historical data generation
    // ──────────────────────────────────────────────────────────────────

    /**
     * Generates ~600 items spanning May 2021 – May 2026 with realistic variation.
     * Uses a fixed random seed for deterministic, reproducible output.
     */
    private static void seedHistoricalItems(Connection conn) throws SQLException {
        SeedData.GeneratedSeed seed = SeedData.generatedHistoricalItems();
        try (Statement stmt = conn.createStatement()) {
            for (SeedData.SeedItem item : seed.items()) {
                stmt.addBatch(seedItemSql(item));
            }
            for (SeedData.SeedClaimant claimant : seed.claimants()) {
                stmt.addBatch(String.format(
                        "INSERT OR IGNORE INTO claimants (id, name, id_number) VALUES (%d, '%s', '%s');",
                        claimant.id(), escapeSql(claimant.name()), escapeSql(claimant.idNumber())));
            }
            for (SeedData.SeedClaim claim : seed.claims()) {
                stmt.addBatch(String.format(
                        "INSERT OR IGNORE INTO claims (id, item_id, claimant_id, claim_date) VALUES (%d, %d, %d, '%s');",
                        claim.id(), claim.itemId(), claim.claimantId(), SeedData.formatDate(claim.claimDate())));
            }
            stmt.executeBatch();
        }

        LOGGER.log(Level.INFO, "Seeded {0} historical items spanning 5 years.", seed.items().size());
    }

    /**
     * Checks if historical item data (ID > 10) already exists to avoid re-seeding.
     */
    private static boolean historicalDataExists(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM items WHERE id > 10")) {
            return rs.next() && rs.getInt(1) > 500;
        }
    }

    /**
     * Escapes single quotes in SQL string literals.
     */
    private static String escapeSql(String value) {
        return value.replace("'", "''");
    }

    private static String sqlLiteral(String value) {
        return value == null ? "NULL" : "'" + escapeSql(value) + "'";
    }

    private static String seedItemSql(SeedData.SeedItem item) {
        return String.format(
                "INSERT INTO items (id, title, description, image_path, date_reported, status, location, category_id, reporter_id) " +
                        "VALUES (%d, '%s', '%s', %s, %s, '%s', '%s', %d, %d) " +
                        "ON CONFLICT(id) DO UPDATE SET title = excluded.title, description = excluded.description, " +
                        "image_path = excluded.image_path, date_reported = excluded.date_reported, status = excluded.status, " +
                        "location = excluded.location, category_id = excluded.category_id, reporter_id = excluded.reporter_id;",
                item.id(), escapeSql(item.title()), escapeSql(item.description()), sqlLiteral(item.imagePath()),
                item.dateReported() == null ? "CURRENT_TIMESTAMP" : sqlLiteral(SeedData.formatDate(item.dateReported())),
                escapeSql(item.status()), escapeSql(item.location()), item.categoryId(), item.reporterId());
    }

    // ──────────────────────────────────────────────────────────────────
    // Data pools for realistic item generation
    // ──────────────────────────────────────────────────────────────────

    private static String[] getItemTitles() {
        return new String[] {
            // Electronics (category 1)
            "iPhone with Cracked Screen",
            "Samsung Galaxy Phone",
            "Wireless Bluetooth Headphones",
            "iPad Mini",
            "USB Flash Drive 32GB",
            "Laptop Charger",
            "Apple Watch",
            "Power Bank",
            // Documents (category 2)
            "Student ID Card",
            "National ID",
            "Class Schedule Printout",
            "Library Card",
            "Medical Certificate",
            "Enrollment Form",
            // Personal Items (category 3)
            "Black Leather Wallet",
            "Brown Bifold Wallet",
            "Prescription Eyeglasses",
            "House Keys with Keychain",
            "Car Key Fob",
            "Stainless Steel Water Bottle",
            "Tumbler with Sticker",
            "Folding Umbrella",
            // Other (category 4)
            "Transparent Pencil Case",
            "Scientific Calculator",
            "Art Supplies Pouch",
            "USB-C Dongle",
            "Lunch Box Container",
            // Clothing (category 5)
            "Blue Denim Jacket",
            "Black Hoodie",
            "White Lab Coat",
            "PE Uniform Shirt",
            "Gray Beanie Hat",
            // Bags & Accessories (category 6)
            "Black Backpack",
            "Canvas Tote Bag",
            "Sling Bag with Patches",
            "Laptop Sleeve",
            "Drawstring Gym Bag",
            // Books & Notebooks (category 7)
            "Calculus Textbook",
            "Blue Spiral Notebook",
            "Java Programming Book",
            "Chemistry Lab Manual",
            "Brown Leather Journal",
            // Sports Equipment (category 8)
            "Badminton Racket",
            "Basketball",
            "Yoga Mat",
            "Swimming Goggles",
            "Tennis Ball Can"
        };
    }

    private static String[] getItemDescriptions() {
        return new String[] {
            // Electronics
            "An iPhone with a visibly cracked screen and a blue silicone case. Found near the entrance.",
            "A Samsung Galaxy phone with a transparent case. The lock screen shows a beach wallpaper.",
            "Over-ear wireless headphones, black with silver accents. Found resting on a bench.",
            "A space gray iPad Mini with a folding keyboard case attached to it.",
            "A black SanDisk 32GB USB flash drive found plugged into a library computer.",
            "A white laptop charger with USB-C connector, possibly for a MacBook.",
            "A silver Apple Watch with a navy blue sport band. Found on a bathroom counter.",
            "A 10000mAh white power bank with a short charging cable attached.",
            // Documents
            "A PUP student ID card. The name and photo are partially visible.",
            "A national ID card found tucked between seat cushions in the lobby.",
            "A printed class schedule for the current semester, folded in half.",
            "A library borrowing card with several stamps. Found on the returns desk.",
            "A medical certificate from the university clinic, dated recently.",
            "An enrollment form with personal details filled out. Found near the registrar.",
            // Personal Items
            "A black leather wallet with a few cards and some cash inside.",
            "A brown bifold wallet with a Velcro closure. Contains a student ID.",
            "Prescription eyeglasses with black rectangular frames in a hard case.",
            "A set of house keys on a ring with a small plush bear keychain.",
            "A silver car key fob for a Toyota. Found on the ground near the parking area.",
            "A stainless steel insulated water bottle, matte black finish.",
            "A clear tumbler with assorted anime stickers on it. Still has liquid inside.",
            "A compact folding umbrella, dark navy blue. Left hanging on a chair.",
            // Other
            "A transparent zippered pencil case containing pens, highlighters, and an eraser.",
            "A Casio scientific calculator, model fx-991ES. Found on a classroom desk.",
            "A small pouch filled with colored pencils, markers, and a glue stick.",
            "A silver USB-C to HDMI dongle. Found near the projector setup area.",
            "A rectangular lunch box container with a blue lid, still sealed.",
            // Clothing
            "A blue denim jacket, size medium, with a small embroidered flower on the collar.",
            "A plain black hoodie, size large, left draped over a chair in the study hall.",
            "A white lab coat with a name stitched on the pocket. Found in the science building.",
            "A maroon PE uniform shirt with the university logo, size small.",
            "A gray knitted beanie hat found on the floor near the main staircase.",
            // Bags & Accessories
            "A black JanSport backpack with a water bottle pocket. Contains a notebook inside.",
            "A beige canvas tote bag with a 'Save the Earth' print. Found hanging on a hook.",
            "A dark green sling bag covered in travel patches. Found near the coffee shop.",
            "A padded 14-inch laptop sleeve, gray neoprene material.",
            "A red drawstring gym bag with a white Nike logo, containing gym clothes.",
            // Books & Notebooks
            "A hardcover Calculus textbook by Stewart, 8th edition. Has highlighting inside.",
            "A blue spiral-bound notebook with course notes written in neat handwriting.",
            "A 'Head First Java' programming book with sticky notes marking several chapters.",
            "A chemistry lab manual with the student name written on the cover.",
            "A brown leather-bound journal with lined pages, about half filled with writing.",
            // Sports Equipment
            "A Yonex badminton racket with a torn grip, stored in a cloth cover.",
            "An orange Molten basketball, slightly deflated. Found on the outdoor court.",
            "A rolled-up purple yoga mat with a carrying strap. Left in the multipurpose hall.",
            "A pair of Speedo swimming goggles with tinted lenses, found in the locker room.",
            "A sealed can of three Penn tennis balls, left on a bench near the tennis court."
        };
    }

    private static String[] getLocations() {
        return new String[] {
            "Main Library",
            "Cafeteria",
            "Student Center",
            "Gymnasium",
            "Parking Lot A",
            "Parking Lot B",
            "Science Building",
            "Engineering Building",
            "Admin Office",
            "Room 201",
            "Room 302",
            "Room 405",
            "Computer Lab 1",
            "Computer Lab 2",
            "Auditorium",
            "Main Gate",
            "Registrar Office",
            "PE Field",
            "Swimming Pool Area",
            "Outdoor Court"
        };
    }

    // ──────────────────────────────────────────────────────────────────
    // Schema migrations
    // ──────────────────────────────────────────────────────────────────

    private static void ensureUsersAvatarColumnExists(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(users)")) {

            boolean hasAvatar = false;
            while (rs.next()) {
                if ("avatar_path".equalsIgnoreCase(rs.getString("name"))) {
                    hasAvatar = true;
                    break;
                }
            }

            if (!hasAvatar) {
                LOGGER.info("Migrating database: Adding 'avatar_path' column to 'users' table.");
                stmt.execute("ALTER TABLE users ADD COLUMN avatar_path TEXT");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error migrating database schema (users)", e);
        }
    }

    private static void ensureItemsTitleColumnExists(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(items)")) {

            boolean hasTitle = false;
            while (rs.next()) {
                if ("title".equalsIgnoreCase(rs.getString("name"))) {
                    hasTitle = true;
                    break;
                }
            }

            if (!hasTitle) {
                LOGGER.info("Migrating database: Adding 'title' column to 'items' table.");
                stmt.execute("ALTER TABLE items ADD COLUMN title TEXT NOT NULL DEFAULT 'No Title'");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error migrating database schema", e);
        }
    }
}
