package org.example.lfrs_group_4_oop.architecture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("regression")
class LegacyPackageMigrationTest {
    private static final List<Path> SOURCE_ROOTS = List.of(
            Path.of("src/main/java/org/example/lfrs_group_4_oop"),
            Path.of("src/test/java/org/example/lfrs_group_4_oop")
    );
    private static final List<Path> RETIRED_MAIN_DIRECTORIES = List.of(
            Path.of("src/main/java/org/example/lfrs_group_4_oop/controller"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/dao"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/database"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/dto"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/entity"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/exception"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/model"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/repository"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/service"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/util"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/validator"),
            Path.of("src/main/java/org/example/lfrs_group_4_oop/config")
    );
    private static final List<String> RETIRED_PACKAGES = List.of(
            "org.example.lfrs_group_4_oop.model",
            "org.example.lfrs_group_4_oop.service",
            "org.example.lfrs_group_4_oop.controller",
            "org.example.lfrs_group_4_oop.dao",
            "org.example.lfrs_group_4_oop.database",
            "org.example.lfrs_group_4_oop.dto",
            "org.example.lfrs_group_4_oop.entity",
            "org.example.lfrs_group_4_oop.exception",
            "org.example.lfrs_group_4_oop.repository",
            "org.example.lfrs_group_4_oop.util",
            "org.example.lfrs_group_4_oop.validator",
            "org.example.lfrs_group_4_oop.config"
    );

    @Test
    void sourceTreeContainsNoRetiredBackendPackagesOrFolders() throws IOException {
        assertTrue(RETIRED_MAIN_DIRECTORIES.stream().noneMatch(Files::exists),
                () -> "Retired backend directories still exist: " + RETIRED_MAIN_DIRECTORIES.stream()
                        .filter(Files::exists)
                        .toList());

        List<Path> legacySources = SOURCE_ROOTS.stream()
                .flatMap(root -> {
                    try (var stream = Files.walk(root)) {
                        return stream.filter(path -> path.toString().endsWith(".java")).toList().stream();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .filter(path -> {
                    try {
                        String packageName = readPackageName(path);
                        return RETIRED_PACKAGES.contains(packageName);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());

        assertTrue(legacySources.isEmpty(), () -> "Legacy package sources remain: " + legacySources);
    }

    private String readPackageName(Path source) throws IOException {
        for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ")) {
                return trimmed.substring("package ".length(), trimmed.length() - 1);
            }
        }
        return "";
    }
}
