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

public class MonRelevePanel extends VBox {
    public MonRelevePanel() {
        setSpacing(16);
        Label title = new Label("📄  Mon Releve de Notes"); title.getStyleClass().add("page-title");
        getChildren().add(title);
        try {
            EtudiantDAO.EtudiantRecord etu =
                new EtudiantDAO().lireParUtilisateur(Session.getId());
            if (etu == null) { getChildren().add(new Label("Profil introuvable.")); return; }

            // En-tête identité
            VBox idCard = new VBox(6); idCard.getStyleClass().add("card");
            idCard.setStyle("-fx-background-color:#EEF2FF;");
            idCard.getChildren().addAll(
                label("Etudiant : " + etu.getNomComplet(), true),
                label("Matricule : " + etu.matricule(), false),
                label("Filiere : " + etu.filiere() + "  —  Annee " + etu.anneeEtude(), false)
            );
            getChildren().add(idCard);

            InscriptionDAO iDao = new InscriptionDAO();
            for (InscriptionDAO.InscriptionRecord ins : iDao.lireParEtudiant(etu.id())) {
                double moy = iDao.calculerMoyenne(ins.id());
                VBox card = new VBox(8); card.getStyleClass().add("card");

                HBox header = new HBox(16);
                Label lCours = new Label(ins.coursCode() + " — " + ins.coursNom());
                lCours.getStyleClass().add("card-title");
                lCours.setPrefWidth(300);
                Label lMoy   = new Label(String.format("Moyenne : %.2f / 20", moy));
                lMoy.setStyle("-fx-font-weight:bold; -fx-font-size:14px; -fx-text-fill:#1B3A5C;");
                Label lMent  = mention(ins.getMention(moy));
                header.getChildren().addAll(lCours, lMoy, lMent);

                card.getChildren().add(header);

                for (InscriptionDAO.NoteRecord n : iDao.lireNotes(ins.id())) {
                    HBox row = new HBox(16); row.setPadding(new Insets(2, 0, 2, 16));
                    row.getChildren().addAll(
                        label(n.libelle(), false),
                        label(n.valeur() + " / 20", true),
                        label("coeff. " + n.coefficient(), false)
                    );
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

    private Label label(String t, boolean bold) {
        Label l = new Label(t);
        l.setPrefWidth(220);
        if (bold) l.setStyle("-fx-font-weight:bold;");
        else l.setStyle("-fx-text-fill:#475569;");
        return l;
    }
}
