package tn.rh.integration.resource;

import java.util.List;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import tn.rh.integration.model.Employe;
import tn.rh.integration.service.EmployeService;
import tn.rh.integration.service.EmployeServiceImpl;

@Path("/employes")
@Produces(MediaType.APPLICATION_JSON)
public class EmployeRouter {
    private final EmployeService service = new EmployeServiceImpl();

    @GET
    public List<Employe> lister() {
        return service.lister();
    }

    @GET @Path("/{id}")
    public Response trouver(@PathParam("id") int id) {
        Employe e = service.trouver(id);
        if (e == null) return Response.status(404).build();
        return Response.ok(e).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response ajouter(Employe e) {
        if (e == null || e.getMatricule() == null || e.getCandidatureId() <= 0)
            return Response.status(400).build();
        for (Employe existant : service.lister()) {
            if (existant.getCandidatureId() == e.getCandidatureId())
                return Response.ok(existant).build();
        }
        e.setId(0);
        return Response.status(201).entity(service.ajouter(e)).build();
    }

    // Compte, acces et materiel : {"compte":true,"acces":true,"materiel":false}
    @PUT @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response preparer(@PathParam("id") int id, Employe maj) {
        if (maj == null) return Response.status(400).build();
        Employe e = service.trouver(id);
        if (e == null) return Response.status(404).build();
        e.setCompte(maj.isCompte());
        e.setAcces(maj.isAcces());
        e.setMateriel(maj.isMateriel());
        return Response.ok(service.modifier(e)).build();
    }

    @DELETE @Path("/{id}")
    public Response supprimer(@PathParam("id") int id) {
        if (!service.supprimer(id)) return Response.status(404).build();
        return Response.ok().build();
    }
}
