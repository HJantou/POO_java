package campusconnect.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DAO pour les inscriptions et les notes. */
public class InscriptionDAO {

    private final Connection conn;

    public InscriptionDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ── Inscriptions ──────────────────────────────────────────────────────────
    public int inscrire(int etudiantId, int groupeId) throws SQLException {
        // Vérification doublon
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM inscriptions WHERE etudiant_id=? AND groupe_id=?")) {
            ps.setInt(1, etudiantId); ps.setInt(2, groupeId);
            if (ps.executeQuery().next())
                throw new SQLException("Etudiant deja inscrit dans ce groupe.");
        }
        // Vérification capacité
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT g.capacite_max,
                       (SELECT COUNT(*) FROM inscriptions i WHERE i.groupe_id=g.id) as nb
                FROM groupes g WHERE g.id=?""")) {
            ps.setInt(1, groupeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt("nb") >= rs.getInt("capacite_max"))
                throw new SQLException("Capacite maximale du groupe atteinte.");
        }
        String sql = "INSERT INTO inscriptions(etudiant_id,groupe_id,date_inscription) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, etudiantId); ps.setInt(2, groupeId);
            ps.setString(3, LocalDate.now().toString());
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys(); return k.next() ? k.getInt(1) : -1;
        }
    }

    public List<InscriptionRecord> lireParEtudiant(int etudiantId) throws SQLException {
        String sql = """
            SELECT i.id, i.date_inscription,
                   g.nom as groupe_nom, c.intitule as cours_nom, c.code as cours_code
            FROM inscriptions i
            JOIN groupes g ON g.id = i.groupe_id
            JOIN cours c ON c.id = g.cours_id
            WHERE i.etudiant_id = ?
            ORDER BY c.code
            """;
        List<InscriptionRecord> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new InscriptionRecord(rs.getInt("id"),
                    rs.getString("groupe_nom"), rs.getString("cours_nom"),
                    rs.getString("cours_code"), rs.getString("date_inscription")));
        }
        return list;
    }

    public List<InscriptionRecord> lireParGroupe(int groupeId) throws SQLException {
        String sql = """
            SELECT i.id, i.date_inscription,
                   u.nom, u.prenom, e.matricule,
                   g.nom as groupe_nom, c.intitule as cours_nom, c.code as cours_code
            FROM inscriptions i
            JOIN etudiants e ON e.id = i.etudiant_id
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            JOIN groupes g ON g.id = i.groupe_id
            JOIN cours c ON c.id = g.cours_id
            WHERE i.groupe_id = ?
            ORDER BY u.nom, u.prenom
            """;
        List<InscriptionRecord> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new InscriptionRecord(rs.getInt("id"),
                    rs.getString("groupe_nom"), rs.getString("cours_nom"),
                    rs.getString("cours_code"), rs.getString("date_inscription"),
                    rs.getString("nom"), rs.getString("prenom"), rs.getString("matricule")));
        }
        return list;
    }

    public void desinscrire(int inscriptionId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM inscriptions WHERE id=?")) {
            ps.setInt(1, inscriptionId); ps.executeUpdate();
        }
    }

    // ── Notes ─────────────────────────────────────────────────────────────────
    public void ajouterNote(int inscriptionId, double valeur,
                             int coefficient, String libelle) throws SQLException {
        if (valeur < 0 || valeur > 20)
            throw new SQLException("Note invalide : " + valeur + " (doit etre entre 0 et 20).");
        String sql = "INSERT INTO notes(inscription_id,valeur,coefficient,libelle) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inscriptionId); ps.setDouble(2, valeur);
            ps.setInt(3, coefficient); ps.setString(4, libelle);
            ps.executeUpdate();
        }
    }

    public List<NoteRecord> lireNotes(int inscriptionId) throws SQLException {
        List<NoteRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM notes WHERE inscription_id=? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inscriptionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new NoteRecord(rs.getInt("id"), rs.getDouble("valeur"),
                                         rs.getInt("coefficient"), rs.getString("libelle")));
        }
        return list;
    }

    public double calculerMoyenne(int inscriptionId) throws SQLException {
        List<NoteRecord> notes = lireNotes(inscriptionId);
        if (notes.isEmpty()) return 0.0;
        double s = 0, c = 0;
        for (NoteRecord n : notes) { s += n.valeur() * n.coefficient(); c += n.coefficient(); }
        return c == 0 ? 0.0 : s / c;
    }

    public void supprimerNote(int noteId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM notes WHERE id=?")) {
            ps.setInt(1, noteId); ps.executeUpdate();
        }
    }

    // ── Records ───────────────────────────────────────────────────────────────
    public record InscriptionRecord(
        int id, String groupeNom, String coursNom, String coursCode,
        String dateInscription, String nom, String prenom, String matricule
    ) {
        // Constructeur compact sans infos étudiant (pour vue étudiant)
        public InscriptionRecord(int id, String groupeNom, String coursNom,
                                  String coursCode, String dateInscription) {
            this(id, groupeNom, coursNom, coursCode, dateInscription, "", "", "");
        }
        public String getNomComplet() { return prenom + " " + nom; }

        public String getMention(double moy) {
            if (moy >= 16) return "Tres Bien";
            if (moy >= 14) return "Bien";
            if (moy >= 12) return "Assez Bien";
            if (moy >= 10) return "Passable";
            return "Ajourne";
        }
    }

    public record NoteRecord(int id, double valeur, int coefficient, String libelle) {}
}
