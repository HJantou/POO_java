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

public class RelevesPanel extends VBox {
    public RelevesPanel() {
        setSpacing(16);
        Label title = new Label("📋  Releves de Notes"); title.getStyleClass().add("page-title");
        getChildren().add(title);
        try {
            EnseignantDAO.EnseignantRecord ens =
                new EnseignantDAO().lireParUtilisateur(Session.getId());
            if (ens == null) { getChildren().add(new Label("Profil introuvable.")); return; }

            InscriptionDAO iDao = new InscriptionDAO();
            for (GroupeDAO.GroupeRecord g : new GroupeDAO().lireParEnseignant(ens.id())) {
                VBox card = new VBox(8); card.getStyleClass().add("card");
                Label lNom = new Label(g.nom() + " — " + g.coursCode() + " : " + g.coursIntitule());
                lNom.getStyleClass().add("card-title");
                card.getChildren().add(lNom);

                for (InscriptionDAO.InscriptionRecord ins : iDao.lireParGroupe(g.id())) {
                    double moy = iDao.calculerMoyenne(ins.id());
                    HBox row = new HBox(16);
                    row.setPadding(new Insets(4, 0, 4, 0));
                    Label lEtu  = new Label(ins.getNomComplet() + " (" + ins.matricule() + ")");
                    lEtu.setPrefWidth(220);
                    Label lMoy  = new Label(String.format("%.2f / 20", moy));
                    lMoy.setStyle("-fx-font-weight:bold; -fx-text-fill:#1B3A5C;");
                    Label lMent = mention(ins.getMention(moy));
                    row.getChildren().addAll(lEtu, lMoy, lMent);
                    card.getChildren().add(row);
                }
                getChildren().add(card);
            }
        } catch (Exception e) { getChildren().add(new Label("Erreur : " + e.getMessage())); }
    }

    private Label mention(String m) {
        Label l = new Label(m);
        String style = switch (m) {
            case "Tres Bien" -> "mention-tb";
            case "Bien"      -> "mention-b";
            case "Assez Bien"-> "mention-ab";
            case "Passable"  -> "mention-p";
            default          -> "mention-aj";
        };
        l.getStyleClass().add(style);
        return l;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
//  MesNotesPanel — Etudiant
// ══════════════════════════════════════════════════════════════════════════════