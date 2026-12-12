package tools.cevi.infra;

import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import java.util.Set;

/**
 * Keeps the small request limit everywhere except on the two administrator forms.
 *
 * <p>The server limit has to be large for the attachments of an event or an offer (UC-002 BR-013,
 * NFR-049), and Quarkus knows no limit per path. Without this filter every anonymous form — the
 * contact form above all — would accept bodies of 101 MB. A request with a declared length above
 * the default limit is turned away with 413 on every path but those two forms (ADR-012,
 * docs/deployment.md §4).
 */
public class BodyLimitFilter {
    /** The paths of the event form and the offer form; only these receive Attachments. */
    private static final Set<String> UPLOAD_PATHS = Set.of("/anlaesse", "/volontariat");

    private final long defaultLimit;

    public BodyLimitFilter(@ConfigProperty(name = "application.limits.default-body-size") long defaultLimit) {
        this.defaultLimit = defaultLimit;
    }

    @ServerRequestFilter(preMatching = true)
    public Response limit(ContainerRequestContext context, HttpServerRequest request) {
        String path = context.getUriInfo().getPath();
        boolean uploadForm = "POST".equals(context.getMethod()) && UPLOAD_PATHS.contains(stripSlash(path));
        if (uploadForm) {
            return null;
        }
        String declared = request.getHeader("Content-Length");
        if (declared != null && parse(declared) > defaultLimit) {
            return Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE).build();
        }
        return null;
    }

    private static String stripSlash(String path) {
        String absolute = path.startsWith("/") ? path : "/" + path;
        return absolute.length() > 1 && absolute.endsWith("/") ? absolute.substring(0, absolute.length() - 1) : absolute;
    }

    private static long parse(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException _) {
            return 0;
        }
    }
}
