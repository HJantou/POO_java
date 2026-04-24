package campusconnect.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO pour les séances — avec vérification des conflits horaires. */
public class SeanceDAO {

    private final Connection conn;

    public SeanceDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public int creer(int groupeId, int enseignantId, int salleId,
                     String date, String heureDebut, String heureFin) throws SQLException {
        // Conflit salle
        verifierConflitSalle(salleId, date, heureDebut, heureFin, -1);
        // Conflit enseignant
        verifierConflitEnseignant(enseignantId, date, heureDebut, heureFin, -1);
        // Conflit groupe
        verifierConflitGroupe(groupeId, date, heureDebut, heureFin, -1);

        String sql = "INSERT INTO seances(groupe_id,enseignant_id,salle_id,date_seance,heure_debut,heure_fin) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, groupeId); ps.setInt(2, enseignantId); ps.setInt(3, salleId);
            ps.setString(4, date); ps.setString(5, heureDebut); ps.setString(6, heureFin);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys(); return k.next() ? k.getInt(1) : -1;
        }
    }

    private void verifierConflitSalle(int salleId, String date,
                                       String debut, String fin, int excludeId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM seances
            WHERE salle_id=? AND date_seance=? AND id != ?
              AND heure_debut < ? AND heure_fin > ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salleId); ps.setString(2, date); ps.setInt(3, excludeId);
            ps.setString(4, fin); ps.setString(5, debut);
            if (ps.executeQuery().getInt(1) > 0)
                throw new SQLException("[Conflit SALLE] La salle est deja occupee sur ce creneau.");
        }
    }

    private void verifierConflitEnseignant(int ensId, String date,
                                            String debut, String fin, int excludeId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM seances
            WHERE enseignant_id=? AND date_seance=? AND id != ?
              AND heure_debut < ? AND heure_fin > ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ensId); ps.setString(2, date); ps.setInt(3, excludeId);
            ps.setString(4, fin); ps.setString(5, debut);
            if (ps.executeQuery().getInt(1) > 0)
                throw new SQLException("[Conflit ENSEIGNANT] L'enseignant est deja occupe sur ce creneau.");
        }
    }

    private void verifierConflitGroupe(int groupeId, String date,
                                        String debut, String fin, int excludeId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM seances
            WHERE groupe_id=? AND date_seance=? AND id != ?
              AND heure_debut < ? AND heure_fin > ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupeId); ps.setString(2, date); ps.setInt(3, excludeId);
            ps.setString(4, fin); ps.setString(5, debut);
            if (ps.executeQuery().getInt(1) > 0)
                throw new SQLException("[Conflit GROUPE] Le groupe a deja une seance sur ce creneau.");
        }
    }

    public List<SeanceRecord> lireTous() throws SQLException {
        return lireAvecFiltre("", new Object[0]);
    }

    public List<SeanceRecord> lireParEnseignant(int enseignantId) throws SQLException {
        return lireAvecFiltre("WHERE s.enseignant_id=?", new Object[]{enseignantId});
    }

    public List<SeanceRecord> lireParGroupe(int groupeId) throws SQLException {
        return lireAvecFiltre("WHERE s.groupe_id=?", new Object[]{groupeId});
    }

    private List<SeanceRecord> lireAvecFiltre(String filtre, Object[] params) throws SQLException {
        String sql = """
            SELECT s.id, s.date_seance, s.heure_debut, s.heure_fin,
                   g.nom as groupe_nom, c.intitule as cours_nom, c.code as cours_code,
                   sa.id_salle, sa.capacite as salle_cap,
                   u.nom as ens_nom, u.prenom as ens_prenom
            FROM seances s
            JOIN groupes g   ON g.id = s.groupe_id
            JOIN cours c     ON c.id = g.cours_id
            JOIN salles sa   ON sa.id = s.salle_id
            JOIN enseignants e ON e.id = s.enseignant_id
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            """ + filtre + " ORDER BY s.date_seance, s.heure_debut";
        List<SeanceRecord> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i+1, params[i]);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new SeanceRecord(
                    rs.getInt("id"), rs.getString("date_seance"),
                    rs.getString("heure_debut"), rs.getString("heure_fin"),
                    rs.getString("groupe_nom"), rs.getString("cours_nom"),
                    rs.getString("cours_code"), rs.getString("id_salle"),
                    rs.getString("ens_nom"), rs.getString("ens_prenom")
                ));
        }
        return list;
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM seances WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public record SeanceRecord(
        int id, String dateSeance, String heureDebut, String heureFin,
        String groupeNom, String coursNom, String coursCode,
        String salleId, String ensNom, String ensPrenom
    ) {
        public String getEnseignantNom() { return ensPrenom + " " + ensNom; }
        public String getCreneau() { return heureDebut + " - " + heureFin; }
    }
}
