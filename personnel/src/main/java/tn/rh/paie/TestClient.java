package tn.rh.paie;

import java.net.URL;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;

import tn.rh.paie.service.PersonnelService;

public class TestClient {
    public static void main(String[] args) throws Exception {
        URL url = new URL("http://localhost:8888/ws/personnel?wsdl");
        QName nom = new QName("http://paie.rh.tn/", "PersonnelService");
        PersonnelService port = Service.create(url, nom).getPort(PersonnelService.class);
        System.out.println(port.creerDossier(1000, "Test", "test@mail.tn", "Test"));
    }
}
