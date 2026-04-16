package fr.snowtyy.tasker.impl;

import fr.snowtyy.tasker.TaskHandler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class DefaultTaskHandler implements TaskHandler {

    private final Plugin engine;

    private final ScheduledThreadPoolExecutor executorService;

    public DefaultTaskHandler(Plugin engine, ScheduledThreadPoolExecutor executorService) {
        this.engine = engine;
        this.executorService = executorService;
    }

    public DefaultTaskHandler(Plugin engine) {
        this(engine, new DefaultExecutorService());
    }

    private final AtomicInteger lastId = new AtomicInteger(0);

    private final Map<Integer, Future<?>> asyncTaskMap = new ConcurrentHashMap<>();

    @Override
    public void run(Runnable runnable) {
        Bukkit.getScheduler().runTask(engine, runnable);
    }

    @Override
    public void runAsync(Runnable runnable) {
        executorService.submit(runnable);
    }

    @Override
    public int run(Runnable runnable, long tick) {
        return Bukkit.getScheduler().runTaskLater(engine, runnable, tick).getTaskId();
    }

    @Override
    public int runAsync(Runnable runnable, long tick) {
        ScheduledFuture<?> future = executorService.schedule(runnable, tick * 50, TimeUnit.MILLISECONDS);
        int taskId = lastId.decrementAndGet();
        asyncTaskMap.put(taskId, future);

        return taskId;
    }

    @Override
    public int runAsync(Runnable runnable, long delay, long period) {
        int taskId = lastId.decrementAndGet();

        this.asyncTaskMap.put(taskId, executorService.scheduleAtFixedRate(runnable,
                delay * 50,
                period * 50,
                TimeUnit.MILLISECONDS
        ));

        return taskId;
    }

    @Override
    public int runAsync(Supplier<Boolean> runnable, long delay, long period) {
        int taskId = lastId.decrementAndGet();

        this.asyncTaskMap.put(taskId, executorService.scheduleAtFixedRate(
                () -> this.runTick(runnable, taskId),
                delay * 50,
                period * 50,
                TimeUnit.MILLISECONDS
        ));

        return taskId;
    }

    public void cancel(int taskId) {
        if(taskId > 0) {
            Bukkit.getScheduler().cancelTask(taskId);
            return;
        }
        // cancel async task
        Future<?> task = asyncTaskMap.remove(taskId);
        if(task == null)
            return;
        task.cancel(true);
    }

    private void runTick(Supplier<Boolean> runnable, int taskId) {
        if(!runnable.get()) {
            this.cancel(taskId);
        }
    }

    @Override
    public void cancelAll() {
        asyncTaskMap.values().forEach(task -> task.cancel(true));
        asyncTaskMap.clear();
        executorService.shutdown();
    }

}