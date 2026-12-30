package tn.rh.recrutement.service;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.ws.rs.core.MediaType;
import javax.xml.namespace.QName;
import javax.xml.ws.Service;

import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.config.ClientConfig;
import com.sun.jersey.api.client.config.DefaultClientConfig;
import com.sun.jersey.api.json.JSONConfiguration;

import tn.rh.recrutement.model.Candidature;
import tn.rh.recrutement.model.Offre;
import tn.rh.recrutement.soap.PersonnelService;

public class EmbaucheService {
    private static final String WSDL = "http://localhost:8888/ws/personnel?wsdl";
    private static final String EMPLOYES = "http://localhost:8081/integration/api/employes";

    public Candidature embaucher(Candidature c, Offre offre) throws Exception {
        // 1. SOAP : obtenir le matricule
        Service service = Service.create(new URL(WSDL),
                new QName("http://paie.rh.tn/", "PersonnelService"));
        String matricule = service.getPort(PersonnelService.class)
                .creerDossier(c.getId(), c.getNom(), c.getEmail(), offre.getTitre());

        // 2. REST : creer l'employe dans integration
        Map<String, Object> employe = new HashMap<String, Object>();
        employe.put("candidatureId", c.getId());
        employe.put("matricule", matricule);
        employe.put("nom", c.getNom());
        employe.put("email", c.getEmail());
        employe.put("poste", offre.getTitre());

        ClientConfig config = new DefaultClientConfig();
        config.getFeatures().put(JSONConfiguration.FEATURE_POJO_MAPPING, Boolean.TRUE);
        ClientResponse reponse = Client.create(config).resource(EMPLOYES)
                .type(MediaType.APPLICATION_JSON)
                .post(ClientResponse.class, employe);
        if (reponse.getStatus() != 200 && reponse.getStatus() != 201) {
            throw new IllegalStateException("integration a repondu " + reponse.getStatus());
        }

        // 3. Accepter la candidature seulement si tout a reussi
        c.setStatut("ACCEPTEE");
        return new CandidatureServiceImpl().modifier(c);
    }
}
