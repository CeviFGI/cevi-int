package tools.cevi.e2e;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.cevi.voluntary.VoluntaryService;

import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

/**
 * TC-002 Voluntary Service Offer Published and Found: one journey across UC-006, UC-004, UC-003,
 * UC-011, UC-010 and UC-013. Step comments carry the Flow row numbers of
 * {@code docs/test_cases/TC-002-voluntary-offer-published-and-found.md}.
 */
@QuarkusTest
public class VoluntaryOfferJourneyE2ETest extends PlaywrightTestBase {

    private static final String ORGANISATION = "Zebra Hilfswerk";
    private static final String TERM = "Kinderprojekt";

    @AfterEach
    void cleanup() {
        QuarkusTransaction.requiringNew().run(() -> VoluntaryService.delete("organization", ORGANISATION));
    }

    @Test
    public void offer_is_published_found_and_retired() {
        // 1 Sign in
        signInAsAdministrator();

        // 2 Add offer
        page.navigate(url("/volontariat"));
        page.locator("a[href='/volontariat/add']").first().click();
        page.waitForURL("**/volontariat/add");
        page.locator("input[name='organization']").fill(ORGANISATION);
        page.locator("input[name='organizationLink']").fill("https://example.org/zebra");
        page.locator("input[name='location']").fill("Nairobi");
        page.locator(".jodit-wysiwyg").click();
        page.keyboard().type("Mithilfe in einem " + TERM + ".");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/volontariat");
        assertThat(card()).isVisible();

        // 3 Change offer
        card().getByText("Bearbeiten").click();
        assertThat(page.locator("input[name='location']")).hasValue("Nairobi");
        page.locator("input[name='location']").fill("Mombasa");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/volontariat");

        // 4 Sign out
        signOut();

        // 5 Verify offer listed
        page.navigate(url("/volontariat"));
        assertThat(card()).isVisible();
        assertThat(card()).containsText("Mombasa");
        assertThat(card()).not().containsText("Nairobi");
        assertThat(page.getByText("Löschen")).hasCount(0);

        // 6 Open offer page
        card().getByText(ORGANISATION).first().click();
        page.waitForURL(Pattern.compile(".*/volontariat/detail\\?slug=.+"));
        String offerAddress = page.url();
        assertThat(page.locator("h1")).hasText(ORGANISATION);
        assertThat(page.getByText("Mithilfe in einem " + TERM + ".")).isVisible();
        assertThat(page.locator("a[href='https://example.org/zebra']")).isVisible();

        // 7 Share offer (the Share Dialog is a stand-in, see ShareStandIns)
        page.addInitScript(ShareStandIns.shareDialog(ShareStandIns.Outcome.SENT));
        page.navigate(offerAddress);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Teilen")).click();
        page.waitForFunction("() => window.__shared.length === 1");
        @SuppressWarnings("unchecked")
        Map<String, Object> shared = (Map<String, Object>) page.evaluate("() => window.__shared[0]");
        assertThat(shared.get("title"), is(ORGANISATION));
        assertThat((String) shared.get("text"), containsString("Mombasa"));
        assertThat((String) shared.get("url"), containsString("/volontariat/detail?slug="));
        assertThat(page.url(), is(offerAddress));

        // 8 Follow organisation link: opens separately, the Offer Page remains
        Locator link = page.locator("a[href='https://example.org/zebra']");
        assertThat(link).hasAttribute("target", "_blank");
        assertThat(page.url(), is(offerAddress));

        // 9 Search for offer
        search(TERM);
        assertThat(page.locator(".eyebrow")).hasText("1 Treffer");
        assertThat(page.locator("#treffer-volontariat")).isVisible();

        // 10 Open offer from result
        page.getByText(ORGANISATION).first().click();
        page.waitForURL(offerAddress);
        assertThat(page.locator("h1")).hasText(ORGANISATION);

        // 11 Verify feed item
        String path = offerAddress.substring(offerAddress.indexOf("/volontariat/detail"));
        String feed = page.request().get(url("/feed.xml")).text();
        assertThat(feed, containsString(ORGANISATION));
        assertThat(feed, containsString(path));

        // 12 Sign in again
        signInAsAdministrator();

        // 13 Remove offer
        page.navigate(url("/volontariat"));
        card().getByText("Löschen").click();
        page.getByText("Endgültig löschen").click();
        page.waitForURL("**/volontariat");
        assertThat(card()).hasCount(0);

        // 14 Verify offer gone
        Response gone = page.navigate(offerAddress);
        assertThat(gone.status(), is(404));
        search(TERM);
        assertThat(page.getByText("Nichts gefunden")).isVisible();
        assertThat(page.request().get(url("/feed.xml")).text(), not(containsString(ORGANISATION)));

        // 15 Sign out
        signOut();
    }

    private Locator card() {
        return page.locator("article.card").filter(new Locator.FilterOptions().setHasText(ORGANISATION));
    }

    private void signOut() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Ausloggen")).click();
        page.waitForURL("**/auth/loggedOut");
    }

    private void search(String term) {
        page.navigate(url("/"));
        page.locator("#site-search-q").fill(term);
        page.locator("#site-search-q").press("Enter");
        page.waitForURL(Pattern.compile(".*/suche\\?q=.*"));
    }
}
