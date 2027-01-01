package de.vrauchhaupt.chatbotfx.manager;

import de.vrauchhaupt.chatbotfx.model.ChatViewModel;
import de.vrauchhaupt.chatbotfx.model.ControlledThread;
import de.vrauchhaupt.chatbotfx.model.DisplayRole;
import de.vrauchhaupt.chatbotfx.model.TtsSentence;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;

public class PrintingManager extends AbstractManager {
    private static final Logger LOGGER = LogManager.getLogger(PrintingManager.class);
    private static PrintingManager INSTANCE = null;
    private final AtomicBoolean currentlyPrinting = new AtomicBoolean(false);
    private final Queue<TtsSentence> queueToWrite = new LinkedList<>();
    private TtsSentence currentSentence = null;
    private IPrintFunction printFunction = null;

    public PrintingManager() {
        ThreadManager.instance().startEndlessThread("Sentence Printing Thread", this::printSentences);
    }

    public static PrintingManager instance() {
        if (INSTANCE == null)
            INSTANCE = new PrintingManager();
        return INSTANCE;
    }

    public void addToPrintingQueue(TtsSentence ttsSentence) {
        LOGGER.info("Adding to PrintingQueue '" + ttsSentence.getText() + "'");
        queueToWrite.add(ttsSentence);
    }

    private void printSentences(ControlledThread thread) {
        while (!queueToWrite.isEmpty() && thread.shallThreadRun()) {
            currentlyPrinting.set(true);
            currentSentence = queueToWrite.poll();
            if (currentSentence == null)
                continue;
            LOGGER.info("Printing Sentence from PrintingQueue '" + currentSentence.getText() + "'");
            int textWidth = 0;
            boolean firstWord = true;
            ChatViewModel.instance().appendAssistant(currentSentence);
            for (String word : currentSentence.getWords()) {
                if (!firstWord) {
                    out(" ", currentSentence.getChatMessageIndex());
                } else {
                    firstWord = false;
                }
                out(word, currentSentence.getChatMessageIndex());

                textWidth = textWidth + word.length();
                thread.waitAWhile();
            }
            nextLine(currentSentence.getChatMessageIndex());
            currentlyPrinting.set(false);

            // wait until the sentence was spoken
            while (!currentSentence.wasSpoken() && thread.shallThreadRun())
                thread.waitAWhile();
        }
    }

    public boolean isWorking() {
        return queueToWrite.isEmpty() && currentlyPrinting.get();
    }

    @Override
    public void out(String text, int chatMessageIndex) {
        if (printFunction != null)
            printFunction.renderOnFxThread(DisplayRole.ASSISTANT, text, chatMessageIndex);
        else
            super.out(text, chatMessageIndex);
    }

    @Override
    public void nextLine(int chatMessageIndex) {
        if (printFunction != null)
            printFunction.renderNewLine(chatMessageIndex);
        else
            super.nextLine(chatMessageIndex);
    }

    public void cancelWork() {
        LOGGER.info("Cleared the PrintingQueue");
        if (currentSentence != null)
            currentSentence.informSpoken();
        queueToWrite.forEach(TtsSentence::informSpoken);
        queueToWrite.clear();
    }

    public void setPrintFunction(IPrintFunction printFunction) {
        this.printFunction = printFunction;
    }
}
