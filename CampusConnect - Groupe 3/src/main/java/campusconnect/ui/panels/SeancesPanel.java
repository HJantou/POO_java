package campusconnect.ui.panels;

import campusconnect.dao.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;

/** Panel Planification des séances (Admin). */
public class SeancesPanel extends VBox {

    private TableView<SeanceDAO.SeanceRecord> table;
    private SeanceDAO dao;

    public SeancesPanel() {
        setSpacing(20);
        try { dao = new SeanceDAO(); buildUI(); charger(); }
        catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private void buildUI() {
        Label title = new Label("📅  Planification des Seances"); title.getStyleClass().add("page-title");
        Label sub   = new Label("Creer et supprimer des seances de cours"); sub.getStyleClass().add("page-subtitle");

        Button btnAdd = new Button("+ Nouvelle seance"); btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> formulaire());

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(4, title, sub), sp, btnAdd);
        header.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>();
        table.getStyleClass().add("card");
        table.setPrefHeight(520);
        VBox.setVgrow(table, Priority.ALWAYS);

        var cDate  = col("Date",        120);
        var cCren  = col("Creneau",     130);
        var cGroupe= col("Groupe",      120);
        var cCours = col("Cours",       200);
        var cSalle = col("Salle",       120);
        var cEns   = col("Enseignant",  180);
        var cAct   = new TableColumn<SeanceDAO.SeanceRecord, Void>("Actions");

        cDate.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().dateSeance()));
        cCren.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getCreneau()));
        cGroupe.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().groupeNom()));
        cCours.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().coursCode() + " — " + c.getValue().coursNom()));
        cSalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().salleId()));
        cEns.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getEnseignantNom()));
        cAct.setPrefWidth(80);

        cAct.setCellFactory(col -> new TableCell<>() {
            final Button bd = new Button("🗑");
            { bd.getStyleClass().add("btn-icon"); bd.setStyle("-fx-text-fill:#DC2626;");
              bd.setOnAction(e -> supprimer(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : bd); }
        });

        table.getColumns().addAll(cDate, cCren, cGroupe, cCours, cSalle, cEns, cAct);
        getChildren().addAll(header, table);
    }

    private void charger() throws Exception {
        table.setItems(FXCollections.observableArrayList(dao.lireTous()));
    }

    private void formulaire() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Nouvelle seance");
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));

        // Groupe
        ComboBox<String> cbGroupe = new ComboBox<>();
        // Enseignant
        ComboBox<String> cbEns = new ComboBox<>();
        // Salle
        ComboBox<String> cbSalle = new ComboBox<>();
        // Date
        DatePicker dp = new DatePicker(LocalDate.now());
        // Heures
        ComboBox<String> cbDeb = heureCombo();
        ComboBox<String> cbFin = heureCombo();
        cbFin.setValue("10:00");

        try {
            new GroupeDAO().lireTous().forEach(gr ->
                cbGroupe.getItems().add(gr.id() + " | " + gr.nom() + " — " + gr.coursCode()));
            new EnseignantDAO().lireTous().forEach(e ->
                cbEns.getItems().add(e.id() + " | " + e.getNomComplet()));
            new SalleDAO().lireTous().forEach(s ->
                cbSalle.getItems().add(s.id() + " | " + s.idSalle() + " (" + s.capacite() + ")"));
        } catch (Exception ex) { ex.printStackTrace(); }

        if (!cbGroupe.getItems().isEmpty()) cbGroupe.getSelectionModel().selectFirst();
        if (!cbEns.getItems().isEmpty())    cbEns.getSelectionModel().selectFirst();
        if (!cbSalle.getItems().isEmpty())  cbSalle.getSelectionModel().selectFirst();

        g.addRow(0, lbl("Groupe"),     cbGroupe);
        g.addRow(1, lbl("Enseignant"), cbEns);
        g.addRow(2, lbl("Salle"),      cbSalle);
        g.addRow(3, lbl("Date"),       dp);
        g.addRow(4, lbl("Heure debut"),cbDeb);
        g.addRow(5, lbl("Heure fin"),  cbFin);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int gId  = Integer.parseInt(cbGroupe.getValue().split(" \\| ")[0]);
                    int eId  = Integer.parseInt(cbEns.getValue().split(" \\| ")[0]);
                    int sId  = Integer.parseInt(cbSalle.getValue().split(" \\| ")[0]);
                    dao.creer(gId, eId, sId, dp.getValue().toString(),
                              cbDeb.getValue(), cbFin.getValue());
                    charger();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + ex.getMessage()).show();
                }
            }
        });
    }

    private ComboBox<String> heureCombo() {
        ComboBox<String> cb = new ComboBox<>();
        for (int h = 6; h <= 20; h++)
            for (int m : new int[]{0, 30})
                cb.getItems().add(String.format("%02d:%02d", h, m));
        cb.setValue("08:00");
        return cb;
    }

    private void supprimer(SeanceDAO.SeanceRecord r) {
        new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la seance du " + r.dateSeance() + " ?",
            ButtonType.YES, ButtonType.NO).showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) try { dao.supprimer(r.id()); charger(); }
            catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        });
    }

    private TableColumn<SeanceDAO.SeanceRecord, String> col(String t, int w) {
        var c = new TableColumn<SeanceDAO.SeanceRecord,String>(t); c.setPrefWidth(w); return c;
    }
    private Label lbl(String t) { var l = new Label(t); l.getStyleClass().add("field-label"); return l; }
}
