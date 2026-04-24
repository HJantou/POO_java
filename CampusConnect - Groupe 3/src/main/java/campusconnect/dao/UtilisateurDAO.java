package campusconnect.dao;

import campusconnect.auth.HashUtil;
import campusconnect.auth.Role;
import campusconnect.auth.Session;

import java.sql.*;
import java.util.Optional;

/** DAO pour l'authentification et la gestion des utilisateurs. */
public class UtilisateurDAO {

    private final Connection conn;

    public UtilisateurDAO() throws SQLException {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Tente de connecter un utilisateur.
     * Si succès, ouvre la Session.
     * @return true si authentification réussie
     */
    public boolean authentifier(String login, String mdpClair) throws SQLException {
        String sql = "SELECT id, mdp_hash, role, nom, prenom FROM utilisateurs WHERE login = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hashStocke = rs.getString("mdp_hash");
                if (HashUtil.verifier(mdpClair, hashStocke)) {
                    Session.ouvrir(
                        rs.getInt("id"),
                        login,
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        Role.valueOf(rs.getString("role"))
                    );
                    return true;
                }
            }
        }
        return false;
    }

    /** Crée un utilisateur + son profil étudiant ou enseignant. */
    public int creerUtilisateur(String login, String mdpClair, Role role,
                                 String nom, String prenom, String email)
            throws SQLException {
        String sql = "INSERT INTO utilisateurs(login,mdp_hash,role,nom,prenom,email) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, login);
            ps.setString(2, HashUtil.sha256(mdpClair));
            ps.setString(3, role.name());
            ps.setString(4, nom);
            ps.setString(5, prenom);
            ps.setString(6, email);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /** Modifie le mot de passe d'un utilisateur. */
    public void changerMotDePasse(int userId, String nouveauMdp) throws SQLException {
        String sql = "UPDATE utilisateurs SET mdp_hash = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, HashUtil.sha256(nouveauMdp));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Vérifie si un login est déjà pris. */
    public boolean loginExiste(String login) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE login = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) > 0;
        }
    }
}
