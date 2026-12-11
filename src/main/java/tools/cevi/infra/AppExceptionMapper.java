package tools.cevi.infra;

import io.quarkus.logging.Log;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import java.util.UUID;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AppExceptionMapper implements ExceptionMapper<Exception> {
    private final Template error500;

    @Inject
    public AppExceptionMapper(@Location("error500") Template error500) {
        this.error500 = error500;
    }

    @Context
    private UriInfo uriInfo;

    /** See {@link NotFoundExceptionMapper#toResponse} for why the media type is set explicitly. */
    @Override
    public Response toResponse(Exception exception) {
        String errorId = UUID.randomUUID().toString();

        // A rejected request (too large a body, a malformed form) is the caller's problem, not a
        // server fault. Reporting it as 500 would hide exactly the request limits that are there to
        // keep an anonymous caller from filling the database.
        if (exception instanceof WebApplicationException webApplicationException
                && webApplicationException.getResponse().getStatus() < 500) {
            int status = webApplicationException.getResponse().getStatus();
            Log.warnf("HTTPStatus[%d], errorId[%s], Url[%s], Message[%s]",
                    status, errorId, loggableAddress(), exception.toString());
            return Response.status(status)
                    .type(MediaType.TEXT_HTML_TYPE)
                    .entity(error500.data("errorId", errorId))
                    .build();
        }

        Log.error("HTTPStatus[500], errorId[" + errorId + "], Url[" + loggableAddress() + "], Message[" + exception + "], Stack Trace ", exception);
        return Response.status(500)
                .type(MediaType.TEXT_HTML_TYPE)
                .entity(error500.data("errorId", errorId))
                .build();
    }

    /**
     * The address of the failed request for the log. A search carries its Search Term in the
     * query, and the term is never logged (UC-010 BR-005), so a search is logged by its path only.
     */
    // UC-010 BR-005: the log names the address of a search without its Search Term.
    private String loggableAddress() {
        String path = uriInfo.getPath();
        if (path.startsWith("/suche") || path.startsWith("suche")) {
            return path;
        }
        return String.valueOf(uriInfo.getRequestUri());
    }
}
