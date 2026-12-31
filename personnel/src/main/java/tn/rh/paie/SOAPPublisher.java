package tn.rh.paie;

import javax.xml.ws.Endpoint;

import tn.rh.paie.service.PersonnelServiceImpl;

public class SOAPPublisher {
    public static void main(String[] args) throws java.io.IOException {
        Endpoint.publish("http://localhost:8888/ws/personnel", new PersonnelServiceImpl());
        System.out.println("Service SOAP demarre : http://localhost:8888/ws/personnel?wsdl");
        DashboardServer.demarrer();
    }
}
