package campusconnect.ui.panels;

import campusconnect.auth.Session;
import campusconnect.auth.Role;
import campusconnect.dao.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Panel saisie des notes — Admin et Enseignant. */
public class NotesPanel extends VBox {

    private TableView<InscriptionDAO.InscriptionRecord> tableInscrits;
    private TableView<InscriptionDAO.NoteRecord>        tableNotes;
    private InscriptionDAO dao;
    private int inscriptionSelectionnee = -1;

    public NotesPanel() {
        setSpacing(20);
        try { dao = new InscriptionDAO(); buildUI(); }
        catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private void buildUI() {
        Label title = new Label("⭐  Saisie des Notes"); title.getStyleClass().add("page-title");
        Label sub   = new Label("Selectionnez un groupe puis un etudiant pour saisir ses notes");
        sub.getStyleClass().add("page-subtitle");

        // ComboBox groupe
        Label lbG = new Label("Groupe :"); lbG.getStyleClass().add("field-label");
        ComboBox<String> cbGroupe = new ComboBox<>();
        cbGroupe.setPrefWidth(350);
        try {
            if (Session.estAdmin())
                new GroupeDAO().lireTous().forEach(g ->
                    cbGroupe.getItems().add(g.id() + " | " + g.nom() + " — " + g.coursCode()));
            else {
                EnseignantDAO.EnseignantRecord ens = new EnseignantDAO().lireParUtilisateur(Session.getId());
                if (ens != null)
                    new GroupeDAO().lireParEnseignant(ens.id()).forEach(g ->
                        cbGroupe.getItems().add(g.id() + " | " + g.nom() + " — " + g.coursCode()));
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        HBox rowGroupe = new HBox(12, lbG, cbGroupe); rowGroupe.setAlignment(Pos.CENTER_LEFT);

        // Table inscrits
        Label tIns = new Label("Etudiants du groupe"); tIns.getStyleClass().add("card-title");
        tableInscrits = new TableView<>();
        tableInscrits.getStyleClass().add("card");
        tableInscrits.setPrefHeight(200);

        var cMat  = col2("Matricule", 120);
        var cNom  = col2("Nom", 200);
        var cDate = col2("Date inscr.", 120);
        cMat.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().matricule()));
        cNom.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getNomComplet()));
        cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().dateInscription()));
        tableInscrits.getColumns().addAll(cMat, cNom, cDate);

        cbGroupe.setOnAction(e -> {
            String sel = cbGroupe.getValue();
            if (sel == null) return;
            int gId = Integer.parseInt(sel.split(" \\| ")[0]);
            try {
                tableInscrits.setItems(FXCollections.observableArrayList(dao.lireParGroupe(gId)));
                tableNotes.getItems().clear();
                inscriptionSelectionnee = -1;
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        tableInscrits.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                inscriptionSelectionnee = sel.id();
                chargerNotes();
            }
        });

        // Table notes
        Label tNot = new Label("Notes de l'etudiant selectionne"); tNot.getStyleClass().add("card-title");
        tableNotes = new TableView<>();
        tableNotes.getStyleClass().add("card");
        tableNotes.setPrefHeight(200);

        var nLib  = new TableColumn<InscriptionDAO.NoteRecord, String>("Libelle");
        var nVal  = new TableColumn<InscriptionDAO.NoteRecord, Double>("Valeur");
        var nCoef = new TableColumn<InscriptionDAO.NoteRecord, Integer>("Coeff.");
        var nAct  = new TableColumn<InscriptionDAO.NoteRecord, Void>("Actions");

        nLib.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().libelle()));
        nVal.setCellValueFactory(c  -> new SimpleObjectProperty<>(c.getValue().valeur()));
        nCoef.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().coefficient()));
        nLib.setPrefWidth(200); nVal.setPrefWidth(100); nCoef.setPrefWidth(80); nAct.setPrefWidth(90);

        nAct.setCellFactory(col -> new TableCell<>() {
            final Button bd = new Button("🗑");
            { bd.getStyleClass().add("btn-icon"); bd.setStyle("-fx-text-fill:#DC2626;");
              bd.setOnAction(e -> {
                  try { dao.supprimerNote(getTableView().getItems().get(getIndex()).id()); chargerNotes(); }
                  catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }
              }); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : bd); }
        });

        tableNotes.getColumns().addAll(nLib, nVal, nCoef, nAct);

        // Formulaire ajout note
        Label tForm = new Label("Ajouter une note"); tForm.getStyleClass().add("card-title");
        TextField tfLib  = new TextField(); tfLib.setPromptText("Libelle (ex: Examen Final)"); tfLib.setPrefWidth(200);
        Spinner<Double>  spVal  = new Spinner<>(0.0, 20.0, 10.0, 0.5);
        Spinner<Integer> spCoef = new Spinner<>(1, 10, 1);
        Button btnAjout = new Button("+ Ajouter"); btnAjout.getStyleClass().add("btn-primary");

        btnAjout.setOnAction(e -> {
            if (inscriptionSelectionnee == -1) {
                new Alert(Alert.AlertType.WARNING, "Selectionnez d'abord un etudiant.").show(); return;
            }
            try {
                dao.ajouterNote(inscriptionSelectionnee, spVal.getValue(), spCoef.getValue(), tfLib.getText());
                chargerNotes();
                tfLib.clear();
            } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }
        });

        HBox formRow = new HBox(12, lbl("Libelle"), tfLib, lbl("Note"), spVal, lbl("Coeff."), spCoef, btnAjout);
        formRow.setAlignment(Pos.CENTER_LEFT);
        formRow.getStyleClass().add("card");
        formRow.setPadding(new Insets(16));

        if (!cbGroupe.getItems().isEmpty()) cbGroupe.getSelectionModel().selectFirst();

        getChildren().addAll(
            new VBox(4, title, sub),
            rowGroupe,
            tIns, tableInscrits,
            tNot, tableNotes,
            tForm, formRow
        );
    }

    private void chargerNotes() {
        try {
            tableNotes.setItems(FXCollections.observableArrayList(dao.lireNotes(inscriptionSelectionnee)));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private TableColumn<InscriptionDAO.InscriptionRecord, String> col2(String t, int w) {
        var c = new TableColumn<InscriptionDAO.InscriptionRecord,String>(t); c.setPrefWidth(w); return c;
    }
    private Label lbl(String t) { var l = new Label(t); l.getStyleClass().add("field-label"); return l; }
}
