package fr.snowtyy.tasker;

import java.util.function.Supplier;

public interface TaskHandler {

    void run(Runnable runnable);

    void runAsync(Runnable runnable);

    int run(Runnable runnable, long tick);

    int runAsync(Runnable runnable, long tick);

    int runAsync(Runnable runnable, long delay, long period);

    int runAsync(Supplier<Boolean> runnable, long delay, long period);

    void cancel(int taskId);

    void cancelAll();
}