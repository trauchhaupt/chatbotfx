package de.vrauchhaupt.chatbotfx.model;

import de.vrauchhaupt.chatbotfx.manager.ThreadManager;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class ControlledThread extends Thread {
    private final Consumer<ControlledThread> task;
    private final String threadName;
    private AtomicBoolean goon = new AtomicBoolean(true);

    public ControlledThread(@NotNull String threadName,
                            @NotNull Consumer<ControlledThread> task) {
        super(ControlledThread::runInternally);
        Objects.requireNonNull(threadName);
        Objects.requireNonNull(task);
        this.threadName = threadName;
        this.task = task;
    }

    private static void runInternally() {
        ControlledThread thread = (ControlledThread) Thread.currentThread();
        while (thread.shallThreadRun()) {
            try {
                thread.task.accept(thread);
                thread.waitAWhile();
            } catch (Exception e) {
                ThreadManager.instance().uncaughtException(thread, e);
            }
        }
    }

    private Logger logger() {
        return LogManager.getLogger("Longlife Thread '" + threadName + "'");
    }

    public final void stopThread() {
        this.goon.set(false);
    }

    public final boolean shallThreadRun() {
        return this.goon.get();
    }

    public final void waitAWhile() {
        try {
            Thread.sleep(75);
        } catch (InterruptedException e) {
            logger().info("Thread '" + threadName + "' interrupted", e);
            stopThread();
        }
    }
}
