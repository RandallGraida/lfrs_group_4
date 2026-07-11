package org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Single source of truth for deterministic demo seed data used by SQLite and PostgreSQL.
 */
public final class SeedData {

    public static final int TOTAL_USERS = 9;
    public static final int TOTAL_CATEGORIES = 5;
    public static final int FIRST_HISTORICAL_ITEM_ID = 11;
    public static final int ORIGINAL_CLAIMANT_ID = 1;
    public static final int ORIGINAL_CLAIM_ID = 1;
    public static final int TOTAL_ARCHIVED_ITEMS = 10;
    public static final long RANDOM_SEED = 42L;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SeedData() {
        // Utility class
    }

    public static List<SeedUser> users(String adminName, String adminEmail, String adminPassword, String adminAvatar) {
        return List.of(
                new SeedUser(1, adminName, adminEmail, adminPassword, "Administrator", "ADMIN-001", "ADMIN", "001", adminAvatar),
                new SeedUser(2, "John Doe", "john.doe@example.com", adminPassword, "Standard User", "2023-00001", "BSIT", "3A", null),
                new SeedUser(3, "Jane Smith", "jane.smith@example.com", adminPassword, "Standard User", "2023-00002", "BSCS", "2B", null),
                new SeedUser(4, "Carlos Reyes", "carlos.reyes@example.com", adminPassword, "Standard User", "2022-00010", "BSIT", "4A", null),
                new SeedUser(5, "Maria Santos", "maria.santos@example.com", adminPassword, "Standard User", "2023-00015", "BSCS", "1A", null),
                new SeedUser(6, "Ahmed Khan", "ahmed.khan@example.com", adminPassword, "Standard User", "2022-00022", "BSBA", "2C", null),
                new SeedUser(7, "Sofia Cruz", "sofia.cruz@example.com", adminPassword, "Standard User", "2024-00003", "BSA", "1B", null),
                new SeedUser(8, "David Park", "david.park@example.com", adminPassword, "Standard User", "2023-00030", "BSIT", "2A", null),
                new SeedUser(9, "Elena Rivera", "elena.rivera@example.com", adminPassword, "Standard User", "2024-00008", "BSCS", "3B", null)
        );
    }

    public static List<SeedCategory> categories() {
        return List.of(
                new SeedCategory(1, "Electronics"),
                new SeedCategory(2, "Documents"),
                new SeedCategory(3, "Personal Items"),
                new SeedCategory(4, "Others"),
                new SeedCategory(5, "Clothing")
        );
    }

    public static List<SeedItem> originalItems() {
        return List.of(
                new SeedItem(1, "Lost iPhone 13", "i remember this was lost on my seat at the airport at 3pm", null, null, "Lost", "Airport", 1, 2),
                new SeedItem(2, "Found MacBook Pro", "Silver MacBook Pro found near the cafeteria entrance. Seems to have a custom sticker on the back.", null, null, "Found", "Cafeteria", 1, 3),
                new SeedItem(3, "Lost Blue Wallet", "Blue leather wallet containing some cash and student ID. I lost it after my workout session.", null, null, "Lost", "Gym", 3, 3),
                new SeedItem(4, "Found Keys", "A set of keys with a red Lego keychain. Found them on the ground in the parking lot.", null, null, "Found", "Parking Lot", 4, 1),
                new SeedItem(5, "Claimed Passport", "International Passport. I left it at the student center while filling out forms.", null, null, "Claimed", "Student Center", 2, 1),
                new SeedItem(6, "Lost Water Bottle", "Black insulated water bottle. Left it on the desk in Room 302.", null, null, "Lost", "Room 302", 4, 2),
                new SeedItem(7, "Found Calculator", "Scientific Calculator found on a desk in the science lab.", null, null, "Found", "Science Lab", 1, 1),
                new SeedItem(8, "Claimed ID Card", "Student ID Card. Dropped it near the Admin Office.", null, null, "Claimed", "Admin Office", 2, 3),
                new SeedItem(9, "Lost Umbrella", "Black folding umbrella. Forgotten near the main gate when it stopped raining.", null, null, "Lost", "Main Gate", 4, 2),
                new SeedItem(10, "Found Earbuds", "White wireless earbuds found on a table in the library reading room.", null, null, "Found", "Library", 1, 3)
        );
    }

    public static SeedClaimant originalClaimant() {
        return new SeedClaimant(ORIGINAL_CLAIMANT_ID, "Alice Brown", "ID123456");
    }

