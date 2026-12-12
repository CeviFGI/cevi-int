package tools.cevi.attachment;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import tools.cevi.infra.ValidationMessage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Adding and removing the Attachments of an event or a voluntary service offer in one change of
 * its form (UC-002, UC-004). The resource checks the submission with {@link #check}, then applies
 * it inside its transaction with {@link #apply} and finishes with {@link Change#committed()} or
 * {@link Change#rolledBack()}: files are written before their rows and removed after the removal
 * of their rows, so a failure leaves at most a file no row refers to, never a row without its
 * file (ADR-012, NFR-051).
 */
@ApplicationScoped
public class Attachments {
    /** The id of the field of the forms, so that the error summary links at it. */
    public static final String FIELD = "attachments";

    private final AttachmentStore store;

    @Inject
    public Attachments(AttachmentStore store) {
        this.store = store;
    }

    /** The files the administrator really selected: a browser sends an empty part for none. */
    public static List<FileUpload> selected(List<FileUpload> uploads) {
        if (uploads == null) {
            return List.of();
        }
        return uploads.stream().filter(upload -> upload.fileName() != null && !upload.fileName().isBlank()).toList();
    }

    /**
     * What is wrong with the submitted Attachments, or nothing. Nothing is stored here.
     *
     * @param ownerType   {@link Attachment#EVENT} or {@link Attachment#VOLUNTARY_SERVICE}
     * @param ownerId     the id of the owner, 0 while it is being added
     * @param uploads     the files selected in the form, already {@link #selected}
     * @param removals    the ids of the stored Attachments the administrator wants removed
     */
    // UC-002 BR-013: at most 5, each at most 20 MB, only PDF and JPEG whose content matches
    public Set<ValidationMessage> check(String ownerType, int ownerId, List<FileUpload> uploads, List<Long> removals) {
        Set<ValidationMessage> violations = new LinkedHashSet<>();
        long kept = ownerId == 0 ? 0 : Attachment.forOwner(ownerType, ownerId).stream()
                .filter(attachment -> removals == null || !removals.contains((long) attachment.id)).count();
        if (kept + uploads.size() > AttachmentRules.MAX_COUNT) {
            violations.add(ValidationMessage.of(FIELD, "Es sind höchstens " + AttachmentRules.MAX_COUNT
                    + " Anhänge möglich; es wären " + (kept + uploads.size()) + "."));
        }
        for (FileUpload upload : uploads) {
            String problem = problemWith(upload);
            if (problem != null) {
                violations.add(ValidationMessage.of(FIELD, "«" + AttachmentRules.reduceName(upload.fileName()) + "»: " + problem));
            }
        }
        return violations;
    }

    private static String problemWith(FileUpload upload) {
        String type = AttachmentRules.typeOf(upload.fileName());
        if (type == null) {
            return "Erlaubt sind nur PDF- und JPG-Dateien (.pdf, .jpg, .jpeg).";
        }
        if (upload.size() <= 0) {
            return "Die Datei ist leer.";
        }
        if (upload.size() > AttachmentRules.MAX_BYTES) {
            return "Die Datei ist grösser als 20 MB.";
        }
        try (InputStream in = java.nio.file.Files.newInputStream(upload.uploadedFile())) {
            if (!AttachmentRules.contentMatches(type, in.readNBytes(5))) {
                return "Der Inhalt passt nicht zum Dateityp.";
            }
        } catch (IOException e) {
            Log.warn("Uploaded attachment could not be read: " + e.getMessage());
            return "Die Datei konnte nicht gelesen werden.";
        }
        return null;
    }

    /**
     * Records the removals and the new Attachments of an owner that is already stored. Runs inside
     * the transaction of the resource; the files of the new Attachments are written first.
     *
     * @throws UncheckedIOException when a file cannot be written; {@code change.rolledBack()} then
     *                              removes what was written so far
     */
    public Change apply(String ownerType, int ownerId, List<FileUpload> uploads, List<Long> removals) {
        Change change = new Change(store);
        List<Attachment> remaining = new ArrayList<>();
        for (Attachment attachment : Attachment.forOwner(ownerType, ownerId)) {
            if (removals != null && removals.contains((long) attachment.id)) {
                change.removedKeys.add(attachment.storageKey);
                attachment.delete();
                change.changed = true;
            } else {
                remaining.add(attachment);
            }
        }
        try {
            for (FileUpload upload : uploads) {
                remaining.add(add(ownerType, ownerId, upload, change));
            }
        } catch (IOException e) {
            change.rolledBack();
            throw new UncheckedIOException(e);
        } catch (RuntimeException e) {
            change.rolledBack();
            throw e;
        }
        // UC-002 BR-014: shown in the order they were added, numbered from 1 without gaps
        int position = 1;
        for (Attachment attachment : remaining) {
            attachment.position = position++;
        }
        return change;
    }

    private Attachment add(String ownerType, int ownerId, FileUpload upload, Change change) throws IOException {
        String key = store.store(upload.uploadedFile());
        change.newKeys.add(key);
        Attachment attachment = new Attachment();
        attachment.ownerType = ownerType;
        attachment.ownerId = ownerId;
        attachment.fileName = AttachmentRules.reduceName(upload.fileName());
        attachment.contentType = AttachmentRules.typeOf(upload.fileName());
        attachment.bytes = upload.size();
        attachment.storageKey = key;
        attachment.position = 0;
        attachment.persist();
        change.changed = true;
        return attachment;
    }

    /** Removes every Attachment of an owner that is being removed (UC-002 A3, BR-014). */
    public Change removeAll(String ownerType, int ownerId) {
        Change change = new Change(store);
        for (Attachment attachment : Attachment.forOwner(ownerType, ownerId)) {
            change.removedKeys.add(attachment.storageKey);
            attachment.delete();
            change.changed = true;
        }
        return change;
    }

    /** The Attachments of an owner for the form and the page. */
    public List<Attachment> of(String ownerType, int ownerId) {
        return ownerId == 0 ? List.of() : Attachment.forOwner(ownerType, ownerId);
    }

    /** What one change did to the files; finished by {@link #committed()} or {@link #rolledBack()}. */
    public static final class Change {
        private final AttachmentStore store;
        private final List<String> newKeys = new ArrayList<>();
        private final List<String> removedKeys = new ArrayList<>();
        private boolean changed;

        private Change(AttachmentStore store) {
            this.store = store;
        }

        /** Whether an Attachment was added or removed (UC-002 BR-015). */
        public boolean changed() {
            return changed;
        }

        /** After the commit: the files of the removed Attachments go. */
        public void committed() {
            removedKeys.forEach(store::delete);
            if (changed) {
                // ADR-012: also what an earlier failed change left behind
                store.sweep(Attachment.allStorageKeys());
            }
        }

        /** After the rollback: the files written for this change go; the removed ones stay. */
        public void rolledBack() {
            newKeys.forEach(store::delete);
        }
    }
}
