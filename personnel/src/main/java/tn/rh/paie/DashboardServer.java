package tn.rh.paie;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import tn.rh.paie.db.ConnexionDB;

/** Dashboard en lecture seule. Le contrat SOAP n'est pas modifie. */
public class DashboardServer {

    public static void demarrer() throws IOException {
        // localhost seulement : les donnees sont personnelles et il n'y a pas d'authentification
        HttpServer serveur = HttpServer.create(new InetSocketAddress("localhost", 8889), 0);
        serveur.createContext("/", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                try (InputStream in = DashboardServer.class.getResourceAsStream("/dashboard.html")) {
                    ByteArrayOutputStream page = new ByteArrayOutputStream();
                    byte[] tampon = new byte[4096];
                    for (int n; (n = in.read(tampon)) != -1;) page.write(tampon, 0, n);
                    repondre(x, 200, "text/html", page.toByteArray());
                }
            }
        });
        serveur.createContext("/api/dossiers", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                try {
                    repondre(x, 200, "application/json", dossiers().getBytes("UTF-8"));
                } catch (Exception e) {
                    e.printStackTrace();
                    repondre(x, 500, "application/json", new byte[0]);
                }
            }
        });
        serveur.start();
        System.out.println("Dashboard : http://localhost:8889/");
    }

    private static String dossiers() throws Exception {
        String sql = "SELECT id, nom, email, poste FROM dossier ORDER BY id DESC";
        StringBuilder json = new StringBuilder("[");
        try (Connection cn = ConnexionDB.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (json.length() > 1) json.append(',');
                json.append("{\"matricule\":\"EMP-").append(rs.getInt("id"))
                    .append("\",\"nom\":").append(texte(rs.getString("nom")))
                    .append(",\"email\":").append(texte(rs.getString("email")))
                    .append(",\"poste\":").append(texte(rs.getString("poste"))).append('}');
            }
        }
        return json.append(']').toString();
    }

    private static String texte(String s) {
        if (s == null) return "\"\"";
        StringBuilder r = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') r.append('\\').append(c);
            else if (c < 32) r.append(' ');
            else r.append(c);
        }
        return r.append('"').toString();
    }

    private static void repondre(HttpExchange x, int code, String type, byte[] corps) throws IOException {
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, corps.length == 0 ? -1 : corps.length);
        try (OutputStream out = x.getResponseBody()) {
            out.write(corps);
        }
    }
}
