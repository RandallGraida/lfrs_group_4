package org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseSeederTest {

    @Test
    void seedsPostgresOnlyWhenExplicitlyEnabledOutsideTheTestProfile() {
        assertTrue(DatabaseSeeder.shouldSeedPostgresDatabase(
                new String[] {"dev"},
                "jdbc:postgresql://localhost:5432/lfrs",
                true));

        assertFalse(DatabaseSeeder.shouldSeedPostgresDatabase(
                new String[] {"prod"},
                "jdbc:postgresql://localhost:5432/lfrs",
                false));

        assertFalse(DatabaseSeeder.shouldSeedPostgresDatabase(
                new String[] {"test"},
                "jdbc:postgresql://localhost:5432/lfrs",
                true));

        assertFalse(DatabaseSeeder.shouldSeedPostgresDatabase(
                new String[] {"dev"},
                "jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
                true));
    }

    @Test
    void seedsSqliteOnlyWhenDatasourceIsSqliteAndTestProfileIsInactive() {
        assertTrue(DatabaseSeeder.shouldSeedSqliteDatabase(
                new String[] {"dev"},
                "jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db"));

        assertFalse(DatabaseSeeder.shouldSeedSqliteDatabase(
                new String[] {"test"},
                "jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db"));

        assertFalse(DatabaseSeeder.shouldSeedSqliteDatabase(
                new String[] {"dev"},
                "jdbc:postgresql://localhost:5432/lfrs"));
    }
}
