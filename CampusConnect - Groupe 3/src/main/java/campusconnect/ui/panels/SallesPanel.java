package campusconnect.ui.panels;

import campusconnect.dao.SalleDAO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Panel CRUD — Salles. */
public class SallesPanel extends VBox {

    private TableView<SalleDAO.SalleRecord> table;
    private SalleDAO dao;

    public SallesPanel() {
        setSpacing(20);
        try { dao = new SalleDAO(); buildUI(); charger(); }
        catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private void buildUI() {
        Label title = new Label("🏫  Gestion des Salles"); title.getStyleClass().add("page-title");
        Label sub   = new Label("Enregistrer et gerer les salles de cours"); sub.getStyleClass().add("page-subtitle");

        Button btnAdd = new Button("+ Nouvelle salle"); btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> formulaire(null));

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(4, title, sub), sp, btnAdd);
        header.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>();
        table.getStyleClass().add("card");
        table.setPrefHeight(500);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<SalleDAO.SalleRecord, String>  cId   = new TableColumn<>("Identifiant");
        TableColumn<SalleDAO.SalleRecord, String>  cType = new TableColumn<>("Type");
        TableColumn<SalleDAO.SalleRecord, Integer> cCap  = new TableColumn<>("Capacite");
        TableColumn<SalleDAO.SalleRecord, Void>    cAct  = new TableColumn<>("Actions");

        cId.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().idSalle()));
        cType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().type()));
        cCap.setCellValueFactory(c  -> new SimpleIntegerProperty(c.getValue().capacite()).asObject());

        cId.setPrefWidth(200); cType.setPrefWidth(200); cCap.setPrefWidth(100); cAct.setPrefWidth(120);

        cAct.setCellFactory(col -> new TableCell<>() {
            final Button be = new Button("✏"), bd = new Button("🗑");
            { be.getStyleClass().add("btn-icon"); bd.getStyleClass().add("btn-icon");
              be.setStyle("-fx-text-fill:#2563A8;"); bd.setStyle("-fx-text-fill:#DC2626;");
              be.setOnAction(e -> formulaire(getTableView().getItems().get(getIndex())));
              bd.setOnAction(e -> supprimer(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : new HBox(4, be, bd)); }
        });

        table.getColumns().addAll(cId, cType, cCap, cAct);
        getChildren().addAll(header, table);
    }

    private void charger() throws Exception {
        table.setItems(FXCollections.observableArrayList(dao.lireTous()));
    }

    private void formulaire(SalleDAO.SalleRecord rec) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(rec == null ? "Nouvelle salle" : "Modifier salle");

        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));

        TextField tfId = new TextField(rec != null ? rec.idSalle() : "");
        tfId.setPromptText("ex: Amphi A"); tfId.setPrefWidth(200);
        if (rec != null) tfId.setDisable(true);

        Spinner<Integer> spCap = new Spinner<>(1, 1000, rec != null ? rec.capacite() : 30);

        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("AMPHI", "SALLE_COURS", "SALLE_TP");
        cbType.setValue(rec != null ? rec.type() : "SALLE_COURS");

        g.addRow(0, lbl("Identifiant"), tfId);
        g.addRow(1, lbl("Capacite"),    spCap);
        g.addRow(2, lbl("Type"),        cbType);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    if (rec == null)
                        dao.creer(tfId.getText(), spCap.getValue(), cbType.getValue());
                    else
                        dao.mettreAJour(rec.id(), spCap.getValue(), cbType.getValue());
                    charger();
                } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }
            }
        });
    }

    private void supprimer(SalleDAO.SalleRecord rec) {
        new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la salle " + rec.idSalle() + " ?",
            ButtonType.YES, ButtonType.NO).showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) try { dao.supprimer(rec.id()); charger(); }
            catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        });
    }

    private Label lbl(String t) { var l = new Label(t); l.getStyleClass().add("field-label"); return l; }
}
