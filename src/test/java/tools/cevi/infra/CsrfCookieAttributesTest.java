package tools.cevi.infra;

import io.quarkus.test.junit.QuarkusTest;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;
import tools.cevi.fixture.Csrf;

import static io.restassured.RestAssured.given;
import static io.restassured.matcher.RestAssuredMatchers.detailedCookie;

/**
 * NFR-011: the CSRF token cookie stays out of reach of scripts and is not sent along with requests
 * started by foreign sites.
 * <p>
 * The CSRF extension has no SameSite setting of its own; {@code quarkus.http.same-site-cookie}
 * sets it by cookie name. A misspelt or dropped key is only logged as a warning at start-up, so the
 * attributes are asserted on the cookie actually handed out.
 */
@QuarkusTest
class CsrfCookieAttributesTest {

    /** NFR-011: HttpOnly and SameSite=Strict on the token cookie a form page hands out. */
    @Test
    void csrf_cookie_is_http_only_and_same_site_strict() {
        given().when()
                .get("/kontakt")
                .then()
                .statusCode(HttpStatus.SC_OK)
                .cookie(Csrf.FIELD, detailedCookie()
                        .httpOnly(true)
                        .sameSite("Strict"));
    }
}
