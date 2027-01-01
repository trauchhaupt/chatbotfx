package de.vrauchhaupt.chatbotfx.manager;

import de.vonrauchhaupt.javatts.NarratorService;
import de.vrauchhaupt.chatbotfx.model.LlmModelCardJson;
import de.vrauchhaupt.chatbotfx.model.TtsSentence;
import jakarta.validation.constraints.NotNull;

public class TextToSpeechManager extends AbstractManager {
    private static TextToSpeechManager INSTANCE = null;

    public TextToSpeechManager() {
    }

    public static TextToSpeechManager instance() {
        if (INSTANCE == null)
            INSTANCE = new TextToSpeechManager();
        return INSTANCE;
    }

    public void fileSentence(@NotNull LlmModelCardJson modelCardJson,
                             @NotNull TtsSentence ttsSentence) {
        if (!SettingsManager.instance().isTtsGeneration()) {
            ttsSentence.informSpoken();
            return;
        }

        if (!NarratorService.narrate(modelCardJson.getTtsProduct(),
                modelCardJson.getTtsModel(),
                modelCardJson.getTtsVoice(),
                ttsSentence.getText(),
                ttsSentence::informSpoken))
            ttsSentence.informSpoken();
    }

    @Override
    public boolean isWorking() {
        return NarratorService.isNarrating();
    }

    public void cancelWork() {
        NarratorService.cancelAllNarrations();
    }
}

