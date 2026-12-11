package tools.cevi.e2e;

import io.quarkus.mailer.MockMailbox;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.cevi.contact.ContactFormEntry;
import tools.cevi.fixture.EventFixture;
import tools.cevi.fixture.VoluntaryFixture;

import java.util.UUID;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

/**
 * TC-003 Visitor Discovers the Platform and Contacts the Working Group: one journey across UC-008,
 * UC-001, UC-003, UC-007 and UC-005. Step comments carry the Flow row numbers of
 * {@code docs/test_cases/TC-003-visitor-discovers-and-contacts.md}. The event and the offer are
 * seeded through the fixtures, which remove them after the test.
 */
@QuarkusTest
public class VisitorJourneyE2ETest extends PlaywrightTestBase {

    private final String message = "CLEANUP Gibt es noch Plätze für das Lager? Antwort an anna@example.org " + UUID.randomUUID();

    @Inject
    MockMailbox mailbox;

    @BeforeEach
    void seed() {
        mailbox.clear();
        EventFixture.createEvent("Journey Lager 2099");
        VoluntaryFixture.createVoluntaryService("Journey Organisation");
    }

    @Test
    public void visitor_discovers_the_platform_and_contacts_the_working_group() {
        // 1 Open start page
        page.navigate(url("/"));
        assertThat(page.locator(".hero__title")).isVisible();
        assertThat(page.getByText("Alle Anlässe")).isVisible();
        assertThat(page.getByText("Alle Angebote")).isVisible();

        // 2 Open event from start
        page.locator("a[href*='/anlaesse/detail']").first().click();
        page.waitForURL(Pattern.compile(".*/anlaesse/detail\\?slug=.+"));
        String eventPage = page.url();
        assertThat(page.locator("h1")).isVisible();

        // 3 Open offer list
        page.navigate(url("/"));
        page.getByText("Alle Angebote").click();
        page.waitForURL("**/volontariat");
        assertThat(page.locator("article.card").first()).isVisible();

        // 4 Read working group page
        page.locator(".site-footer a[href='/fgi']").click();
        page.waitForURL("**/fgi");
        assertThat(page.locator("h1")).isVisible();

        // 5 Read data protection
        page.navigate(url("/"));
        page.locator(".site-footer a[href='/datenschutzinformation']").click();
        page.waitForURL("**/datenschutzinformation");
        assertThat(page.locator("h1")).isVisible();

        // 6 Open contact page from the event page
        page.navigate(eventPage);
        page.locator("main a[href*='/kontakt']").first().click();
        page.waitForURL("**/kontakt**");
        assertThat(page.locator("#message")).isVisible();
        assertThat(page.getByText("20 + 30")).isVisible();
        assertThat(page.locator("input[type='email']")).hasCount(0);

        // 7 Send message
        page.locator("#message").fill(message);
        page.locator("#spam").fill("50");
        page.locator(".form-actions button[type='submit']").click();
        assertThat(page.getByText("Nachricht ist unterwegs")).isVisible();

        // 8 Verify notification
        assertThat(mailbox.getTotalMessagesSent(), is(1));
        assertThat(mailbox.getMailsSentTo("ignore@localhost").get(0).getText(),
                containsString(message));
        assertThat(ContactFormEntry.find("message", message).count(), is(1L));
    }
}
