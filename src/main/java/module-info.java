module com.example.musicgof2 {

    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires org.json;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;

    opens musicgo to javafx.fxml;
    exports musicgo;

    opens musicgo.control to javafx.fxml;
    exports musicgo.control;

    exports musicgo.model;
    exports musicgo.control.gestion;
    opens musicgo.control.gestion to javafx.fxml;
}