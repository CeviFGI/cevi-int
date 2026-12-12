package tools.cevi.attachment;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import tools.cevi.infra.Changes;

import java.time.Instant;
import java.util.List;

/**
 * A PDF or JPEG file attached to an event or a voluntary service offer (FR-050). The row holds the
 * metadata; the content is a file beside the database (ADR-012).
 */
@Entity
@Table(name = "attachments")
public class Attachment extends PanacheEntityBase {
    /** {@link #ownerType} of an attachment of an event. */
    public static final String EVENT = "EVENT";
    /** {@link #ownerType} of an attachment of a voluntary service offer. */
    public static final String VOLUNTARY_SERVICE = "VOLUNTARY_SERVICE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    public int id;

    @Column(nullable = false)
    public String ownerType;
    @Column(nullable = false)
    public int ownerId;
    /** The name as visitors see it, already reduced (UC-002 BR-014). */
    @Column(nullable = false)
    public String fileName;
    @Column(nullable = false)
    public String contentType;
    @Column(name = "size", nullable = false)
    public long bytes;
    /** Random name of the file in the attachment directory; never derived from an uploaded name (NFR-050). */
    @Column(nullable = false, unique = true, updatable = false)
    public String storageKey;
    @Column(nullable = false)
    public int position;
    @Column(nullable = false, updatable = false)
    public Instant created;

    @PrePersist
    void recordCreation() {
        created = Changes.now();
    }

    /** The attachments of one event or offer in the order they are shown (UC-014 step 1). */
    public static List<Attachment> forOwner(String ownerType, int ownerId) {
        return list("ownerType = :type and ownerId = :id", Sort.by("position").and("id"),
                Parameters.with("type", ownerType).and("id", ownerId));
    }

    /** Every storage key in use, to find the files no row refers to (ADR-012). */
    public static List<String> allStorageKeys() {
        return getEntityManager().createQuery("select a.storageKey from Attachment a", String.class).getResultList();
    }

    /** The address a visitor downloads the attachment from (UC-014 BR-003). */
    public String address() {
        return "/anhang/" + id;
    }

    /** The size as a visitor reads it (UC-014 BR-004). */
    public String readableSize() {
        return AttachmentRules.formatSize(bytes);
    }
}
