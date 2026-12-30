package tn.rh.recrutement.soap;

import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

// Copie du contrat du service SOAP : meme targetNamespace
@WebService(targetNamespace = "http://paie.rh.tn/")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface PersonnelService {
    @WebMethod
    String creerDossier(int candidatureId, String nom, String email, String poste);
}
