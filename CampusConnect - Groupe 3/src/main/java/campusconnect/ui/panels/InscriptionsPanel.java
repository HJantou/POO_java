package campusconnect.ui.panels;

import campusconnect.dao.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Panel Inscriptions — inscrire un étudiant dans un groupe (Admin). */
public class InscriptionsPanel extends VBox {

    private TableView<InscriptionDAO.InscriptionRecord> table;
    private InscriptionDAO dao;

    public InscriptionsPanel() {
        setSpacing(20);
        try { dao = new InscriptionDAO(); buildUI(); }
        catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private void buildUI() {
        Label title = new Label("📝  Inscriptions"); title.getStyleClass().add("page-title");
        Label sub   = new Label("Inscrire un etudiant dans un groupe"); sub.getStyleClass().add("page-subtitle");

        // Sélecteur groupe
        Label lbGroupe = new Label("Selectionner un groupe :");
        lbGroupe.getStyleClass().add("field-label");
        ComboBox<String> cbGroupe = new ComboBox<>();
        cbGroupe.setPrefWidth(350);

        try {
            new GroupeDAO().lireTous().forEach(g ->
                cbGroupe.getItems().add(g.id() + " | " + g.nom() + " — " + g.coursCode()
                    + " (" + g.nbInscrits() + "/" + g.capaciteMax() + ")"));
        } catch (Exception ex) { ex.printStackTrace(); }

        Button btnInscrire = new Button("+ Inscrire un etudiant");
        btnInscrire.getStyleClass().add("btn-primary");
        btnInscrire.setOnAction(e -> {
            String sel = cbGroupe.getValue();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Selectionnez un groupe.").show(); return; }
            int gId = Integer.parseInt(sel.split(" \\| ")[0]);
            formulaireInscription(gId);
        });

        HBox row = new HBox(12, lbGroupe, cbGroupe, btnInscrire);
        row.setAlignment(Pos.CENTER_LEFT);

        // Table des inscrits
        table = new TableView<>();
        table.getStyleClass().add("card");
        table.setPrefHeight(420);
        VBox.setVgrow(table, Priority.ALWAYS);

        var cMat   = col("Matricule",    120);
        var cNom   = col("Nom",          180);
        var cCours = col("Cours",        200);
        var cDate  = col("Date inscr.",  120);
        var cAct   = new TableColumn<InscriptionDAO.InscriptionRecord, Void>("Actions");

        cMat.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().matricule()));
        cNom.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getNomComplet()));
        cCours.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().coursCode() + " — " + c.getValue().coursNom()));
        cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().dateInscription()));
        cAct.setPrefWidth(90);

        cAct.setCellFactory(col -> new TableCell<>() {
            final Button bd = new Button("🗑 Desinscrire");
            { bd.getStyleClass().add("btn-danger"); bd.setStyle("-fx-font-size:10px;");
              bd.setOnAction(e -> desinscrire(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : bd); }
        });

        table.getColumns().addAll(cMat, cNom, cCours, cDate, cAct);

        // Charger les inscrits quand on change de groupe
        cbGroupe.setOnAction(e -> {
            String sel = cbGroupe.getValue();
            if (sel == null) return;
            int gId = Integer.parseInt(sel.split(" \\| ")[0]);
            try {
                table.setItems(FXCollections.observableArrayList(dao.lireParGroupe(gId)));
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        getChildren().addAll(new VBox(4, title, sub), row, table);
    }

    private void formulaireInscription(int groupeId) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Inscrire un etudiant");
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));

        ComboBox<String> cbEtu = new ComboBox<>();
        try {
            new EtudiantDAO().lireTous().forEach(e ->
                cbEtu.getItems().add(e.id() + " | " + e.matricule() + " — " + e.getNomComplet()));
        } catch (Exception ex) { ex.printStackTrace(); }
        if (!cbEtu.getItems().isEmpty()) cbEtu.getSelectionModel().selectFirst();

        g.addRow(0, new Label("Etudiant :"), cbEtu);
        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int eId = Integer.parseInt(cbEtu.getValue().split(" \\| ")[0]);
                    dao.inscrire(eId, groupeId);
                    table.setItems(FXCollections.observableArrayList(dao.lireParGroupe(groupeId)));
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + ex.getMessage()).show();
                }
            }
        });
    }

    private void desinscrire(InscriptionDAO.InscriptionRecord r) {
        new Alert(Alert.AlertType.CONFIRMATION,
            "Desinscrire " + r.getNomComplet() + " ?", ButtonType.YES, ButtonType.NO)
            .showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) try { dao.desinscrire(r.id()); }
            catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        });
    }

    private TableColumn<InscriptionDAO.InscriptionRecord, String> col(String t, int w) {
        var c = new TableColumn<InscriptionDAO.InscriptionRecord, String>(t); c.setPrefWidth(w); return c;
    }
}
