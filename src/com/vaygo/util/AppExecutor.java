package com.vaygo.util;

import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Shared daemon thread pool for offloading blocking JDBC and I/O work
 * from the Swing Event Dispatch Thread (EDT).
 */
public final class AppExecutor {

    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(1);

    private static final ThreadFactory DAEMON_FACTORY = runnable -> {
        Thread thread = new Thread(runnable, "vaygo-worker-" + THREAD_COUNTER.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    };

    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, DAEMON_FACTORY);

    private AppExecutor() {}

    /**
     * Returns the shared worker thread pool (for CompletableFuture composition).
     */
    public static ExecutorService getPool() {
        return POOL;
    }

    /**
     * Runs a fire-and-forget task on a background worker thread.
     */
    public static void runAsync(Runnable task) {
        POOL.submit(task);
    }

    /**
     * Executes a blocking task on a worker thread, then delivers the result
     * or exception on the Swing Event Dispatch Thread (EDT).
     */
    public static <T> void supplyAsync(Callable<T> backgroundTask,
                                       Consumer<T> onSuccess,
                                       Consumer<Throwable> onError) {
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return backgroundTask.call();
                    } catch (Exception ex) {
                        throw new CompletionWrapperException(ex);
                    }
                }, POOL)
                .whenComplete((result, throwable) -> SwingUtilities.invokeLater(() -> {
                    if (throwable != null) {
                        Throwable cause = throwable.getCause() instanceof CompletionWrapperException
                                ? throwable.getCause().getCause()
                                : throwable;
                        if (onError != null) {
                            onError.accept(cause);
                        }
                    } else if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                }));
    }

    /**
     * Initiates an orderly shutdown of the worker pool.
     */
    public static void shutdown() {
        POOL.shutdown();
    }

    private static final class CompletionWrapperException extends RuntimeException {
        CompletionWrapperException(Throwable cause) {
            super(cause);
        }
    }
}
