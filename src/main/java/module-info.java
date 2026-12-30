module chatbotfx {
    requires com.fasterxml.jackson.annotation;
    requires jakarta.validation;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.net.http;
    requires java.desktop;
    requires ollama4j;
    requires org.apache.commons.io;
    requires org.apache.logging.log4j;
    requires org.jsoup;
    requires tools.jackson.core;
    requires tools.jackson.databind;
    requires de.vonrauchhaupt.javatts;
    requires javafx.base;

    exports de.vrauchhaupt.chatbotfx to javafx.controls, javafx.graphics, javafx.fxml;
    exports de.vrauchhaupt.chatbotfx.view to javafx.controls, javafx.graphics, javafx.fxml;
    exports de.vrauchhaupt.chatbotfx.manager to javafx.controls, javafx.fxml, javafx.graphics;
    exports de.vrauchhaupt.chatbotfx.model;

    opens de.vrauchhaupt.chatbotfx.view;
    opens de.vrauchhaupt.chatbotfx.manager;
}