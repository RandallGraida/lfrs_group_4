package org.example.lfrs_group_4_oop.architecture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.fail;

@Tag("regression")
class LayerBoundaryTest {
    private static final Path SOURCE_ROOT = Path.of("src/main/java/org/example/lfrs_group_4_oop");
    private static final String ROOT_PACKAGE = "org.example.lfrs_group_4_oop";

    @Test
    void featurePackagesDoNotReachIntoWebOrPersistenceInternals() throws IOException {
        assertNoForbiddenImports(Map.of(
                "feature.identity", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.items", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.claims", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.reporting", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.ai", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.shared.api.web", Set.of(".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.shared.api.persistence.repository", Set.of(".feature.shared.api.web.", ".feature.shared.api.persistence.dao.", ".feature.shared.api.persistence.database."),
                "feature.shared.api.persistence.dao", Set.of(".feature.shared.api.web."),
                "feature.shared.api.persistence.database", Set.of(".feature.shared.api.web.")
        ));
    }

    @Test
    void noLegacyBackendPackagesRemain() throws IOException {
        List<Path> sources;
        try (var stream = Files.walk(SOURCE_ROOT)) {
            sources = stream
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<String> legacyPackages = sources.stream()
                .map(this::readPackageNameUnchecked)
                .filter(packageName -> packageName.equals(ROOT_PACKAGE + ".model")
                        || packageName.equals(ROOT_PACKAGE + ".service")
                        || packageName.equals(ROOT_PACKAGE + ".controller")
                        || packageName.equals(ROOT_PACKAGE + ".dao")
                        || packageName.equals(ROOT_PACKAGE + ".database")
                        || packageName.equals(ROOT_PACKAGE + ".dto")
                        || packageName.equals(ROOT_PACKAGE + ".entity")
                        || packageName.equals(ROOT_PACKAGE + ".exception")
                        || packageName.equals(ROOT_PACKAGE + ".repository")
                        || packageName.equals(ROOT_PACKAGE + ".util")
                        || packageName.equals(ROOT_PACKAGE + ".validator")
                        || packageName.equals(ROOT_PACKAGE + ".config"))
                .collect(Collectors.toList());

        if (!legacyPackages.isEmpty()) {
            fail("Legacy backend packages still exist: " + legacyPackages);
        }
    }

    @Test
    void noProductionClassesRemainInFeatureSharedWebPackage() throws IOException {
        List<Path> sharedWebSources = readJavaSourcesIfDirectoryExists(SOURCE_ROOT.resolve("feature/shared/web"));

        if (!sharedWebSources.isEmpty()) {
            fail("feature/shared/web should be empty after the ui/api split: " + sharedWebSources);
        }
    }

    @Test
    void noProductionClassesRemainInFeatureSharedCatchAllPackages() throws IOException {
        assertSharedPackageEmpty("feature/shared/dto");
        assertSharedPackageEmpty("feature/shared/entity");
        assertSharedPackageEmpty("feature/shared/validation");
        assertSharedPackageEmpty("feature/shared/persistence/repository");
        assertSharedPackageEmpty("feature/shared/persistence/dao");
    }

    private String readPackageNameUnchecked(Path source) {
        try {
            return readPackageName(source);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void assertNoForbiddenImports(Map<String, Set<String>> rules) throws IOException {
        List<Path> sources;
        try (var stream = Files.walk(SOURCE_ROOT)) {
            sources = stream
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        for (Path source : sources) {
            String packageName = readPackageName(source);
            for (Map.Entry<String, Set<String>> rule : rules.entrySet()) {
                String packagePrefix = ROOT_PACKAGE + "." + rule.getKey();
                if (!packageName.equals(packagePrefix) && !packageName.startsWith(packagePrefix + ".")) {
                    continue;
                }
                List<String> imports = readImports(source);
                for (String forbidden : rule.getValue()) {
                    for (String imported : imports) {
                        if (imported.contains(forbidden)) {
                            fail(message(source, imported, forbidden));
                        }
                    }
                }
            }
        }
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

    private List<String> readImports(Path source) throws IOException {
        return Files.readAllLines(source, StandardCharsets.UTF_8).stream()
                .map(String::trim)
                .filter(line -> line.startsWith("import "))
                .map(line -> line.substring("import ".length(), line.length() - 1))
                .collect(Collectors.toList());
    }

    private String message(Path source, String imported, String forbidden) {
        return "Forbidden import in " + source + ": " + imported + " matches " + forbidden;
    }

    private void assertSharedPackageEmpty(String relativePath) throws IOException {
        Path directory = SOURCE_ROOT.resolve(relativePath);
        List<Path> sources = readJavaSourcesIfDirectoryExists(directory);
        if (!sources.isEmpty()) {
            fail(relativePath + " should be empty after feature ownership moves: " + sources);
        }
    }

    private List<Path> readJavaSourcesIfDirectoryExists(Path directory) throws IOException {
        if (Files.notExists(directory)) {
            return List.of();
        }
        try (var stream = Files.walk(directory)) {
            return stream
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
    }
}