    public static SeedClaim originalClaim() {
        return new SeedClaim(ORIGINAL_CLAIM_ID, 5, ORIGINAL_CLAIMANT_ID, null);
    }

    public static List<SeedArchivedItem> archivedItems() {
        return List.of(
                new SeedArchivedItem(900001, "Archived iPhone 8", "Black iPhone 8 in a clear case with a cracked lower corner.",
                        null, LocalDateTime.of(2018, 2, 12, 14, 30), "Lost", "Main Library",
                        "Electronics", "John Doe", true, LocalDateTime.of(2023, 2, 13, 9, 0)),
                new SeedArchivedItem(900002, "Archived Samsung Galaxy S9", "Blue Samsung Galaxy S9 with a faded asset sticker on the back.",
                        null, LocalDateTime.of(2018, 8, 24, 11, 15), "Lost", "Engineering Building",
                        "Electronics", "Jane Smith", true, LocalDateTime.of(2023, 8, 25, 9, 15)),
                new SeedArchivedItem(900003, "Archived Birth Certificate", "Original PSA birth certificate stored in a brown document envelope.",
                        null, LocalDateTime.of(2019, 1, 18, 10, 5), "Lost", "Registrar Office",
                        "Documents", "Carlos Reyes", true, LocalDateTime.of(2024, 1, 19, 8, 45)),
                new SeedArchivedItem(900004, "Archived Student ID Card", "PUP student identification card with an older maroon lanyard.",
                        null, LocalDateTime.of(2019, 4, 3, 16, 40), "Lost", "Cafeteria",
                        "Documents", "Maria Santos", true, LocalDateTime.of(2024, 4, 4, 10, 0)),
                new SeedArchivedItem(900005, "Archived National ID", "Philippine national ID found inside a transparent card sleeve.",
                        null, LocalDateTime.of(2019, 7, 29, 13, 20), "Lost", "Student Center",
                        "Documents", "Ahmed Khan", true, LocalDateTime.of(2024, 7, 30, 9, 30)),
                new SeedArchivedItem(900006, "Archived Philippine Passport", "Expired Philippine passport in a navy protective cover.",
                        null, LocalDateTime.of(2019, 10, 14, 15, 50), "Lost", "Admin Office",
                        "Documents", "Sofia Cruz", true, LocalDateTime.of(2024, 10, 15, 8, 30)),
                new SeedArchivedItem(900007, "Archived Driver's License", "Non-professional driver's license kept in a black card holder.",
                        null, LocalDateTime.of(2020, 1, 9, 12, 10), "Lost", "Parking Lot A",
                        "Documents", "David Park", true, LocalDateTime.of(2025, 1, 10, 9, 10)),
                new SeedArchivedItem(900008, "Archived Professional License", "PRC professional identification card in a red sleeve.",
                        null, LocalDateTime.of(2020, 3, 2, 9, 35), "Lost", "Science Building",
                        "Documents", "Elena Rivera", true, LocalDateTime.of(2025, 3, 3, 8, 55)),
                new SeedArchivedItem(900009, "Archived Medical Certificate", "Signed medical certificate with an embossed clinic seal.",
                        null, LocalDateTime.of(2020, 5, 21, 14, 0), "Lost", "University Clinic",
                        "Documents", "John Doe", true, LocalDateTime.of(2025, 5, 22, 9, 20)),
                new SeedArchivedItem(900010, "Archived Land Title Copy", "Certified true copy of a land title in a sealed document folder.",
                        null, LocalDateTime.of(2020, 6, 10, 10, 25), "Lost", "Main Gate",
                        "Others", "Jane Smith", true, LocalDateTime.of(2025, 6, 11, 8, 40))
        );
    }

