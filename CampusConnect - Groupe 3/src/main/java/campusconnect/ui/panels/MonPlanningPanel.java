package campusconnect.ui.panels;

import campusconnect.auth.Session;
import campusconnect.dao.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

public class MonPlanningPanel extends VBox {
    public MonPlanningPanel() {
        setSpacing(16);
        Label title = new Label("📅  Mon Planning"); title.getStyleClass().add("page-title");
        getChildren().add(title);
        try {
            List<SeanceDAO.SeanceRecord> seances;
            if (Session.estEnseignant()) {
                EnseignantDAO.EnseignantRecord ens =
                    new EnseignantDAO().lireParUtilisateur(Session.getId());
                seances = ens != null
                    ? new SeanceDAO().lireParEnseignant(ens.id())
                    : List.of();
            } else {
                EtudiantDAO.EtudiantRecord etu =
                    new EtudiantDAO().lireParUtilisateur(Session.getId());
                if (etu == null) { getChildren().add(new Label("Profil introuvable.")); return; }
                // Planning via les groupes de l'étudiant
                seances = new java.util.ArrayList<>();
                for (InscriptionDAO.InscriptionRecord insc :
                        new InscriptionDAO().lireParEtudiant(etu.id())) {
                    // On récupère le groupe_id depuis l'inscription
                    seances.addAll(new SeanceDAO().lireTous().stream()
                        .filter(s -> s.groupeNom().equals(insc.groupeNom()))
                        .toList());
                }
            }

            TableView<SeanceDAO.SeanceRecord> tbl = new TableView<>();
            tbl.getStyleClass().add("card"); tbl.setPrefHeight(500);
            VBox.setVgrow(tbl, Priority.ALWAYS);

            var cDate  = col("Date",        120);
            var cCren  = col("Creneau",     120);
            var cGroupe= col("Groupe",      120);
            var cCours = col("Cours",       200);
            var cSalle = col("Salle",       120);
            var cEns   = col("Enseignant",  160);

            cDate.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().dateSeance()));
            cCren.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getCreneau()));
            cGroupe.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().groupeNom()));
            cCours.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().coursNom()));
            cSalle.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().salleId()));
            cEns.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getEnseignantNom()));

            tbl.getColumns().addAll(cDate, cCren, cGroupe, cCours, cSalle, cEns);
            tbl.setItems(FXCollections.observableArrayList(seances));
            getChildren().add(tbl);

        } catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private TableColumn<SeanceDAO.SeanceRecord,String> col(String t, int w) {
        var c = new TableColumn<SeanceDAO.SeanceRecord,String>(t); c.setPrefWidth(w); return c;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
//  RelevesPanel — Enseignant : relevés de ses groupes
// ══════════════════════════════════════════════════════════════════════════════