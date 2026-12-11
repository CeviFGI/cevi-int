package tools.cevi.contact;

import tools.cevi.infra.Transactions;
import java.util.List;

import io.quarkus.logging.Log;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import tools.cevi.infra.ValidationMessage;
import tools.cevi.infra.ValidationMessages;

@Path("kontakt")
public class ContactResource {
    private final Mailer mailer;
    private final Validator validator;

    @Inject
    public ContactResource(Mailer mailer, Validator validator) {
        this.mailer = mailer;
        this.validator = validator;
    }

    // UC-005 BR-003: one fixed recipient, taken from the configuration, never from the submission.
    @ConfigProperty(name = "application.contactform.to")
    String to;

    @CheckedTemplate
    public static class Templates {
        private Templates() {
        }

        public static native TemplateInstance form(String message, ValidationMessages validationMessages);
        public static native TemplateInstance submitted();
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance form() {
        return Templates.form("", ValidationMessages.none());
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance submit(@FormParam("message") String message, @FormParam("spam") String spam,
                                   @FormParam("website") String honeypot) {
        // UC-005 BR-005: the honeypot field is hidden from anyone using a browser normally, so a value
        // in it means the submission was produced automatically. Answering exactly as for an accepted
        // message keeps the sender from tuning around the check.
        if (honeypot != null && !honeypot.isBlank()) {
            Log.info("Discarded a contact form submission that filled the honeypot field");
            return Templates.submitted();
        }

        // UC-005 BR-001: only the expected number is accepted.
        // UC-005 BR-008: a wrong answer is a fault of the spam field like any other, so it is carried
        // the same way and the form can name it where it happened rather than in a banner.
        if (spam == null || !spam.equals("50")) {
            return Templates.form(message, ValidationMessages.of(List.of(
                    ValidationMessage.of("spam", "Bitte trage die Zahl 50 ein."))));
        }

        ContactFormEntry entry = new ContactFormEntry();
        entry.message = message;

        List<ValidationMessage> violations = validator.validate(entry).stream()
                .map(ValidationMessage::of).toList();
        if (!violations.isEmpty()) {
            return Templates.form(message, ValidationMessages.of(violations));
        }

        // UC-005 BR-002: recording and forwarding are independent, so a failure of one path does
        // not lose the message on the other.
        try {
            QuarkusTransaction.begin();
            entry.persist();
            QuarkusTransaction.commit();
            // UC-005 BR-007: the message text is personal data and would additionally allow forged log
            // lines to be injected, so only the reference is recorded.
            Log.info("Contact form entry persisted, id=" + entry.getId());
        } catch (Exception e) {
            Log.error("Unable to save a contact form entry to database. Trying to send the mail anyway", e);
            Transactions.rollbackIfActive();
        }

        try {
            mailer.send(
                    Mail.withText(to, "[Cevi International Webseite] Kontaktformular ausgefüllt", "Message: " + message)
            );
        } catch (Exception e) {
            Log.error("Unable to send the contact form mail to [" + to + "]", e);
        }

        return Templates.submitted();
    }
}
