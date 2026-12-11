package tools.cevi.infra;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import io.quarkus.security.identity.SecurityIdentity;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;

import java.net.URI;
import java.util.List;

import tools.cevi.event.Event;
import tools.cevi.voluntary.VoluntaryService;

@Path("/")
public class IndexResource {
    private final String version;
    private final Flyway flyway;
    private final SecurityIdentity identity;

    @Inject
    public IndexResource(@ConfigProperty(name = "quarkus.application.version") String version,
                         Flyway flyway, SecurityIdentity identity) {
        this.version = version;
        this.flyway = flyway;
        this.identity = identity;
    }

    // UC-008 BR-002: how much of each list the start page shows before pointing at the whole of it
    private static final int EVENT_TEASERS = 3;
    private static final int OFFER_TEASERS = 2;

    @CheckedTemplate
    public static class Templates {
        private Templates() {
        }

        public static native TemplateInstance home(List<Event> events, List<VoluntaryService> services);
        public static native TemplateInstance fgi();
        public static native TemplateInstance datenschutzinformation();
        public static native TemplateInstance version(String version, String flywaySchemaVersion);
    }

    /**
     * The start page answers instead of forwarding. The typical visitor
     * follows a link shared in a chat group and has not chosen this site from a menu, so the first
     * screen has to say what the platform is before it offers anything to do. {@code /anlaesse}
     * keeps its own address, so every link shared before this change still leads where it did.
     */
    // UC-008 BR-001: the start page presents content, not a forwarding
    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        // UC-008 BR-002: an extract of each list, never the whole list
        return Templates.home(Event.upcomingEvents(EVENT_TEASERS), VoluntaryService.newest(OFFER_TEASERS));
    }

    @Path("/fgi")
    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance fgi() {
        return Templates.fgi();
    }

    @Path("/datenschutzinformation")
    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance datenschutzinformation() {
        return Templates.datenschutzinformation();
    }

    /**
     * Written for operators. Naming the exact application and schema version to anyone who asks
     * makes it cheap to look up which published weaknesses apply to the running system (UC-007 BR-005).
     */
    @Path("/version")
    @GET
    // UC-007 BR-005: only with an established administrator session
    @RolesAllowed("admin")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance version() {
        // UC-007 BR-003: application version and the schema version Flyway applied
        return Templates.version(version, flyway.info().current().getVersion().toString());
    }

    // UC-006 BR-010: the general administration entry leads to sign-in or, when signed in, home
    @Path("/admin")
    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response admin() {
        if (identity.isAnonymous()) {
            return Response.seeOther(URI.create("auth/login")).build();
        } else {
            return Response.seeOther(URI.create("/")).build();
        }
    }
}
