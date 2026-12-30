package de.vrauchhaupt.chatbotfx.manager;

import de.vonrauchhaupt.javatts.NarratorService;
import de.vonrauchhaupt.javatts.PropertyKeysEnum;
import de.vrauchhaupt.chatbotfx.ChatBot;
import de.vrauchhaupt.chatbotfx.helper.JsonHelper;
import de.vrauchhaupt.chatbotfx.model.SettingsJson;
import de.vrauchhaupt.chatbotfx.view.SettingsWindow;
import jakarta.validation.constraints.NotNull;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import static de.vrauchhaupt.chatbotfx.helper.JsonHelper.objectWriter;

@SuppressWarnings({"rawtypes", "unchecked"})
public class SettingsManager extends AbstractManager {

    private static final Logger LOGGER = LogManager.getLogger(SettingsManager.class);
    private static final String DEFAULT_OLLAMA_HOST = "http://localhost:11434/";
    private static final String DEFAULT_KOKORO_HOST = "http://localhost:8880/";
    private static final String DEFAULT_WEBUI_FORGE_HOST = "http://localhost:7860/";
    private static final Path SETTINGS_FILE = Paths.get(".", "chatbot_config.json");

    private static SettingsManager INSTANCE = null;
    private final SimpleObjectProperty<Path> pathToPiper = new SimpleObjectProperty<>();
    private final SimpleObjectProperty<Path> pathToPhonon = new SimpleObjectProperty<>();
    private final SimpleStringProperty kokoroHost = new SimpleStringProperty(DEFAULT_KOKORO_HOST);
    private final IntegerProperty ttsSpeed = new SimpleIntegerProperty(105);
    private final SimpleObjectProperty<Path> pathToLlmModelCards = new SimpleObjectProperty<>();
    private final SimpleObjectProperty<Path> pathToLlmModelFiles = new SimpleObjectProperty<>();
    private final SimpleStringProperty selectedLlmModelCard = new SimpleStringProperty();
    private final SimpleStringProperty ollamaHost = new SimpleStringProperty(DEFAULT_OLLAMA_HOST);
    private final SimpleStringProperty webuiForgeHost = new SimpleStringProperty(DEFAULT_WEBUI_FORGE_HOST);
    private final SimpleBooleanProperty text2ImageGeneration = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty ttsGeneration = new SimpleBooleanProperty(true);
    private final IntegerProperty messagesToStripForLLM = new SimpleIntegerProperty(30);

    private boolean isLoadingInProgress = false;
    private final ChangeListener saveToFileListener = (obs, oldV, newV) -> {
        if (isLoadingInProgress)
            return;
        saveToFile();
    };

    private SettingsManager() {
        pathToPiper.addListener(saveToFileListener);
        pathToPhonon.addListener(saveToFileListener);
        kokoroHost.addListener(saveToFileListener);
        ttsSpeed.addListener(saveToFileListener);
        pathToLlmModelCards.addListener(saveToFileListener);
        pathToLlmModelFiles.addListener(saveToFileListener);
        selectedLlmModelCard.addListener(saveToFileListener);
        ollamaHost.addListener(saveToFileListener);
        webuiForgeHost.addListener(saveToFileListener);
        messagesToStripForLLM.addListener(saveToFileListener);
        selectedLlmModelCard.addListener(((observableValue, oldV, newV) -> System.out.println("Selected model card from " + oldV + " to " + newV)));
    }

    public static SettingsManager instance() {
        if (INSTANCE == null)
            INSTANCE = new SettingsManager();
        return INSTANCE;
    }

    public void loadFromConfigFile(boolean resetModelSelection) {
        if (!Files.exists(SETTINGS_FILE))
            saveToFile();
        SettingsJson tmpSettingsJson = JsonHelper.loadFromFile(SETTINGS_FILE, SettingsJson.class);
        if (tmpSettingsJson != null) {
            fromJsonObject(tmpSettingsJson);
            if (!resetModelSelection)
                LlmModelCardManager.instance().llmModelCardChangedInSettings();
        }
        logLn("Settings loaded");
    }

    private void saveToFile() {
        logLn("Saving settings to file");
        objectWriter().writeValue(SETTINGS_FILE.toFile(), toJsonObject());
        submitPropertiesToTts();
    }

    @Override
    public boolean isWorking() {
        return false;
    }

