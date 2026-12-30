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
import tn.rh.recrutement.service.CandidatureService;
import tn.rh.recrutement.service.CandidatureServiceImpl;
import tn.rh.recrutement.service.EmbaucheService;
import tn.rh.recrutement.service.OffreServiceImpl;

@Path("/candidatures")
@Produces(MediaType.APPLICATION_JSON)
public class CandidatureRouter {
    private final CandidatureService service = new CandidatureServiceImpl();

    @GET
    public List<Candidature> lister() {
        return service.lister();
    }

    @GET @Path("/{id}")
    public Response trouver(@PathParam("id") int id) {
        Candidature c = service.trouver(id);
        if (c == null) return Response.status(404).build();
        return Response.ok(c).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postuler(Candidature c) {
        if (c == null || c.getNom() == null || c.getEmail() == null)
            return Response.status(400).build();
        if (new OffreServiceImpl().trouver(c.getOffreId()) == null)
            return Response.status(404).build();
        c.setId(0);
        c.setStatut("RECUE");
        c.setNoteEntretien(null);
        return Response.status(201).entity(service.ajouter(c)).build();
    }

    // Entretien : {"statut":"ENTRETIEN","noteEntretien":15}
    @PUT @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response suivre(@PathParam("id") int id, Candidature maj) {
        Candidature c = service.trouver(id);
        if (c == null) return Response.status(404).build();
        String s = maj == null ? null : maj.getStatut();
        boolean valide = "RECUE".equals(s) || "ENTRETIEN".equals(s) || "REFUSEE".equals(s);
        if (!valide || "ACCEPTEE".equals(c.getStatut())) return Response.status(400).build();
        c.setStatut(s);
        if (maj.getNoteEntretien() != null) c.setNoteEntretien(maj.getNoteEntretien());
        return Response.ok(service.modifier(c)).build();
    }

    @DELETE @Path("/{id}")
    public Response supprimer(@PathParam("id") int id) {
        Candidature c = service.trouver(id);
        if (c == null) return Response.status(404).build();
        if ("ACCEPTEE".equals(c.getStatut())) return Response.status(400).build();
        service.supprimer(id);
        return Response.ok().build();
    }

    @POST @Path("/{id}/embauche")
    public Response embaucher(@PathParam("id") int id) {
        Candidature c = service.trouver(id);
        if (c == null) return Response.status(404).build();
        if (!"ENTRETIEN".equals(c.getStatut())) return Response.status(400).build();
        Offre offre = new OffreServiceImpl().trouver(c.getOffreId());
        if (offre == null) return Response.status(404).build();
        try {
            return Response.ok(new EmbaucheService().embaucher(c, offre)).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }
}
