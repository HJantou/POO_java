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

public class MesNotesPanel extends VBox {
    public MesNotesPanel() {
        setSpacing(16);
        Label title = new Label("📋  Mes Notes"); title.getStyleClass().add("page-title");
        getChildren().add(title);
        try {
            EtudiantDAO.EtudiantRecord etu =
                new EtudiantDAO().lireParUtilisateur(Session.getId());
            if (etu == null) { getChildren().add(new Label("Profil introuvable.")); return; }

            InscriptionDAO iDao = new InscriptionDAO();
            for (InscriptionDAO.InscriptionRecord ins : iDao.lireParEtudiant(etu.id())) {
                VBox card = new VBox(8); card.getStyleClass().add("card");
                Label lCours = new Label(ins.coursCode() + " — " + ins.coursNom() + "  |  " + ins.groupeNom());
                lCours.getStyleClass().add("card-title");
                card.getChildren().add(lCours);

                for (InscriptionDAO.NoteRecord n : iDao.lireNotes(ins.id())) {
                    HBox row = new HBox(16); row.setPadding(new Insets(3, 0, 3, 12));
                    Label lLib  = new Label(n.libelle()); lLib.setPrefWidth(200);
                    Label lVal  = new Label(n.valeur() + " / 20");
                    lVal.setStyle("-fx-font-weight:bold; -fx-text-fill:#2563A8;");
                    Label lCoef = new Label("coeff. " + n.coefficient());
                    lCoef.setStyle("-fx-text-fill:#64748B;");
                    row.getChildren().addAll(lLib, lVal, lCoef);
                    card.getChildren().add(row);
                }
                getChildren().add(card);
            }
        } catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
//  MonRelevePanel — Etudiant
// ══════════════════════════════════════════════════════════════════════════════