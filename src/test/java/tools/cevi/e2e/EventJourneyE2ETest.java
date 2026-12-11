package tools.cevi.e2e;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.cevi.event.Event;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

/**
 * TC-001 Event Published, Found and Retired: one journey across UC-006, UC-002, UC-001, UC-009,
 * UC-012, UC-010 and UC-013. Each step carries the number of the Flow row of
 * {@code docs/test_cases/TC-001-event-published-found-and-retired.md}.
 */
@QuarkusTest
class EventJourneyE2ETest extends PlaywrightTestBase {

    private static final String TITLE = "Weltlager Genf 2099";
    private static final String TERM = "Cevi-Gruppen";

    @AfterEach
    void cleanup() {
        QuarkusTransaction.requiringNew().run(() -> Event.delete("title", TITLE));
    }

    @Test
    void event_is_published_found_and_retired() throws IOException {
        // 1 Sign in
        signInAsAdministrator();

        // 2 Add event
        page.navigate(url("/anlaesse"));
        page.locator("a[href='/anlaesse/add']").first().click();
        page.waitForURL("**/anlaesse/add");
        page.locator("#title").fill(TITLE);
        page.locator("#date").fill("1.–8. Juli 2099");
        page.locator("#location").fill("Genf");
        page.locator("#displayDate").fill("2099-07-08");
        page.getByLabel("Erster Tag").fill("2099-07-01");
        page.getByLabel("Letzter Tag").fill("2099-07-08");
        page.locator(".jodit-wysiwyg").click();
        page.keyboard().type("Ein Lager für alle " + TERM + ".");
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/anlaesse");
        assertThat(card()).isVisible();

        // 3 Sign out
        signOut();

        // 4 Verify event listed
        page.navigate(url("/anlaesse"));
        assertThat(card()).isVisible();
        assertThat(card()).containsText("1.–8. Juli 2099");
        assertThat(card()).containsText("Genf");
        assertThat(page.getByText("Löschen")).hasCount(0);
        assertThat(page.getByText("Bearbeiten")).hasCount(0);

        // 5 Open event page
        card().getByText(TITLE).first().click();
        page.waitForURL(Pattern.compile(".*/anlaesse/detail\\?slug=.+"));
        String eventAddress = page.url();
        assertThat(page.locator("h1")).hasText(TITLE);
        assertThat(page.getByText("Ein Lager für alle " + TERM + ".")).isVisible();
        assertThat(page.locator("a[href*='/kontakt']").first()).isVisible();

        shareEvent(eventAddress);
        takeEventIntoCalendar();

        // 8 Search for event
        search(TERM);
        assertThat(page.locator(".eyebrow")).hasText("1 Treffer");
        assertThat(page.locator("#treffer-anlaesse")).isVisible();
        assertThat(page.getByText(TERM).first()).isVisible();

        // 9 Open event from result
        page.getByText(TITLE).first().click();
        page.waitForURL(eventAddress);
        assertThat(page.locator("h1")).hasText(TITLE);

        // 10 Verify feed item
        String feed = page.request().get(url("/feed.xml")).text();
        assertThat(feed, containsString(TITLE));
        assertThat(feed, containsString(eventAddress.substring(eventAddress.indexOf("/anlaesse/detail"))));

        // 11 Sign in again
        signInAsAdministrator();

        // 12 Remove event
        page.navigate(url("/anlaesse"));
        card().getByText("Löschen").click();
        page.getByText("Endgültig löschen").click();
        page.waitForURL("**/anlaesse");
        assertThat(card()).hasCount(0);

        // 13 Verify event gone
        Response gone = page.navigate(eventAddress);
        assertThat(gone.status(), is(404));
        assertThat(page.getByText("Anlässe").first()).isVisible();

        // 14 Verify event not found
        search(TERM);
        assertThat(page.getByText("Nichts gefunden")).isVisible();

        // 15 Verify feed item gone
        assertThat(page.request().get(url("/feed.xml")).text(), not(containsString(TITLE)));

        // 16 Sign out
        signOut();
    }

    private void shareEvent(String eventAddress) {
        // 6 Share event (the Share Dialog is a stand-in, see ShareStandIns)
        page.addInitScript(ShareStandIns.shareDialog(ShareStandIns.Outcome.SENT));
        page.navigate(eventAddress);
        page.getByRole(AriaRole.BUTTON, new com.microsoft.playwright.Page.GetByRoleOptions().setName("Teilen")).click();
        page.waitForFunction("() => window.__shared.length === 1");
        @SuppressWarnings("unchecked")
        Map<String, Object> shared = (Map<String, Object>) page.evaluate("() => window.__shared[0]");
        assertThat(shared.get("title"), is(TITLE));
        assertThat((String) shared.get("text"), containsString("1.–8. Juli 2099"));
        assertThat((String) shared.get("url"), containsString("/anlaesse/detail?slug="));
        assertThat(page.url(), is(eventAddress));
    }

    private void takeEventIntoCalendar() throws IOException {
        // 7 Take event into calendar
        Download download = page.waitForDownload(() -> page
                .getByRole(AriaRole.LINK, new com.microsoft.playwright.Page.GetByRoleOptions().setName("In den Kalender")).click());
        assertThat(download.suggestedFilename(), endsWith(".ics"));
        String ics = new String(Files.readAllBytes(download.path()), StandardCharsets.UTF_8).replace("\r\n ", "");
        assertThat(ics, containsString("SUMMARY:" + TITLE));
        assertThat(ics, containsString("DTSTART;VALUE=DATE:20990701"));
        assertThat(ics, containsString("DTEND;VALUE=DATE:20990709"));
        assertThat(ics, containsString("LOCATION:Genf"));
        assertThat(ics, containsString("/anlaesse/detail?slug="));
    }

    private Locator card() {
        return page.locator("article.card").filter(new Locator.FilterOptions().setHasText(TITLE));
    }

    private void signOut() {
        page.getByRole(AriaRole.BUTTON, new com.microsoft.playwright.Page.GetByRoleOptions().setName("Ausloggen")).click();
        page.waitForURL("**/auth/loggedOut");
    }

    private void search(String term) {
        page.navigate(url("/"));
        page.locator("#site-search-q").fill(term);
        page.locator("#site-search-q").press("Enter");
        page.waitForURL(Pattern.compile(".*/suche\\?q=.*"));
    }
}
