package tn.rh.paie.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.jws.WebService;

import tn.rh.paie.db.ConnexionDB;

@WebService(endpointInterface = "tn.rh.paie.service.PersonnelService",
        targetNamespace = "http://paie.rh.tn/", serviceName = "PersonnelService")
public class PersonnelServiceImpl implements PersonnelService {

    @Override
    public String creerDossier(int candidatureId, String nom, String email, String poste) {
        String insert = "INSERT IGNORE INTO dossier(candidature_id, nom, email, poste) VALUES (?,?,?,?)";
        String select = "SELECT id FROM dossier WHERE candidature_id = ?";

        try (Connection cn = ConnexionDB.getConnexion();
             PreparedStatement ins = cn.prepareStatement(insert);
             PreparedStatement sel = cn.prepareStatement(select)) {

            ins.setInt(1, candidatureId);
            ins.setString(2, nom);
            ins.setString(3, email);
            ins.setString(4, poste);
            ins.executeUpdate();

            sel.setInt(1, candidatureId);
            try (ResultSet rs = sel.executeQuery()) {
                rs.next();
                return "EMP-" + rs.getInt("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur base de données : " + e.getMessage(), e);
        }
    }
}
