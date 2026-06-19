module com.idcardmaker {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires transitive javafx.swing;
    requires transitive javafx.graphics;
    requires transitive javafx.base;
    requires java.desktop;
    requires java.prefs;
    requires org.apache.poi.ooxml;
    requires com.github.librepdf.openpdf;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.annotation;

    opens com.idcardmaker.controller to javafx.fxml;
    opens com.idcardmaker to javafx.fxml;

    exports com.idcardmaker;
    exports com.idcardmaker.controller;
    exports com.idcardmaker.model;
    exports com.idcardmaker.design.model;
    exports com.idcardmaker.design.service;
    exports com.idcardmaker.design.ui;
    exports com.idcardmaker.engine;
    exports com.idcardmaker.service;
}
