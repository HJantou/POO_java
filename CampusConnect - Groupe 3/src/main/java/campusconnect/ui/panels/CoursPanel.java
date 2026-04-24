package campusconnect.ui.panels;

import campusconnect.dao.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/** Panel Cours + Groupes — deux tables dans un même panneau. */
public class CoursPanel extends VBox {

    private TableView<CoursDAO.CoursRecord>   tableCours;
    private TableView<GroupeDAO.GroupeRecord> tableGroupes;
    private CoursDAO   coursDAO;
    private GroupeDAO  groupeDAO;
    private EnseignantDAO ensDAO;

    public CoursPanel() {
        setSpacing(24);
        try {
            coursDAO  = new CoursDAO();
            groupeDAO = new GroupeDAO();
            ensDAO    = new EnseignantDAO();
            buildUI();
            charger();
        } catch (Exception e) {
            getChildren().add(new Label("Erreur : " + e.getMessage()));
        }
    }

    private void buildUI() {
        // ── Section Cours ──────────────────────────────────────────────────
        Label tCours = new Label("📚  Cours");
        tCours.getStyleClass().add("page-title");

        Button btnAddCours = new Button("+ Nouveau cours");
        btnAddCours.getStyleClass().add("btn-primary");
        btnAddCours.setOnAction(e -> formulaireCours(null));

        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);
        HBox hCours = new HBox(12, tCours, sp1, btnAddCours);
        hCours.setAlignment(Pos.CENTER_LEFT);

        tableCours = new TableView<>();
        tableCours.getStyleClass().add("card");
        tableCours.setPrefHeight(260);

        TableColumn<CoursDAO.CoursRecord, String>  cCode  = col("Code",        100);
        TableColumn<CoursDAO.CoursRecord, String>  cInt   = col("Intitule",    200);
        TableColumn<CoursDAO.CoursRecord, Integer> cVH    = colInt("Vol. H.",   80);
        TableColumn<CoursDAO.CoursRecord, Integer> cCred  = colInt("Credits",   80);
        TableColumn<CoursDAO.CoursRecord, String>  cEns   = col("Responsable", 180);
        TableColumn<CoursDAO.CoursRecord, Void>    cAct   = new TableColumn<>("Actions");

