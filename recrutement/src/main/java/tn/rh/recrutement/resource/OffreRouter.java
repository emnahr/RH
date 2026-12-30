package tn.rh.recrutement.resource;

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

import tn.rh.recrutement.model.Candidature;
import tn.rh.recrutement.model.Offre;
import tn.rh.recrutement.service.CandidatureServiceImpl;
import tn.rh.recrutement.service.OffreService;
import tn.rh.recrutement.service.OffreServiceImpl;

@Path("/offres")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OffreRouter {
    private final OffreService service = new OffreServiceImpl();

    @GET
    public List<Offre> lister() {
        return service.lister();
    }

    @GET @Path("/{id}")
    public Response trouver(@PathParam("id") int id) {
        Offre o = service.trouver(id);
        if (o == null) return Response.status(404).build();
        return Response.ok(o).build();
    }

    @POST
    public Response ajouter(Offre o) {
        if (o == null || o.getTitre() == null || o.getTitre().trim().isEmpty())
            return Response.status(400).build();
        o.setId(0);
        return Response.status(201).entity(service.ajouter(o)).build();
    }

    @PUT @Path("/{id}")
    public Response modifier(@PathParam("id") int id, Offre o) {
        if (o == null || o.getTitre() == null || o.getTitre().trim().isEmpty())
            return Response.status(400).build();
        if (service.trouver(id) == null) return Response.status(404).build();
        o.setId(id);
        return Response.ok(service.modifier(o)).build();
    }

    @DELETE @Path("/{id}")
    public Response supprimer(@PathParam("id") int id) {
        for (Candidature c : new CandidatureServiceImpl().lister()) {
            if (c.getOffreId() == id) return Response.status(400).build();
        }
        if (!service.supprimer(id)) return Response.status(404).build();
        return Response.ok().build();
    }
}
