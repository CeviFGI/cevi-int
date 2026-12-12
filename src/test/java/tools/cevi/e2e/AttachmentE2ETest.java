package tools.cevi.e2e;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.FilePayload;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.cevi.attachment.Attachment;
import tools.cevi.event.Event;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

/**
 * UC-002 (step 3, A1, A10), UC-004 and UC-014 in a real browser: the administrator attaches a PDF to an
 * event through the file field of the form, a visitor finds it on the Event Page and downloads it, and an
 * unacceptable file is refused with the typed values kept.
 * Quarkus only indexes {@code @QuarkusTest} on the concrete class, not on an inherited base class.
 */
@QuarkusTest
public class AttachmentE2ETest extends PlaywrightTestBase {

    private static final byte[] PDF = "%PDF-1.7 programm".getBytes(StandardCharsets.US_ASCII);

    private final String title = "CLEANUP att-e2e-" + UUID.randomUUID();

    @AfterEach
    void clean() {
        QuarkusTransaction.requiringNew().run(() -> {
            List<Attachment> all = Attachment.listAll();
            all.forEach(a -> Path.of("target/test-attachments").resolve(a.storageKey).toFile().delete());
            Attachment.deleteAll();
            Event.delete("title", title);
        });
    }

    /**
     * UC-002 step 3 and BR-014, UC-014 main success scenario: the administrator selects a file in the
     * form, the Event Page lists it with name and size, and a visitor's browser receives the PDF.
     */
    @Test
    void admin_attaches_a_pdf_and_a_visitor_downloads_it() {
        signInAsAdministrator();
        fillEvent();
        page.locator("#attachments").setInputFiles(new FilePayload("Programm Sommer.pdf", "application/pdf", PDF));
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/anlaesse");

        Event saved = Event.find("title", title).firstResult();
        assertThat(saved, notNullValue());

        // UC-014 step 1: the Event Page lists the Attachment with its reduced name and its size
        page.navigate(url("/anlaesse/detail?slug=" + saved.slug));
        assertThat(page.locator(".attachments__link").textContent().trim(), is("Programm_Sommer.pdf"));
        assertThat(page.locator(".attachments__size").textContent().trim(), is("1 KB"));

        // UC-014 step 3, BR-002: the file arrives as PDF
        String href = page.locator(".attachments__link").getAttribute("href");
        APIResponse download = context.request().get(url(href));
        assertThat(download.status(), is(200));
        assertThat(download.headers().get("content-type"), containsString("application/pdf"));
        assertThat(new String(download.body(), StandardCharsets.US_ASCII), is(new String(PDF, StandardCharsets.US_ASCII)));
    }

    /** UC-002 A10: a file that is no PDF or JPEG is refused, and what the administrator typed stays in the form. */
    @Test
    void an_unacceptable_file_is_refused_and_the_values_stay() {
        signInAsAdministrator();
        fillEvent();
        page.locator("#attachments").setInputFiles(new FilePayload("virus.exe", "application/octet-stream", PDF));
        page.locator(".form-actions button[type='submit']").click();

        assertThat(page.locator(".error-summary").textContent(), containsString("Erlaubt sind nur PDF- und JPG-Dateien"));
        assertThat(page.locator("#title").inputValue(), is(title));
        assertThat(Event.count("title", title), is(0L));
    }

    /** UC-002 A1: the stored Attachment is listed in the form and can be removed there. */
    @Test
    void admin_removes_an_attachment_in_the_form() {
        signInAsAdministrator();
        fillEvent();
        page.locator("#attachments").setInputFiles(new FilePayload("weg.pdf", "application/pdf", PDF));
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/anlaesse");
        Event saved = Event.find("title", title).firstResult();

        page.navigate(url("/anlaesse/edit?id=" + saved.id));
        assertThat(page.locator(".attachments__item").count(), is(1));
        page.locator("input[name='removeAttachment']").check();
        page.locator(".form-actions button[type='submit']").click();
        page.waitForURL("**/anlaesse");

        page.navigate(url("/anlaesse/detail?slug=" + saved.slug));
        assertThat(page.locator(".attachments").count(), is(0));
    }

    private void fillEvent() {
        page.navigate(url("/anlaesse/add"));
        page.locator("#title").fill(title);
        page.locator("#date").fill("Sommer 2099");
        page.locator("#displayDate").fill("2099-07-01");
        page.locator("#location").fill("Genf");
        page.locator(".jodit-wysiwyg").click();
        page.keyboard().type("Ein Lager am See");
    }
}