    public Path getPathToPiper() {
        return pathToPiper.get();
    }

    public SettingsManager setPathToPiper(Path pathToPiper) {
        this.pathToPiper.set(pathToPiper);
        return this;
    }

    public Path getPathToPhonon() {
        return pathToPhonon.get();
    }

    public SettingsManager setPathToPhonon(Path pathToPhonon) {
        this.pathToPhonon.set(pathToPhonon);
        return this;
    }

    public String getKokoroHost() {
        return kokoroHost.get();
    }

    public SettingsManager setKokoroHost(String kokoroHost) {
        if (kokoroHost == null || kokoroHost.isEmpty())
            kokoroHost = DEFAULT_KOKORO_HOST;
        this.kokoroHost.set(kokoroHost);
        return this;
    }

    public Path getPathToLlmModelCards() {
        return pathToLlmModelCards.get();
    }

    public SettingsManager setPathToLlmModelCards(Path pathToLlmModelCards) {
        this.pathToLlmModelCards.set(pathToLlmModelCards);
        return this;
    }

    public Path getPathToLlmModelFiles() {
        return pathToLlmModelFiles.get();
    }

    public SettingsManager setPathToLlmModelFiles(Path pathToLlmModelFiles) {
        this.pathToLlmModelFiles.set(pathToLlmModelFiles);
        return this;
    }

    public String getSelectedLlmModelCard() {
        return selectedLlmModelCard.get();
    }

    public SettingsManager setSelectedLlmModelCard(String modelCardName) {
        selectedLlmModelCard.set(modelCardName);
        return this;
    }

    public SimpleStringProperty selectedLlmModelCardProperty() {
        return selectedLlmModelCard;
    }

    @NotNull
    public String getOllamaHost() {
        if (ollamaHost.get() == null || ollamaHost.get().isEmpty())
            setOllamaHost(null);
        return ollamaHost.get();
    }

    public SettingsManager setOllamaHost(String ollamaHost) {
        if (ollamaHost == null || ollamaHost.isEmpty())
            ollamaHost = DEFAULT_OLLAMA_HOST;
        this.ollamaHost.set(ollamaHost);
        return this;
    }

    public SimpleStringProperty ollamaHostProperty() {
        return ollamaHost;
    }

    public String getWebuiForgeHost() {
        return webuiForgeHost.get();
    }

    public SettingsManager setWebuiForgeHost(String webuiForgeHost) {
        if (webuiForgeHost == null || webuiForgeHost.isEmpty())
            webuiForgeHost = DEFAULT_WEBUI_FORGE_HOST;
        this.webuiForgeHost.set(webuiForgeHost);
        return this;
    }

    public SimpleStringProperty webuiForgeHostProperty() {
        return webuiForgeHost;
    }

    public boolean isTtsGeneration() {
        return ttsGeneration.get();
    }

    public SimpleBooleanProperty ttsGenerationProperty() {
        return ttsGeneration;
    }

    public boolean isText2ImageGeneration() {
        return text2ImageGeneration.get();
    }

    public SimpleBooleanProperty text2ImageGenerationProperty() {
        return text2ImageGeneration;
    }

    public int getMessagesToStripForLLM() {
        return messagesToStripForLLM.get();
    }

    public SettingsManager setMessagesToStripForLLM(int amountOfMessages) {
        messagesToStripForLLM.set(amountOfMessages);
        return this;
    }

    public SettingsJson toJsonObject() {
        return new SettingsJson()
                .setPathToPiper(getPathToPiper() == null ? null : getPathToPiper().toAbsolutePath().toString())
                .setPathToPhonon(getPathToPhonon() == null ? null : getPathToPhonon().toAbsolutePath().toString())
                .setKokoroHost(getKokoroHost())
                .setPathToLlmModelCards(getPathToLlmModelCards().toAbsolutePath().toString())
                .setPathToLlmModelFiles(getPathToLlmModelFiles().toAbsolutePath().toString())
                .setOllamaHost(getOllamaHost())
                .setSelectedLlmModelCard(getSelectedLlmModelCard())
                .setMessagesToStripForLlm(getMessagesToStripForLLM());
    }

