package de.vrauchhaupt.chatbotfx.manager;

import de.vrauchhaupt.chatbotfx.model.ControlledThread;
import de.vrauchhaupt.chatbotfx.model.ErrorDto;
import jakarta.validation.constraints.NotNull;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;
import java.util.function.Consumer;

public class ThreadManager extends AbstractManager implements Thread.UncaughtExceptionHandler {
    private static ThreadManager INSTANCE = new ThreadManager();
    private final ObservableList<ErrorDto> errors = FXCollections.observableArrayList();

    public ThreadManager() {
        errors.addListener((ListChangeListener<? super ErrorDto>) this::newErrorRecognized);
    }

    public static ThreadManager instance() {
        return INSTANCE;
    }

    private void newErrorRecognized(ListChangeListener.Change<? extends ErrorDto> change) {
        while (change.next()) {
            if (!change.wasAdded()) {
                continue;
            }
            for (ErrorDto errorDto : change.getAddedSubList()) {
                System.err.println(errorDto.getErrorText());
                if (errorDto.getException() != null)
                    errorDto.getException().printStackTrace();
            }
        }
    }

    @Override
    public boolean isWorking() {
        return false;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable e) {
        logger(thread).error("Uncaught exception", e);
        errors.add(new ErrorDto(e.getMessage(), e));
    }

    private Logger logger(@NotNull Thread thread) {
        Objects.requireNonNull(thread);
        return logger(thread.getName());
    }

    private Logger logger(@NotNull String threadName) {
        Objects.requireNonNull(threadName);
        return LogManager.getLogger("Thread '" + threadName + "'");
    }

    public Thread startThread(@NotNull String threadName,
                              @NotNull Runnable runnable, Consumer<Thread> onThreadFinished) {
        Objects.requireNonNull(threadName);
        Objects.requireNonNull(runnable);
        logger(threadName).info("Starting one time thread '" + threadName + "'");
        Runnable controlledRunnable = () -> {
            try {
                runnable.run();
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    logger(threadName).info("Thread '" + threadName + "'Interrupted!", e);
                } else
                    this.uncaughtException(Thread.currentThread(), e);
            } finally {
                logger(threadName).info("Thread '" + threadName + "' finished");
                if (onThreadFinished != null) {
                    logger(threadName).info("Calling onThreadFinished");
                    onThreadFinished.accept(Thread.currentThread());
                }
            }
        };
        final Thread returnValue = new Thread(controlledRunnable);
        returnValue.setName(threadName);
        returnValue.setUncaughtExceptionHandler(this);
        returnValue.start();
        return returnValue;
    }

    public ControlledThread startEndlessThread(String threadName, Consumer<ControlledThread> runnable) {
        System.out.println("Starting endless thread '" + threadName + "'");
        ControlledThread controlledThread = new ControlledThread(threadName, runnable);
        controlledThread.setName(threadName);
        controlledThread.setUncaughtExceptionHandler(ThreadManager.instance());
        controlledThread.start();
        return controlledThread;
    }
}
