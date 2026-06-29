package org.example.lfrs_group_4_oop.feature.shared.api.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.shared.ui.cache.ImageCacheService;

import java.io.File;
import java.io.InputStream;

/**
 * Utility class for handling image-related operations across controllers.
 */
public final class ImageUtils {

    private static final String RESOURCE_IMAGES_DIR = "src/main/resources/org/example/lfrs_group_4_oop/images";

    private ImageUtils() {
        // Utility class
    }

    /**
     * Loads the header avatar for a user into an ImageView.
     *
     * @param imageView   The ImageView to populate.
     * @param currentUser The user whose avatar should be loaded.
     */
    public static void loadHeaderAvatar(ImageView imageView, User currentUser) {
        loadAvatar(imageView, currentUser);
    }

    /**
     * Loads the avatar for a user into an ImageView (either header or profile).
     *
     * @param imageView   The ImageView to populate.
     * @param currentUser The user whose avatar should be loaded.
     */
    public static void loadAvatar(ImageView imageView, User currentUser) {
        if (imageView == null) return;

        if (currentUser != null && currentUser.getAvatarPath() != null && !currentUser.getAvatarPath().isEmpty()) {
            Image image = loadFileImage(currentUser.getAvatarPath());
            if (image != null) {
                imageView.setImage(image);
                return;
            }
        }

        imageView.setImage(loadResourceImage("/org/example/lfrs_group_4_oop/images/placeholder-avatar.png"));
    }

    public static Image loadFileImage(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return null;
        }
        String cacheKey = "file:" + filePath;
        return ImageCacheService.get(cacheKey)
                .orElseGet(() -> {
                    File file = resolveImageFile(filePath);
                    if (!file.exists()) {
                        return null;
                    }
                    return ImageCacheService.put(cacheKey, new Image(file.toURI().toString()));
                });
    }

    public static File resolveImageFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            return file;
        }

        String normalizedPath = filePath.replace('\\', '/');
        if (normalizedPath.startsWith("uploads/")) {
            File resourceImage = new File(RESOURCE_IMAGES_DIR, normalizedPath.substring("uploads/".length()));
            if (resourceImage.exists()) {
                return resourceImage;
            }
        }

        return file;
    }

    public static Image loadResourceImage(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        String cacheKey = "resource:" + resourcePath;
        return ImageCacheService.get(cacheKey)
                .orElseGet(() -> {
                    InputStream resource = ImageUtils.class.getResourceAsStream(resourcePath);
                    if (resource == null) {
                        return null;
                    }
                    return ImageCacheService.put(cacheKey, new Image(resource));
                });
    }
}
