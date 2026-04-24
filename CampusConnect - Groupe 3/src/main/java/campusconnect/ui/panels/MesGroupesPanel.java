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

public class MesGroupesPanel extends VBox {
    public MesGroupesPanel() {
        setSpacing(16);
        Label title = new Label("👥  Mes Groupes"); title.getStyleClass().add("page-title");
        try {
            EnseignantDAO.EnseignantRecord ens =
                new EnseignantDAO().lireParUtilisateur(Session.getId());
            if (ens == null) { getChildren().addAll(title, new Label("Profil introuvable.")); return; }

            List<GroupeDAO.GroupeRecord> groupes = new GroupeDAO().lireParEnseignant(ens.id());
            getChildren().add(title);

            for (GroupeDAO.GroupeRecord g : groupes) {
                VBox card = new VBox(8); card.getStyleClass().add("card");
                Label lNom   = new Label(g.nom() + "  —  " + g.coursCode() + " : " + g.coursIntitule());
                lNom.getStyleClass().add("card-title");
                Label lCap   = new Label("Inscrits : " + g.nbInscrits() + " / " + g.capaciteMax());
                lCap.setStyle("-fx-text-fill:#475569;");

                // Table des inscrits
                TableView<InscriptionDAO.InscriptionRecord> tbl = new TableView<>();
                tbl.setPrefHeight(160);
                var cMat  = new TableColumn<InscriptionDAO.InscriptionRecord,String>("Matricule");
                var cNom2 = new TableColumn<InscriptionDAO.InscriptionRecord,String>("Etudiant");
                var cDate = new TableColumn<InscriptionDAO.InscriptionRecord,String>("Inscrit le");
                cMat.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().matricule()));
                cNom2.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomComplet()));
                cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().dateInscription()));
                cMat.setPrefWidth(120); cNom2.setPrefWidth(200); cDate.setPrefWidth(120);
                tbl.getColumns().addAll(cMat, cNom2, cDate);
                tbl.setItems(FXCollections.observableArrayList(
                    new InscriptionDAO().lireParGroupe(g.id())));

                card.getChildren().addAll(lNom, lCap, tbl);
                getChildren().add(card);
            }
        } catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
//  MonPlanningPanel — Enseignant ET Etudiant
// ══════════════════════════════════════════════════════════════════════════════