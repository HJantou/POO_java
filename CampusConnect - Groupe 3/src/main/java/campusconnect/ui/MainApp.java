package campusconnect.ui;

import campusconnect.dao.DatabaseManager;
import campusconnect.ui.controllers.LoginController;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application CampusConnect.
 * Initialise la base de données et affiche l'écran de login.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialisation de la base de données
        DatabaseManager.getInstance();

        // Afficher l'écran de login
        new LoginController().show(primaryStage);
    }

    @Override
    public void stop() {
        // Fermeture propre de la connexion SQLite
        try { DatabaseManager.getInstance().fermer(); }
        catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        launch(args);
    }
}
