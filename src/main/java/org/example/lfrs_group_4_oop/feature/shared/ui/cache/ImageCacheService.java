package org.example.lfrs_group_4_oop.feature.shared.ui.cache;

import javafx.scene.image.Image;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ImageCacheService {

    private static final Map<String, Image> IMAGE_CACHE =
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
                    return size() > 64;
                }
            };

    private ImageCacheService() {
    }

    public static synchronized Optional<Image> get(String key) {
        return Optional.ofNullable(IMAGE_CACHE.get(key));
    }

    public static synchronized Image put(String key, Image image) {
        IMAGE_CACHE.put(key, image);
        return image;
    }

    public static synchronized void invalidate() {
        IMAGE_CACHE.clear();
    }
}
