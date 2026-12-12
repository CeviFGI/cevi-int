package tools.cevi.attachment;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.cevi.event.Event;
import tools.cevi.fixture.Csrf;
import tools.cevi.voluntary.VoluntaryService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-002 (Attachments of an event: step 3, A1, A3, A10, BR-013, BR-014, BR-015), UC-004 (the same for
 * offers: A9, BR-010) and UC-014 (Download Attachments: steps 1-3, A1-A3, BR-001, BR-002, BR-003),
 * driven through the forms and addresses a browser uses.
 */
@QuarkusTest
class AttachmentTest {
    private static final byte[] PDF = "%PDF-1.7 flyer".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2, 3};

    @AfterEach
    void clean() {
        QuarkusTransaction.requiringNew().run(() -> {
            List<Attachment> all = Attachment.listAll();
            all.forEach(a -> Path.of("target/test-attachments").resolve(a.storageKey).toFile().delete());
            Attachment.deleteAll();
            Event.delete("title like ?1", "ATT %");
            VoluntaryService.delete("organization like ?1", "ATT %");
        });
    }

    // ---- UC-002 step 3, UC-014 main success scenario --------------------------------------------

    /** UC-002 step 3, BR-013, BR-014; UC-014 steps 1-3, BR-002: two Attachments are stored, listed and delivered. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void an_event_with_two_attachments_lists_and_delivers_them() {
        String slug = addEvent(eventForm("ATT main"), file("Flyer Sommer.PDF", PDF), file("bild.jpeg", JPG)).slug();

        List<Attachment> stored = attachmentsOf(slug);
        assertEquals(2, stored.size());
        assertEquals("Flyer_Sommer.pdf", stored.get(0).fileName);
        assertEquals(1, stored.get(0).position);
        assertEquals("bild.jpeg", stored.get(1).fileName);
        assertEquals(2, stored.get(1).position);

        // UC-014 step 1: file name and size, in the order they were added, on the Event Page
        given().queryParam("slug", slug).when().get("/anlaesse/detail").then().statusCode(200)
                .body(containsString("href=\"/anhang/" + stored.get(0).id + "\""))
                .body(containsString("Flyer_Sommer.pdf"))
                .body(containsString("1 KB"));

        // UC-014 step 3, BR-002: delivered as the verified type, shown inline, nosniff
        given().when().get("/anhang/" + stored.get(0).id).then().statusCode(200)
                .contentType("application/pdf")
                .header("Content-Disposition", "inline; filename=\"Flyer_Sommer.pdf\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(equalTo(new String(PDF, StandardCharsets.US_ASCII)));
        given().when().get("/anhang/" + stored.get(1).id).then().statusCode(200).contentType("image/jpeg");
    }

    /** UC-014 BR-001: no sign-in is needed to download; the test runs without a session. */
    @Test
    void a_visitor_downloads_without_signing_in() {
        int id = createEventWithAttachment("ATT visitor", "x.pdf", PDF);

        given().when().get("/anhang/" + id).then().statusCode(200).contentType("application/pdf");
    }

    /** UC-014 A1: an event without Attachments shows no list. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void an_event_without_attachments_shows_no_list() {
        String slug = addEvent(eventForm("ATT none")).slug();

        given().queryParam("slug", slug).when().get("/anlaesse/detail").then().statusCode(200)
                .body(not(containsString("Anhänge")));
    }

    /** UC-002 BR-013: exactly 5 Attachments are accepted. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void five_attachments_are_accepted() {
        String slug = addEvent(eventForm("ATT five"), file("1.pdf", PDF), file("2.pdf", PDF), file("3.pdf", PDF),
                file("4.pdf", PDF), file("5.pdf", PDF)).slug();

        assertEquals(5, attachmentsOf(slug).size());
    }

    // ---- UC-002 A10: attachments that cannot be accepted ----------------------------------------

    /** UC-002 A10, BR-013: a sixth Attachment rejects the whole entry; nothing is stored. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void six_attachments_are_rejected_and_nothing_is_stored() {
        rejected(eventForm("ATT six"), "höchstens 5", file("1.pdf", PDF), file("2.pdf", PDF), file("3.pdf", PDF),
                file("4.pdf", PDF), file("5.pdf", PDF), file("6.pdf", PDF));

        assertEquals(0, Event.count("title", "ATT six"));
        assertEquals(0, Attachment.count());
    }

    /** UC-002 A10, BR-013: only PDF and JPEG by name. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void another_extension_is_rejected() {
        rejected(eventForm("ATT ext"), "Erlaubt sind nur PDF- und JPG-Dateien", file("virus.exe", PDF));
        rejected(eventForm("ATT png"), "Erlaubt sind nur PDF- und JPG-Dateien", file("bild.png", JPG));

        assertEquals(0, Event.count("title like ?1", "ATT %"));
    }

    /** UC-002 A10, BR-013, NFR-049: a file renamed to .pdf whose content is no PDF is rejected. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void a_renamed_file_is_rejected() {
        rejected(eventForm("ATT fake"), "Inhalt passt nicht zum Dateityp", file("trick.pdf", "<html><script>x</script>".getBytes()));
        rejected(eventForm("ATT fake2"), "Inhalt passt nicht zum Dateityp", file("trick.jpg", PDF));
    }

    /** UC-002 A10, BR-013: an empty file is rejected. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void an_empty_file_is_rejected() {
        rejected(eventForm("ATT empty"), "Die Datei ist leer", file("leer.pdf", new byte[0]));
    }

    /** UC-002 A10, BR-013: 20 MB are accepted, one byte more is rejected, and the entered values come back. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void the_size_limit_is_20_mb() {
        byte[] exactly = new byte[(int) AttachmentRules.MAX_BYTES];
        System.arraycopy(PDF, 0, exactly, 0, PDF.length);
        byte[] oneMore = new byte[exactly.length + 1];
        System.arraycopy(PDF, 0, oneMore, 0, PDF.length);

        String body = rejected(eventForm("ATT toobig"), "grösser als 20 MB", file("gross.pdf", oneMore));
        assertTrue(body.contains("ATT toobig"), "the typed values stay in the form (A10 step 1)");
        String slug = addEvent(eventForm("ATT 20mb"), file("genau.pdf", exactly)).slug();
        assertEquals(AttachmentRules.MAX_BYTES, attachmentsOf(slug).getFirst().bytes);
    }

    // ---- UC-002 A1, BR-014, BR-015 ---------------------------------------------------------------

    /** UC-002 A1, BR-014: removing and adding in one change keeps the order, numbered from 1, and deletes the file. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void a_change_removes_adds_and_renumbers() {
        String slug = addEvent(eventForm("ATT change"), file("a.pdf", PDF), file("b.pdf", PDF), file("c.pdf", PDF)).slug();
        List<Attachment> before = attachmentsOf(slug);
        Path removedFile = Path.of("target/test-attachments").resolve(before.get(1).storageKey);
        assertTrue(Files.exists(removedFile));

        submit(eventForm("ATT change").with("id", String.valueOf(eventId(slug))).with("slug", slug)
                .with("removeAttachment", String.valueOf(before.get(1).id)), file("d.jpg", JPG))
                .then().statusCode(303);

        List<Attachment> after = attachmentsOf(slug);
        assertEquals(List.of("a.pdf", "c.pdf", "d.jpg"), after.stream().map(a -> a.fileName).toList());
        assertEquals(List.of(1, 2, 3), after.stream().map(a -> a.position).toList());
        assertFalse(Files.exists(removedFile), "the file of a removed Attachment is gone");
    }

    /** UC-002 BR-015: adding an Attachment moves the Last Change, so the News Feed lists the event as updated. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void a_change_of_attachments_moves_the_last_change() throws InterruptedException {
        String slug = addEvent(eventForm("ATT lastchange")).slug();
        Instant before = lastChangeOf(slug);
        Thread.sleep(10);

        submit(eventForm("ATT lastchange").with("id", String.valueOf(eventId(slug))).with("slug", slug), file("neu.pdf", PDF))
                .then().statusCode(303);

        assertTrue(lastChangeOf(slug).isAfter(before));
    }

    /** UC-002 A3, BR-014: removing an event removes its Attachments, rows and files. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void removing_an_event_removes_its_attachments() {
        String slug = addEvent(eventForm("ATT remove"), file("a.pdf", PDF)).slug();
        Attachment attachment = attachmentsOf(slug).getFirst();
        Path stored = Path.of("target/test-attachments").resolve(attachment.storageKey);
        assertTrue(Files.exists(stored));

        Csrf.given().formParam("id", eventId(slug)).when().redirects().follow(false).post("/anlaesse/delete").then().statusCode(303);

        assertEquals(0, Attachment.count("id", attachment.id));
        assertFalse(Files.exists(stored));
        given().when().get("/anhang/" + attachment.id).then().statusCode(404);
    }

    // ---- UC-014 A2, A3, BR-003 -------------------------------------------------------------------

    /** UC-014 A2: an Attachment that no longer exists gives the Not-Found Page. */
    @Test
    void an_unknown_attachment_is_not_found() {
        given().when().get("/anhang/99999999").then().statusCode(404).body(containsString("Diese Seite gibt es nicht"));
    }

    /** UC-014 A3: a row whose file cannot be delivered gives a notice with the way back, not an error page. */
    @Test
    void a_missing_file_gives_a_notice() throws Exception {
        int id = createEventWithAttachment("ATT gone", "x.pdf", PDF);
        Attachment attachment = Attachment.findById(id);
        Files.delete(Path.of("target/test-attachments").resolve(attachment.storageKey));

        given().when().get("/anhang/" + id).then().statusCode(503)
                .body(containsString("im Moment nicht verfügbar")).body(containsString("/anlaesse"));
    }

    /** UC-014 BR-003: the address is a number; anything else is not an Attachment and reveals no path. */
    @Test
    void the_address_names_no_path() {
        given().when().get("/anhang/..%2F..%2Fetc%2Fpasswd").then().statusCode(404);
        given().when().get("/anhang/abc").then().statusCode(404);
    }

    // ---- UC-004 -----------------------------------------------------------------------------------

    /** UC-004 step 3, BR-010; UC-014: an offer with an Attachment lists and delivers it. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void an_offer_with_an_attachment_lists_and_delivers_it() {
        String slug = "att-" + UUID.randomUUID();
        withFile(Csrf.givenMultipart(), file("Programm.pdf", PDF))
                .multiPart("slug", slug).multiPart("organization", "ATT Org").multiPart("organizationLink", "https://example.org")
                .multiPart("location", "Peru").multiPart("description", "Beschreibung")
                .when().redirects().follow(false).post("/volontariat").then().statusCode(303);

        Attachment attachment = Attachment.<Attachment>find("ownerType", Attachment.VOLUNTARY_SERVICE).firstResult();
        given().queryParam("slug", slug).when().get("/volontariat/detail").then().statusCode(200)
                .body(containsString("href=\"/anhang/" + attachment.id + "\"")).body(containsString("Programm.pdf"));
        given().when().get("/anhang/" + attachment.id).then().statusCode(200).contentType("application/pdf");
    }

    /** UC-004 A9: an unacceptable Attachment rejects the whole offer. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void an_unacceptable_attachment_rejects_the_offer() {
        withFile(Csrf.givenMultipart(), file("virus.exe", PDF))
                .multiPart("slug", "att-" + UUID.randomUUID()).multiPart("organization", "ATT Org2")
                .multiPart("organizationLink", "https://example.org").multiPart("location", "Peru")
                .multiPart("description", "Beschreibung")
                .when().post("/volontariat").then().statusCode(400).body(containsString("Erlaubt sind nur PDF- und JPG-Dateien"))
                .body(containsString("ATT Org2"));

        assertEquals(0, VoluntaryService.count("organization", "ATT Org2"));
    }

    // ---- UC-002 BR-001, BR-009 ---------------------------------------------------------------------

    /** UC-002 BR-001: a visitor cannot add Attachments. */
    @Test
    void a_visitor_cannot_submit_attachments() {
        eventForm("ATT anon").applyTo(Csrf.givenMultipart()).multiPart("attachments", "a.pdf", PDF, "application/pdf")
                .redirects().follow(false).when().post("/anlaesse").then().statusCode(302)
                .header("location", containsString("/auth/login"));
    }

    /** UC-002 BR-009: a multipart submission without the CSRF token is refused. */
    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void a_multipart_submission_needs_the_token() {
        given().multiPart("title", "ATT csrf").multiPart("attachments", "a.pdf", PDF, "application/pdf")
                .when().post("/anlaesse").then().statusCode(400);

        assertEquals(0, Event.count("title", "ATT csrf"));
    }

    /** ADR-012, NFR-049: only the two administrator forms accept bodies above 1 MB. */
    @Test
    void another_form_keeps_the_small_body_limit() {
        Csrf.given().formParam("message", "x".repeat(1_500_000)).when().post("/kontakt").then().statusCode(413);
    }

    // ---- helpers -----------------------------------------------------------------------------------

    private record Form(java.util.Map<String, String> values) {
        Form with(String name, String value) {
            var copy = new java.util.LinkedHashMap<>(values);
            copy.put(name, value);
            return new Form(copy);
        }

        RequestSpecification applyTo(RequestSpecification spec) {
            values.forEach(spec::multiPart);
            return spec;
        }

        String slug() {
            return values.get("slug");
        }
    }

    private record Upload(String name, byte[] content) {
    }

    private static Upload file(String name, byte[] content) {
        return new Upload(name, content);
    }

    private static Form eventForm(String title) {
        var values = new java.util.LinkedHashMap<String, String>();
        values.put("title", title);
        values.put("slug", "att-" + UUID.randomUUID());
        values.put("date", "Sommer 2099");
        values.put("displayDate", "2099-07-01");
        values.put("location", "Genf");
        values.put("description", "Beschreibung");
        return new Form(values);
    }

    private static RequestSpecification withFile(RequestSpecification spec, Upload... uploads) {
        for (Upload upload : uploads) {
            spec.multiPart("attachments", upload.name(), upload.content(), "application/octet-stream");
        }
        return spec;
    }

    private static io.restassured.response.Response submit(Form form, Upload... uploads) {
        RequestSpecification spec = Csrf.givenMultipart();
        form.applyTo(spec);
        return withFile(spec, uploads).when().redirects().follow(false).post("/anlaesse");
    }

    /** Adds an event through the form and expects it to be accepted. */
    private static Form addEvent(Form form, Upload... uploads) {
        submit(form, uploads).then().statusCode(303);
        return form;
    }

    /** Submits the form and expects the rejection with the given reason; returns the page. */
    private static String rejected(Form form, String reason, Upload... uploads) {
        return submit(form, uploads).then().statusCode(400).body(containsString(reason)).extract().asString();
    }

    private static int eventId(String slug) {
        Event event = Event.find("slug", slug).firstResult();
        return event.id;
    }

    /** Read in a transaction of its own: the test thread's session would answer with the entity it loaded before. */
    private static Instant lastChangeOf(String slug) {
        return QuarkusTransaction.requiringNew().call(() -> Event.<Event>find("slug", slug).firstResult().lastChange);
    }

    private static List<Attachment> attachmentsOf(String slug) {
        return QuarkusTransaction.requiringNew().call(() -> Attachment.forOwner(Attachment.EVENT, eventId(slug)));
    }

    /** Stores an event with one Attachment directly, for the tests of the download that need no administrator. */
    private static int createEventWithAttachment(String title, String fileName, byte[] content) {
        return QuarkusTransaction.requiringNew().call(() -> {
            Event event = new Event();
            event.title = title;
            event.slug = "att-" + UUID.randomUUID();
            event.date = "Sommer 2099";
            event.displayDate = java.time.LocalDate.of(2099, 7, 1);
            event.location = "Genf";
            event.description = "Beschreibung";
            event.persist();
            try {
                Path source = Files.createTempFile("att", ".tmp");
                Files.write(source, content);
                Path directory = Path.of("target/test-attachments");
                Files.createDirectories(directory);
                String key = UUID.randomUUID().toString();
                Files.copy(source, directory.resolve(key));
                Files.delete(source);
                Attachment attachment = new Attachment();
                attachment.ownerType = Attachment.EVENT;
                attachment.ownerId = event.id;
                attachment.fileName = AttachmentRules.reduceName(fileName);
                attachment.contentType = AttachmentRules.typeOf(fileName);
                attachment.bytes = content.length;
                attachment.storageKey = key;
                attachment.position = 1;
                attachment.persist();
                return attachment.id;
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        });
    }
}
