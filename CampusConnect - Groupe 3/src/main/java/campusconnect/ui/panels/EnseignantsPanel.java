package campusconnect.ui.panels;

import campusconnect.auth.Role;
import campusconnect.dao.EnseignantDAO;
import campusconnect.dao.UtilisateurDAO;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Panel CRUD — Enseignants (Administrateur uniquement). */
public class EnseignantsPanel extends VBox {

    private TableView<EnseignantDAO.EnseignantRecord> table;
    private EnseignantDAO dao;

    public EnseignantsPanel() {
        setSpacing(20);
        try {
            dao = new EnseignantDAO();
            buildUI();
            charger();
        } catch (Exception e) {
            getChildren().add(new Label("Erreur : " + e.getMessage()));
        }
    }

    private void buildUI() {
        Label title    = new Label("👨‍🏫  Gestion des Enseignants");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Ajouter, modifier et supprimer des enseignants");
        subtitle.getStyleClass().add("page-subtitle");

        Button btnAjouter = new Button("+ Nouvel enseignant");
        btnAjouter.getStyleClass().add("btn-primary");
        btnAjouter.setOnAction(e -> afficherFormulaire(null));

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(4, title, subtitle), spacer, btnAjouter);
        header.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>();
        table.getStyleClass().add("card");
        table.setPrefHeight(500);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<EnseignantDAO.EnseignantRecord, String> colNom   = new TableColumn<>("Nom Complet");
        TableColumn<EnseignantDAO.EnseignantRecord, String> colStat  = new TableColumn<>("Statut");
        TableColumn<EnseignantDAO.EnseignantRecord, String> colDept  = new TableColumn<>("Departement");
        TableColumn<EnseignantDAO.EnseignantRecord, String> colEmail = new TableColumn<>("Email");
        TableColumn<EnseignantDAO.EnseignantRecord, String> colLogin = new TableColumn<>("Login");
        TableColumn<EnseignantDAO.EnseignantRecord, Void>   colAct   = new TableColumn<>("Actions");

        colNom.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getNomComplet()));
        colStat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().statut()));
        colDept.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().departement()));
        colEmail.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().email()));
        colLogin.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().login()));

        colNom.setPrefWidth(200); colStat.setPrefWidth(120);
        colDept.setPrefWidth(160); colEmail.setPrefWidth(200);
        colLogin.setPrefWidth(120); colAct.setPrefWidth(120);

        colAct.setCellFactory(col -> new TableCell<>() {
            final Button btnEdit = new Button("✏");
            final Button btnDel  = new Button("🗑");
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon");
                btnEdit.setStyle("-fx-text-fill:#2563A8;");
                btnDel.setStyle("-fx-text-fill:#DC2626;");
                btnEdit.setOnAction(e -> afficherFormulaire(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e  -> supprimer(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(4, btnEdit, btnDel));
            }
        });

        table.getColumns().addAll(colNom, colStat, colDept, colEmail, colLogin, colAct);
        getChildren().addAll(header, table);
    }

    private void charger() throws Exception {
        table.setItems(FXCollections.observableArrayList(dao.lireTous()));
    }

    private void afficherFormulaire(EnseignantDAO.EnseignantRecord rec) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(rec == null ? "Nouvel enseignant" : "Modifier enseignant");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField    tfLogin  = champ("Login",      rec != null ? rec.login()       : "");
        PasswordField tfMdp   = new PasswordField();
        tfMdp.setPromptText(rec == null ? "Mot de passe" : "Laisser vide = inchange");
        TextField    tfNom    = champ("Nom",         rec != null ? rec.nom()         : "");
        TextField    tfPrenom = champ("Prenom",      rec != null ? rec.prenom()      : "");
        TextField    tfEmail  = champ("Email",       rec != null ? rec.email()       : "");
        TextField    tfStat   = champ("Statut",      rec != null ? rec.statut()      : "PERMANENT");
        TextField    tfDept   = champ("Departement", rec != null ? rec.departement() : "");

        int r = 0;
        grid.addRow(r++, lbl("Login"),        tfLogin);
        if (rec == null) grid.addRow(r++, lbl("Mot de passe"), tfMdp);
        grid.addRow(r++, lbl("Nom"),          tfNom);
        grid.addRow(r++, lbl("Prenom"),       tfPrenom);
        grid.addRow(r++, lbl("Email"),        tfEmail);
        grid.addRow(r++, lbl("Statut"),       tfStat);
        grid.addRow(r++, lbl("Departement"),  tfDept);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm());

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    if (rec == null) {
                        UtilisateurDAO udao = new UtilisateurDAO();
                        int uid = udao.creerUtilisateur(
                            tfLogin.getText(), tfMdp.getText(), Role.ENSEIGNANT,
                            tfNom.getText(), tfPrenom.getText(), tfEmail.getText());
                        dao.creer(uid, tfStat.getText(), tfDept.getText());
                    } else {
                        dao.mettreAJour(rec.id(), tfStat.getText(), tfDept.getText(),
                            tfNom.getText(), tfPrenom.getText(), tfEmail.getText());
                    }
                    charger();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + ex.getMessage()).show();
                }
            }
        });
    }

    private void supprimer(EnseignantDAO.EnseignantRecord rec) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer " + rec.getNomComplet() + " ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.supprimer(rec.id()); charger(); }
                catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).show();
                }
            }
        });
    }

    private TextField champ(String prompt, String val) {
        TextField tf = new TextField(val); tf.setPromptText(prompt); tf.setPrefWidth(220); return tf;
    }
    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("field-label"); return l; }
}
