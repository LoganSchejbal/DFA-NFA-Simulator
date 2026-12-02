
import java.util.concurrent.*;

public class ThreadManager implements AutoCloseable {

    public static final int DEFAULT_MAX_THREADS = 10;

    private final ExecutorService pool;
    private final Object taskLock = new Object();
    private int activeTasks;
    private boolean closed;

    public ThreadManager(int maxThreads) {
        if (maxThreads < 1) {
            throw new IllegalArgumentException("maxThreads must be positive");
        }
        pool = Executors.newFixedThreadPool(maxThreads);
    }

    public void submit(Runnable task) {
        synchronized (taskLock) {
            if (closed) {
                throw new RejectedExecutionException("ThreadManager is closed");
            }
            ++activeTasks;
        }

        try {
            pool.execute(() -> {
                try {
                    task.run();
                } finally {
                    taskFinished();
                }
            });
        } catch (RejectedExecutionException e) {
            taskFinished();
            throw e;
        }
    }

    public void awaitAll() {
        synchronized (taskLock) {
            while (activeTasks > 0) {
                waitForTasks();
            }
        }
    }

    private void taskFinished() {
        synchronized (taskLock) {
            --activeTasks;
            if (activeTasks == 0) {
                taskLock.notifyAll();
            }
        }
    }

    private void waitForTasks() {
        try {
            taskLock.wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for NFA branches", e);
        }
    }

    @Override
    public void close() {
        synchronized (taskLock) {
            while (activeTasks > 0) {
                waitForTasks();
            }
            closed = true;
        }

        pool.shutdown();
        try {
            pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while closing thread manager", e);
        }
    }
}
