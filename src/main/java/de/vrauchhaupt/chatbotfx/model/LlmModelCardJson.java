package de.vrauchhaupt.chatbotfx.model;

import java.util.Comparator;
import java.util.Objects;

public class LlmModelCardJson extends AbstractJson implements Comparable<LlmModelCardJson> {
    private String modelCardName = "";
    private String llmModel = "";
    private float temperature = 1.0f;
    private float topP = 0.9f;
    private int topK = 50;
    private float repetitionPenalty = 1.3f;
    private int repeatLastN = 128;
    private String system = "";
    private String txt2ImgModel = "";
    private String txt2ImgModelStyle = "";
    private String ttsProduct = "";
    private String ttsModel = "";
    private String ttsVoice = "";

    public String getLlmModel() {
        return llmModel;
    }

    public LlmModelCardJson setLlmModel(String llmModel) {
        this.llmModel = llmModel;
        return this;
    }

    public String getModelCardName() {
        return modelCardName;
    }

    public LlmModelCardJson setModelCardName(String modelCardName) {
        this.modelCardName = modelCardName;
        return this;
    }

    public float getTemperature() {
        return temperature;
    }

    public LlmModelCardJson setTemperature(float temperature) {
        this.temperature = temperature;
        return this;
    }

    public float getTopP() {
        return topP;
    }

    public LlmModelCardJson setTopP(float topP) {
        this.topP = topP;
        return this;
    }

    public int getTopK() {
        return topK;
    }

    public LlmModelCardJson setTopK(int topK) {
        this.topK = topK;
        return this;
    }

    public String getSystem() {
        return system;
    }

    public LlmModelCardJson setSystem(String system) {
        this.system = system;
        return this;
    }

    public String getTxt2ImgModel() {
        return txt2ImgModel;
    }

    public LlmModelCardJson setTxt2ImgModel(String txt2ImgModel) {
        this.txt2ImgModel = txt2ImgModel;
        return this;
    }

    public String getTxt2ImgModelStyle() {
        return txt2ImgModelStyle;
    }

    public LlmModelCardJson setTxt2ImgModelStyle(String txt2ImgModelStyle) {
        this.txt2ImgModelStyle = txt2ImgModelStyle;
        return this;
    }

    public String getTtsModel() {
        return ttsModel;
    }

    public LlmModelCardJson setTtsModel(String ttsModel) {
        this.ttsModel = ttsModel;
        return this;
    }

    public String getTtsProduct() {
        return ttsProduct;
    }

    public LlmModelCardJson setTtsProduct(String ttsProduct) {
        this.ttsProduct = ttsProduct;
        return this;
    }

    public String getTtsVoice() {
        return ttsVoice;
    }

    public LlmModelCardJson setTtsVoice(String ttsVoice) {
        this.ttsVoice = ttsVoice;
        return this;
    }

    public float getRepetitionPenalty() {
        return repetitionPenalty;
    }

    public LlmModelCardJson setRepetitionPenalty(float repetitionPenalty) {
        this.repetitionPenalty = repetitionPenalty;
        return this;
    }

    public int getRepeatLastN() {
        return repeatLastN;
    }

    public LlmModelCardJson setRepeatLastN(int repeatLastN) {
        this.repeatLastN = repeatLastN;
        return this;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        LlmModelCardJson that = (LlmModelCardJson) object;
        return Objects.equals(modelCardName, that.modelCardName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(modelCardName);
    }

    @Override
    public int compareTo(LlmModelCardJson o) {
        return Comparator.comparing(LlmModelCardJson::getModelCardName).compare(this, o);
    }
}
