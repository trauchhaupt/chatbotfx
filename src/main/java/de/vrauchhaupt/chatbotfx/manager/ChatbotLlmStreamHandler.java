package de.vrauchhaupt.chatbotfx.manager;

import de.vrauchhaupt.chatbotfx.IMessaging;
import de.vrauchhaupt.chatbotfx.model.IndexedOllamaChatMessage;
import de.vrauchhaupt.chatbotfx.model.LlmModelCardJson;
import de.vrauchhaupt.chatbotfx.model.TtsSentence;
import io.github.ollama4j.models.chat.OllamaChatResponseModel;
import io.github.ollama4j.models.chat.OllamaChatTokenHandler;
import jakarta.validation.constraints.NotNull;
import org.jsoup.Jsoup;

import java.text.Normalizer;
import java.util.Objects;

public class ChatbotLlmStreamHandler implements IMessaging, OllamaChatTokenHandler {

    private final int chatMessageIndex;
    @NotNull
    private final LlmModelCardJson modelCard;

    public ChatbotLlmStreamHandler(@NotNull LlmModelCardJson modelCard) {
        Objects.requireNonNull(modelCard);
        this.chatMessageIndex = IndexedOllamaChatMessage.newId();
        this.modelCard = modelCard;
    }

    private String cleanWith(String aString) {
        if ( aString == null )
            return "";
        // 1. HTML-Tags entfernen und Entities decodieren
        String returnValue = Jsoup.parse(aString).text();

        // 2. Zerlegte Zeichen (z. B. a + ¨) auf NFC normalisieren
        returnValue = Normalizer.normalize(returnValue, Normalizer.Form.NFC);

        // 3. Zeilenumbrüche entfernen
        returnValue = returnValue.replaceAll("[\\r\\n]+", "");

        // 4. Nur Buchstaben, Satzzeichen und Leerzeichen behalten
        //    (alles andere wie Steuerzeichen, |, <, >, =, +, ~, ^, Währungssymbole fliegt raus)
        returnValue = returnValue.replaceAll("[^\\p{L}\\p{P} ]|\\*", "");

        // 5. Spezifische Artefakte aus dem Original entfernen
        returnValue = returnValue.replace("E &#xDBC;&##R; = .'", "");
        return returnValue;
    }

    @Override
    public void accept(OllamaChatResponseModel responseModel) {
        String message = responseModel.getMessage().getResponse();
        String[] splittedMessages = message.split("\\n");
        for (String splittedMessage : splittedMessages) {
            if (splittedMessage.isBlank())
                continue;
            //logLn("Original sentence '" + splittedMessage + "'");
            splittedMessage = cleanWith(splittedMessage).trim();
            TtsSentence ttsSentence = new TtsSentence(splittedMessage, chatMessageIndex);
            PrintingManager.instance().addToPrintingQueue(ttsSentence);
            TextToSpeechManager.instance().fileSentence(modelCard, ttsSentence);
        }
    }
}
