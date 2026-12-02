
import java.util.concurrent.*;

/**
 * Manages the usage of threads ThreadManager
 */
public class ThreadManager implements AutoCloseable {

    public static final int DEFAULT_MAX_THREADS = 10;

    private final ExecutorService pool;
    private final Object taskLock = new Object();
    private int activeTasks;
    private boolean closed;

    /**
     * Initialize object
     *
     * @param maxThreads
     */
    public ThreadManager(int maxThreads) {
        if (maxThreads < 1) {
            throw new IllegalArgumentException("maxThreads must be positive");
        }
        pool = Executors.newFixedThreadPool(maxThreads);
    }

    /**
     * Splits the task into a new thread from the pool
     *
     * @param task
     */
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

    /**
     * Waits for all tasks to end Basically .join()
     */
    public void awaitAll() {
        synchronized (taskLock) {
            while (activeTasks > 0) {
                waitForTasks();
            }
        }
    }

    /**
     * Signals when a task is completed
     */
    private void taskFinished() {
        synchronized (taskLock) {
            --activeTasks;
            if (activeTasks == 0) {
                taskLock.notifyAll();
            }
        }
    }

    /**
     * waits for a task
     */
    private void waitForTasks() {
        try {
            taskLock.wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for NFA branches", e);
        }
    }

    /**
     * (non-Javadoc) Closes pool when program shuts down
     *
     * @see java.lang.AutoCloseable#close()
     */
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
