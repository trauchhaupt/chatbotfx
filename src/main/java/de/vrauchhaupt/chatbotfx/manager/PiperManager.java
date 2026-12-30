package de.vrauchhaupt.chatbotfx.manager;

import de.vonrauchhaupt.javatts.NarratorService;
import de.vrauchhaupt.chatbotfx.model.LlmModelCardJson;
import de.vrauchhaupt.chatbotfx.model.TtsSentence;
import jakarta.validation.constraints.NotNull;

public class PiperManager extends AbstractManager {
    private static PiperManager INSTANCE = null;

    public PiperManager() {
    }

    public static PiperManager instance() {
        if (INSTANCE == null)
            INSTANCE = new PiperManager();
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

