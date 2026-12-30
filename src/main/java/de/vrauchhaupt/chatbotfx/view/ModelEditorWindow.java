package de.vrauchhaupt.chatbotfx.view;

import de.vonrauchhaupt.javatts.NarratorService;
import de.vonrauchhaupt.javatts.TtsProductEnum;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.ProductModelVoiceInfo;
import de.vrauchhaupt.chatbotfx.manager.OllamaManager;
import de.vrauchhaupt.chatbotfx.model.LlmModelCardJson;
import io.github.ollama4j.models.response.Model;
import jakarta.validation.constraints.NotNull;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Objects;
import java.util.function.Consumer;

public class ModelEditorWindow {
    private final ProductModelVoiceInfo productModelVoiceInfo;
    @FXML
    public TextField textFieldName;
    @FXML
    public TextArea textAreaDescription;
    @FXML
    public ComboBox<String> comboboxLlmModel;
    @FXML
    public TextField textFieldTemperature;
    @FXML
    public TextField textFieldTopP;
    @FXML
    public TextField textFieldTopK;
    @FXML
    public TextField textFieldRepitionLastN;
    @FXML
    public TextField textFieldRepitionPenalty;
    @FXML
    public TextField textFieldTxt2ImageModel;
    @FXML
    public TextField textFieldTxt2ImageStyle;
    @FXML
    public ComboBox<String> comboBoxProduct;
    @FXML
    public ComboBox<String> comboBoxModel;
    @FXML
    public ComboBox<String> comboBoxVoice;
    @FXML
    public Button buttonSave;
    @FXML
    public Button buttonCancel;
    private LlmModelCardJson model;

    public ModelEditorWindow() {
        super();
        productModelVoiceInfo = NarratorService.queryAllInfos();
    }

    public void setModel(@NotNull LlmModelCardJson model) {
        Objects.requireNonNull(model);
        comboBoxProduct.valueProperty().addListener((observable, oldValue, newValue) -> this.comboBoxProductSelected());
        comboBoxModel.valueProperty().addListener((observable, oldValue, newValue) -> this.comboBoxModelSelected());
        this.model = model;
        textFieldName.setText(model.getModelCardName());
        textAreaDescription.setText(model.getSystem());
        comboboxLlmModel.getItems().setAll(OllamaManager.instance().listModels().stream()
                .map(Model::getModelName)
                .sorted()
                .toList());
        comboboxLlmModel.setValue(model.getLlmModel());
        textFieldTemperature.setText(model.getTemperature() + "");
        textFieldTopP.setText(model.getTopP() + "");
        textFieldTopK.setText(model.getTopK() + "");
        textFieldRepitionLastN.setText(model.getRepeatLastN() + "");
        textFieldRepitionPenalty.setText(model.getRepetitionPenalty() + "");
        textFieldTxt2ImageModel.setText(model.getTxt2ImgModel());
        textFieldTxt2ImageStyle.setText(model.getTxt2ImgModelStyle());
        comboBoxProduct.getItems().setAll(NarratorService.getSupportedProducts()
                .stream()
                .map(Enum::name)
                .sorted()
                .toList());
        comboBoxProduct.setValue(model.getTtsProduct());
    }

    public void setOnSaveClicked(Consumer<LlmModelCardJson> onSaveClicked) {
        buttonSave.setOnAction(x -> {
            LlmModelCardJson editedModel = getEditedModel();
            onSaveClicked.accept(editedModel);
        });
    }

    @NotNull
    public LlmModelCardJson getEditedModel() {
        LlmModelCardJson returnValue = new LlmModelCardJson();
        returnValue.setModelCardName(textFieldName.getText());
        returnValue.setSystem(textAreaDescription.getText());
        returnValue.setLlmModel(comboboxLlmModel.getValue());
        returnValue.setTemperature(Float.parseFloat(textFieldTemperature.getText()));
        returnValue.setTopP(Float.parseFloat(textFieldTopP.getText()));
        returnValue.setTopK(Integer.parseInt(textFieldTopK.getText()));
        returnValue.setRepeatLastN(Integer.parseInt(textFieldRepitionLastN.getText()));
        returnValue.setRepetitionPenalty(Float.parseFloat(textFieldRepitionPenalty.getText()));
        returnValue.setTxt2ImgModel(textFieldTxt2ImageModel.getText());
        returnValue.setTxt2ImgModelStyle(textFieldTxt2ImageStyle.getText());
        returnValue.setTtsProduct(comboBoxProduct.getValue());
        returnValue.setTtsModel(comboBoxModel.getValue());
        returnValue.setTtsVoice(comboBoxVoice.getValue());
        return returnValue;
    }

    public TtsProductEnum getSelectedProduct() {
        if (comboBoxProduct.getValue() == null)
            return null;
        return TtsProductEnum.valueOf(comboBoxProduct.getValue());
    }

    public NarratorModelRecord getSelectedModel() {
        TtsProductEnum selectedProduct = getSelectedProduct();
        if (selectedProduct == null)
            return null;
        String selectedModel = comboBoxModel.getValue();
        if (selectedModel == null)
            return null;
        return productModelVoiceInfo.modelsOfProduct(selectedProduct)
                .stream()
                .filter(x -> x.name().equals(selectedModel))
                .findFirst()
                .orElse(null);
    }

    public void comboBoxProductSelected() {
        TtsProductEnum selectedProduct = getSelectedProduct();
        if (selectedProduct == null) {
            comboBoxModel.setValue(null);
            comboBoxModel.getItems().clear();
            return;
        }
        comboBoxModel.getItems().setAll(productModelVoiceInfo.modelsOfProduct(selectedProduct)
                .stream()
                .map(NarratorModelRecord::name)
                .sorted()
                .toList());
        comboBoxModel.setValue(model.getTtsModel());
    }

    private void comboBoxModelSelected() {
        NarratorModelRecord selectedModel = getSelectedModel();
        if (selectedModel == null) {
            comboBoxVoice.setValue(null);
            comboBoxVoice.getItems().clear();
            return;
        }
        comboBoxVoice.getItems()
                .setAll(productModelVoiceInfo.voicesOfProductAndModel(getSelectedProduct(), getSelectedModel())
                        .stream()
                        .map(x -> x.name())
                        .sorted()
                        .toList());
        comboBoxVoice.setValue(model.getTtsVoice());
    }

    public void setOnCancel(EventHandler<ActionEvent> actionEvent) {
        buttonCancel.setOnAction(actionEvent);
    }
}
