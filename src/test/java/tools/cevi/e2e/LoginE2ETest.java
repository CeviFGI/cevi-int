package tools.cevi.e2e;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;

/**
 * UC-006 Sign In as Administrator in a real browser: main success scenario, A1 and A3.
 * Quarkus only indexes {@code @QuarkusTest} on the concrete class, not on an inherited base class.
 */
@QuarkusTest
public class LoginE2ETest extends PlaywrightTestBase {

    /**
     * Main success scenario, steps 1 to 7, and BR-004: the administrator signs in, lands on the
     * start page, and the session carries over to it, showing the sign-out control and the
     * maintenance links.
     */
    @Test
    void login_with_demo_credentials_shows_logout_button() {
        page.navigate(url("/auth/login"));

        page.locator("input[name='j_username']").fill("admin");
        page.locator("input[name='j_password']").fill("admin");
        page.locator(".form-actions button[type='submit']").click();
        // Signing in lands on the start page (quarkus.http.auth.form.landing-page). Until the
        // start page had content of its own that was a redirect onwards to /anlaesse.
        page.waitForURL(url("/"));

        assertThat(page.url(), endsWith("/"));
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ausloggen")).isVisible(), is(true));
        // Main success scenario step 7: the maintenance links are now visible
        assertThat(page.locator("a[href='/anlaesse/add']").isVisible(), is(true));
        assertThat(page.locator("a[href='/volontariat/add']").isVisible(), is(true));
    }

    /**
     * Signing out changes state, so it is a form submission carrying a CSRF token rather than a
     * link. This walks the whole round trip through a real browser (UC-006 BR-009).
     * A3: afterwards the maintenance functions are no longer accessible.
     */
    @Test
    void logout_ends_the_session() {
        page.navigate(url("/auth/login"));
        page.locator("input[name='j_username']").fill("admin");
        page.locator("input[name='j_password']").fill("admin");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL(url("/"));

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ausloggen")).click();
        page.waitForURL("**/auth/loggedOut");

        assertThat(page.url(), containsString("/auth/loggedOut"));

        page.navigate(url("/anlaesse"));
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ausloggen")).isVisible(), is(false));

        page.navigate(url("/anlaesse/add"));
        assertThat(page.url(), containsString("/auth/login"));
    }

    /** A1: a failed attempt leads to the error page and establishes no session. */
    @Test
    void failed_login_shows_error_page() {
        page.navigate(url("/auth/login"));

        page.locator("input[name='j_username']").fill("admin");
        page.locator("input[name='j_password']").fill("wrong-password");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/auth/error");

        assertThat(page.url(), containsString("/auth/error"));
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ausloggen")).isVisible(), is(false));
    }

    /**
     * UC-006 BR-011 and UC-007 BR-005 in a real browser: a visitor finds the sign-in page through the
     * link at the bottom of the start page and sees no version; after signing in the same place shows
     * the version, leading to the version page.
     */
    @Test
    void the_footer_leads_visitors_to_sign_in_and_shows_administrators_the_version() {
        page.navigate(url("/"));
        assertThat(page.locator("a.site-footer__admin[href='/version']").count(), is(0));

        page.locator("a.site-footer__admin").click();
        page.waitForURL("**/auth/login");

        page.locator("input[name='j_username']").fill("admin");
        page.locator("input[name='j_password']").fill("admin");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL(url("/"));

        assertThat(page.locator("a.site-footer__admin[href='/auth/login']").count(), is(0));
        page.locator("a.site-footer__admin[href='/version']").click();
        page.waitForURL("**/version");
        assertThat(page.content(), containsString("Datenbankschema"));
    }
}
