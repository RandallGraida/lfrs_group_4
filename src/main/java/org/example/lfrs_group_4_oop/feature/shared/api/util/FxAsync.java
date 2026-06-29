package org.example.lfrs_group_4_oop.feature.shared.api.util;

import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Small JavaFX helper for keeping blocking repository and HTTP calls off the UI thread.
 */
public final class FxAsync {

    private static final Executor BACKGROUND_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    private FxAsync() {
        // Utility class
    }

    public static <T> CompletableFuture<T> supply(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, BACKGROUND_EXECUTOR);
    }

    public static void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    public static <T> void onFxSuccess(CompletableFuture<T> future, Consumer<T> consumer) {
        future.thenAccept(result -> runOnFxThread(() -> consumer.accept(result)));
    }
}
