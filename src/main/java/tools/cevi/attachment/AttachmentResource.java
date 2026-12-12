package tools.cevi.attachment;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tools.cevi.event.Event;
import tools.cevi.infra.PublicAddress;
import tools.cevi.voluntary.VoluntaryService;

/**
 * The download of an Attachment (UC-014). Public, a plain {@code GET} that changes nothing and
 * needs no script (UC-014 BR-001).
 */
@Path("anhang")
public class AttachmentResource {
    private final AttachmentStore store;

    @Inject
    public AttachmentResource(AttachmentStore store) {
        this.store = store;
    }

    @CheckedTemplate
    public static class Templates {
        private Templates() {
        }

        public static native TemplateInstance unavailable(String ownerPage, String ownerKind, String listPage);
    }

    // UC-014 BR-002: delivered as the type verified when it was added, shown in the browser where it can
    // UC-014 BR-003: addressed by the number of the Attachment only; no path of the file system is involved
    @GET
    @Path("{id}")
    public Response download(@PathParam("id") long id, @Context UriInfo uriInfo) {
        Attachment attachment = Attachment.findById((int) id);
        if (attachment == null) {
            // UC-014 A2: removed meanwhile, or its event or offer is gone
            throw new NotFoundException("Attachment " + id + " not found");
        }
        if (!store.exists(attachment.storageKey)) {
            // UC-014 A3: the row is there but the file cannot be delivered
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .type("text/html;charset=UTF-8").entity(unavailablePage(attachment, uriInfo)).build();
        }
        // NFR-050: a fixed Content-Type from the verified type; nosniff comes with every response
        return Response.ok(store.path(attachment.storageKey).toFile(), attachment.contentType)
                .header("Content-Disposition", "inline; filename=\"" + attachment.fileName + "\"")
                .build();
    }

    /** The notice, with the way back to the Event Page or Offer Page the Attachment belongs to (UC-014 A3). */
    private static String unavailablePage(Attachment attachment, UriInfo uriInfo) {
        boolean event = Attachment.EVENT.equals(attachment.ownerType);
        String ownerPage = null;
        if (event) {
            Event owner = Event.findById(attachment.ownerId);
            ownerPage = owner == null ? null : PublicAddress.of(uriInfo, "/anlaesse/detail", owner.slug).path();
        } else {
            VoluntaryService owner = VoluntaryService.findById(attachment.ownerId);
            ownerPage = owner == null ? null : PublicAddress.of(uriInfo, "/volontariat/detail", owner.slug).path();
        }
        return Templates.unavailable(ownerPage, event ? "zum Anlass" : "zum Angebot",
                event ? "/anlaesse" : "/volontariat").render();
    }
}
