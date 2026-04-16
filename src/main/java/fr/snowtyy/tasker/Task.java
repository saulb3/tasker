package fr.snowtyy.tasker;

import java.util.function.Supplier;

public final class Task {

    private static TaskHandler handler;

    private Task() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static void defineHandler(TaskHandler taskHandler) {
        handler = taskHandler;
    }

    public static void run(Runnable runnable) {
        handler.run(runnable);
    }

    public static void runAsync(Runnable runnable) {
        handler.runAsync(runnable);
    }

    public static int run(Runnable runnable, long tick) {
        return handler.run(runnable, tick);
    }

    public static int runAsync(Runnable runnable, long tick) {
        return handler.runAsync(runnable, tick);
    }

    public static int runAsync(Runnable runnable, long delay, long period) {
        return handler.runAsync(runnable, delay, period);
    }

    public static int runAsync(Supplier<Boolean> runnable, long delay, long period) {
        return handler.runAsync(runnable, delay, period);
    }

    public static void cancel(int taskId) {
        handler.cancel(taskId);
    }
}