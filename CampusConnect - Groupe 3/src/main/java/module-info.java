module campusconnect {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Ouvre le package UI à JavaFX pour qu'il puisse instancier MainApp
    opens campusconnect.ui to javafx.graphics, javafx.fxml;
    opens campusconnect.ui.controllers to javafx.graphics, javafx.fxml;
    opens campusconnect.ui.panels to javafx.graphics, javafx.fxml;

    // Exporte les packages nécessaires
    exports campusconnect.ui;
    exports campusconnect.ui.controllers;
    exports campusconnect.ui.panels;
    exports campusconnect.auth;
    exports campusconnect.dao;
}