    public void fromJsonObject(SettingsJson settingsJson) {
        isLoadingInProgress = true;
        try {
            setPathToPiper(settingsJson.getPathToPiper() == null ? null : Paths.get(settingsJson.getPathToPiper()));
            setPathToPhonon(settingsJson.getPathToPhonon() == null ? null : Paths.get(settingsJson.getPathToPhonon()));
            setKokoroHost(settingsJson.getKokoroHost());

            setPathToLlmModelFiles(settingsJson.getPathToLlmModelFiles() == null ? null : Paths.get(settingsJson.getPathToLlmModelFiles()));
            LlmModelCardManager.instance().reloadLlmModelFiles();
            setPathToLlmModelCards(settingsJson.getPathToLlmModelCards() == null ? null : Paths.get(settingsJson.getPathToLlmModelCards()));
            LlmModelCardManager.instance().reloadModelCards();

            setSelectedLlmModelCard(settingsJson.getSelectedLlmModelCard());
            setOllamaHost(settingsJson.getOllamaHost());
            setMessagesToStripForLLM(settingsJson.getMessagesToStripForLlm());
            submitPropertiesToTts();
        } catch (Exception e) {
            throw new RuntimeException("Could not load settings from SettingsJson", e);
        } finally {
            isLoadingInProgress = false;
        }
    }

    private void submitPropertiesToTts() {
        Properties properties = new Properties();
        if (getPathToPhonon() != null && Files.exists(getPathToPhonon()))
            properties.setProperty(PropertyKeysEnum.PHONON_HOME.name(), getPathToPhonon().toAbsolutePath().toString());
        if (getPathToPiper() != null && Files.exists(getPathToPiper()))
            properties.setProperty(PropertyKeysEnum.PIPER_EXE_HOME.name(), getPathToPiper().toAbsolutePath().toString());
        if (getKokoroHost() != null && !getKokoroHost().isBlank())
            properties.setProperty(PropertyKeysEnum.KOKORO_FAST_API_URL.name(), getKokoroHost().trim());

        NarratorService.initialize(properties);
        NarratorService.setTempo(getTtsSpeedAsFloat());
    }

    public boolean checkAllSettingsValid() {
        if (!OllamaManager.instance().checkOllamaServerRunning()) {
            System.err.println("Ollama is not up and running");
            return false;
        }
        if (!StableDiffusionManager.instance().checkWebUiForgeIsRunning()) {
            text2ImageGeneration.set(false);
            System.err.println("WebUI Forge is not up and running");
        }
        if (!LlmModelCardManager.instance().checkIfLlmModelFilesExist()) {
            System.err.println("No LLM Model Files can be found");
            return false;
        }
        if (!LlmModelCardManager.instance().checkIfModelCardsExist()) {
            System.err.println("No Model cards can be found");
            return false;
        }

        return true;
    }

    public boolean assertAllSettingsValid() {
        boolean tmpValid = checkAllSettingsValid();
        if (tmpValid)
            return true;
        while (!tmpValid) {
            if (!showSettingsWindow())
                return false;
            tmpValid = checkAllSettingsValid();
        }
        loadFromConfigFile(false);
        LlmModelCardManager.instance().reloadModelCards();
        return true;
    }

    public boolean showSettingsWindow() {
        try {
            URL resource = getClass().getResource("/de/vrauchhaupt/chatbotfx/view/SettingsWindow.fxml");
            FXMLLoader loader = new FXMLLoader(resource);
            Parent settingsMainNode = loader.load();
            SettingsWindow settingsWindow = loader.getController();

            // Create a new stage for the dialog
            Stage dialogStage = new Stage();
            settingsWindow.setOnSaveClicked(x ->
            {
                if (!settingsWindow.isValid())
                    return;
                settingsWindow.persist();
                dialogStage.close();
            });
            dialogStage.setTitle("Settings");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ChatBot.mainStage);
            dialogStage.setScene(new Scene(settingsMainNode));
            dialogStage.showAndWait();
        } catch (IOException e) {
            LOGGER.error("Could not load settings window", e);
            return false;
        }
        return true;
    }

    public float getTtsSpeedAsFloat() {
        return ttsSpeed.get() / 100f;
    }

    public int getTtsSpeed() {
        return ttsSpeed.get();
    }

    public SettingsManager setTtsSpeed(int ttsSpeed) {
        this.ttsSpeed.set(ttsSpeed);
        return this;
    }

    public boolean isLoadingInProgress() {
        return isLoadingInProgress;
    }
}