    public static GeneratedSeed generatedHistoricalItems() {
        List<SeedItem> items = new ArrayList<>();
        List<SeedClaimant> claimants = new ArrayList<>();
        List<SeedClaim> claims = new ArrayList<>();
        Random random = new Random(RANDOM_SEED);
        String[] titles = itemTitles();
        String[] descriptions = itemDescriptions();
        String[] locations = locations();
        YearMonth current = YearMonth.of(2021, 5);
        YearMonth end = YearMonth.of(2026, 5);
        int itemId = FIRST_HISTORICAL_ITEM_ID;
        int claimantId = 2;
        int claimId = 2;

        while (!current.isAfter(end)) {
            int itemsThisMonth = calculateMonthlyItemCount(current, random);
            for (int i = 0; i < itemsThisMonth; i++) {
                LocalDateTime dateReported = generateRandomDate(current, random);
                int titleIdx = random.nextInt(titles.length);
                String status = pickWeightedStatus(current, random);
                int locationIdx = random.nextInt(locations.length);
                int categoryId = 1 + random.nextInt(TOTAL_CATEGORIES);
                int reporterId = 1 + random.nextInt(TOTAL_USERS);

                items.add(new SeedItem(
                        itemId,
                        titles[titleIdx],
                        descriptions[titleIdx],
                        null,
                        dateReported,
                        status,
                        locations[locationIdx],
                        categoryId,
                        reporterId));

                if ("Claimed".equals(status)) {
                    SeedClaimant claimant = generatedClaimant(claimantId, random);
                    claimants.add(claimant);
                    claims.add(new SeedClaim(claimId, itemId, claimant.id(), dateReported));
                    claimantId++;
                    claimId++;
                }
                itemId++;
            }
            current = current.plusMonths(1);
        }
        return new GeneratedSeed(List.copyOf(items), List.copyOf(claimants), List.copyOf(claims));
    }

    public static String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_FMT);
    }

    private static SeedClaimant generatedClaimant(int claimantId, Random random) {
        String[] firstNames = {"Miguel", "Anna", "Leo", "Clara", "James", "Yuki", "Omar", "Priya", "Nathan", "Lisa",
                "Kevin", "Mei", "Roberto", "Hannah", "Sam", "Diana", "Felix", "Grace", "Amir", "Chloe"};
        String[] lastNames = {"Garcia", "Lee", "Torres", "Nguyen", "Williams", "Tanaka", "Hassan", "Sharma", "Chen", "Martin",
                "Brown", "Kim", "Santos", "Miller", "Davis", "Lopez", "Wang", "Taylor", "Ali", "Anderson"};
        return new SeedClaimant(
                claimantId,
                firstNames[random.nextInt(firstNames.length)] + " " + lastNames[random.nextInt(lastNames.length)],
                String.format("ID%06d", 100000 + claimantId));
    }

    private static int calculateMonthlyItemCount(YearMonth month, Random random) {
        int base = 8 + random.nextInt(5);
        int monthVal = month.getMonthValue();
        if (monthVal == 6 || monthVal == 9 || monthVal == 12) {
            base += 3 + random.nextInt(3);
        } else if (monthVal == 4 || monthVal == 8) {
            base -= 2 + random.nextInt(2);
        }
        return Math.max(5, base);
    }

    private static LocalDateTime generateRandomDate(YearMonth month, Random random) {
        return LocalDateTime.of(
                month.getYear(),
                month.getMonthValue(),
                1 + random.nextInt(28),
                7 + random.nextInt(15),
                random.nextInt(60),
                random.nextInt(60));
    }

    private static String pickWeightedStatus(YearMonth month, Random random) {
        YearMonth now = YearMonth.of(2026, 5);
        long monthsAgo = ChronoUnit.MONTHS.between(month, now);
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

    private static String[] itemTitles() {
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

    private static String[] itemDescriptions() {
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

    private static String[] locations() {
        return new String[] {
                "Main Library", "Cafeteria", "Student Center", "Gymnasium", "Parking Lot A", "Parking Lot B",
                "Science Building", "Engineering Building", "Admin Office", "Room 201", "Room 302", "Room 405",
                "Computer Lab 1", "Computer Lab 2", "Auditorium", "Main Gate", "Registrar Office", "PE Field",
                "Swimming Pool Area", "Outdoor Court"
        };
    }

    public record SeedUser(int id, String name, String email, String password, String role,
                           String studentNo, String program, String section, String avatarPath) {}

    public record SeedCategory(int id, String name) {}

    public record SeedItem(int id, String title, String description, String imagePath, LocalDateTime dateReported,
                           String status, String location, int categoryId, int reporterId) {}

    public record SeedClaimant(int id, String name, String idNumber) {}

    public record SeedClaim(int id, int itemId, int claimantId, LocalDateTime claimDate) {}

    public record SeedArchivedItem(int originalItemId, String title, String description, String imagePath,
                                   LocalDateTime dateReported, String status, String location, String categoryName,
                                   String reporterName, boolean highValue, LocalDateTime archivedAt) {}

    public record GeneratedSeed(List<SeedItem> items, List<SeedClaimant> claimants, List<SeedClaim> claims) {}
}