        cCode.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().code()));
        cInt.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().intitule()));
        cVH.setCellValueFactory(c    -> new SimpleIntegerProperty(c.getValue().volumeHoraire()).asObject());
        cCred.setCellValueFactory(c  -> new SimpleIntegerProperty(c.getValue().credit()).asObject());
        cEns.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getEnseignantNom()));
        cAct.setPrefWidth(120);

        cAct.setCellFactory(col -> new TableCell<>() {
            final Button be = new Button("✏"), bd = new Button("🗑");
            { be.getStyleClass().add("btn-icon"); bd.getStyleClass().add("btn-icon");
              be.setStyle("-fx-text-fill:#2563A8;"); bd.setStyle("-fx-text-fill:#DC2626;");
              be.setOnAction(e -> formulaireCours(getTableView().getItems().get(getIndex())));
              bd.setOnAction(e -> supprimerCours(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : new HBox(4, be, bd)); }
        });

        tableCours.getColumns().addAll(cCode, cInt, cVH, cCred, cEns, cAct);

        // ── Section Groupes ────────────────────────────────────────────────
        Label tGroupes = new Label("👥  Groupes");
        tGroupes.getStyleClass().add("page-title");

        Button btnAddGroupe = new Button("+ Nouveau groupe");
        btnAddGroupe.getStyleClass().add("btn-primary");
        btnAddGroupe.setOnAction(e -> formulaireGroupe(null));

        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);
        HBox hGroupes = new HBox(12, tGroupes, sp2, btnAddGroupe);
        hGroupes.setAlignment(Pos.CENTER_LEFT);

        tableGroupes = new TableView<>();
        tableGroupes.getStyleClass().add("card");
        tableGroupes.setPrefHeight(260);

        TableColumn<GroupeDAO.GroupeRecord, String>  gNom   = col("Nom",       100);
        TableColumn<GroupeDAO.GroupeRecord, String>  gCours = col("Cours",     200);
        TableColumn<GroupeDAO.GroupeRecord, Integer> gCap   = colInt("Cap.",    70);
        TableColumn<GroupeDAO.GroupeRecord, Integer> gInsc  = colInt("Inscrits",80);
        TableColumn<GroupeDAO.GroupeRecord, String>  gEns   = col("Enseignant",180);
        TableColumn<GroupeDAO.GroupeRecord, Void>    gAct   = new TableColumn<>("Actions");

        gNom.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().nom()));
        gCours.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().coursCode() + " — " + c.getValue().coursIntitule()));
        gCap.setCellValueFactory(c   -> new SimpleIntegerProperty(c.getValue().capaciteMax()).asObject());
        gInsc.setCellValueFactory(c  -> new SimpleIntegerProperty(c.getValue().nbInscrits()).asObject());
        gEns.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getEnseignantNom()));
        gAct.setPrefWidth(120);

        gAct.setCellFactory(col -> new TableCell<>() {
            final Button bd = new Button("🗑");
            { bd.getStyleClass().add("btn-icon"); bd.setStyle("-fx-text-fill:#DC2626;");
              bd.setOnAction(e -> supprimerGroupe(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : bd); }
        });

        tableGroupes.getColumns().addAll(gNom, gCours, gCap, gInsc, gEns, gAct);

        getChildren().addAll(hCours, tableCours, hGroupes, tableGroupes);
    }

    private void charger() throws Exception {
        tableCours.setItems(FXCollections.observableArrayList(coursDAO.lireTous()));
        tableGroupes.setItems(FXCollections.observableArrayList(groupeDAO.lireTous()));
    }

    private void formulaireCours(CoursDAO.CoursRecord rec) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(rec == null ? "Nouveau cours" : "Modifier cours");
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));

        TextField tfCode = champ("Code", rec != null ? rec.code() : "");
        TextField tfInt  = champ("Intitule", rec != null ? rec.intitule() : "");
        Spinner<Integer> spVH  = new Spinner<>(1, 200, rec != null ? rec.volumeHoraire() : 30);
        Spinner<Integer> spCr  = new Spinner<>(0,  10, rec != null ? rec.credit() : 3);

        // ComboBox enseignants
        ComboBox<String> cbEns = new ComboBox<>();
        cbEns.getItems().add("-- Aucun --");
        List<EnseignantDAO.EnseignantRecord> ens;
        try { ens = ensDAO.lireTous(); ens.forEach(e -> cbEns.getItems().add(e.id() + " | " + e.getNomComplet())); }
        catch (Exception ex) { ens = List.of(); }
        cbEns.getSelectionModel().selectFirst();

        g.addRow(0, lbl("Code"),        tfCode);
        g.addRow(1, lbl("Intitule"),    tfInt);
        g.addRow(2, lbl("Volume h."),   spVH);
        g.addRow(3, lbl("Credits"),     spCr);
        g.addRow(4, lbl("Responsable"), cbEns);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    Integer ensId = null;
                    String sel = cbEns.getValue();
                    if (sel != null && !sel.startsWith("--"))
                        ensId = Integer.parseInt(sel.split(" \\| ")[0]);

                    if (rec == null)
                        coursDAO.creer(tfCode.getText(), tfInt.getText(), spVH.getValue(), spCr.getValue(), ensId);
                    else
                        coursDAO.mettreAJour(rec.id(), tfCode.getText(), tfInt.getText(), spVH.getValue(), spCr.getValue(), ensId);
                    charger();
                } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }
            }
        });
    }

    private void formulaireGroupe(GroupeDAO.GroupeRecord rec) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Nouveau groupe");
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));

        TextField tfNom = champ("ex: TD1", "");
        Spinner<Integer> spCap = new Spinner<>(1, 500, 30);

        ComboBox<String> cbCours = new ComboBox<>();
        ComboBox<String> cbEns   = new ComboBox<>();
        cbEns.getItems().add("-- Aucun --");

        try {
            coursDAO.lireTous().forEach(c -> cbCours.getItems().add(c.id() + " | " + c.code() + " — " + c.intitule()));
            ensDAO.lireTous().forEach(e  -> cbEns.getItems().add(e.id() + " | " + e.getNomComplet()));
        } catch (Exception ex) { ex.printStackTrace(); }

        if (!cbCours.getItems().isEmpty()) cbCours.getSelectionModel().selectFirst();
        cbEns.getSelectionModel().selectFirst();

        g.addRow(0, lbl("Nom"),          tfNom);
        g.addRow(1, lbl("Capacite"),     spCap);
        g.addRow(2, lbl("Cours"),        cbCours);
        g.addRow(3, lbl("Enseignant"),   cbEns);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int coursId = Integer.parseInt(cbCours.getValue().split(" \\| ")[0]);
                    String selEns = cbEns.getValue();
                    Integer ensId = (selEns != null && !selEns.startsWith("--"))
                        ? Integer.parseInt(selEns.split(" \\| ")[0]) : null;
                    groupeDAO.creer(tfNom.getText(), spCap.getValue(), coursId, ensId);
                    charger();
                } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }
            }
        });
    }

    private void supprimerCours(CoursDAO.CoursRecord r) {
        new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le cours " + r.code() + " ?",
            ButtonType.YES, ButtonType.NO).showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) try { coursDAO.supprimer(r.id()); charger(); }
            catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        });
    }

    private void supprimerGroupe(GroupeDAO.GroupeRecord r) {
        new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le groupe " + r.nom() + " ?",
            ButtonType.YES, ButtonType.NO).showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) try { groupeDAO.supprimer(r.id()); charger(); }
            catch (Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        });
    }

    private <T> TableColumn<T, String>  col(String t, int w)    { var c = new TableColumn<T,String>(t);  c.setPrefWidth(w); return c; }
    private <T> TableColumn<T, Integer> colInt(String t, int w)  { var c = new TableColumn<T,Integer>(t); c.setPrefWidth(w); return c; }
    private TextField champ(String p, String v) { var tf=new TextField(v); tf.setPromptText(p); tf.setPrefWidth(220); return tf; }
    private Label lbl(String t) { var l=new Label(t); l.getStyleClass().add("field-label"); return l; }
}
