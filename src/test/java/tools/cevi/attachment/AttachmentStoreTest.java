package tools.cevi.attachment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-002 postconditions and NFR-050, NFR-051: the files of the Attachments are addressed only by
 * their random key, and a file no row refers to is swept once it is old enough.
 */
class AttachmentStoreTest {

    @TempDir
    Path directory;

    @Test
    void a_stored_file_is_named_by_a_random_key_and_can_be_read_and_removed() throws IOException {
        AttachmentStore store = new AttachmentStore(directory.toString());
        Path source = Files.writeString(Files.createTempFile(directory, "upload", ".tmp"), "%PDF-1.7");

        String key = store.store(source);

        assertTrue(store.exists(key));
        assertEquals("%PDF-1.7", new String(store.open(key).readAllBytes()));
        assertEquals(directory, store.path(key).getParent());
        store.delete(key);
        assertFalse(store.exists(key));
        store.delete(key);
    }

    /** NFR-050: no key can name a file outside the directory. */
    @Test
    void a_key_cannot_leave_the_directory() {
        AttachmentStore store = new AttachmentStore(directory.toString());

        assertThrows(IllegalArgumentException.class, () -> store.path("../secret"));
        assertThrows(IllegalArgumentException.class, () -> store.path("/etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> store.path("sub/file"));
    }

    /** ADR-012: only a file that is both unreferenced and older than an hour is swept. */
    @Test
    void only_old_files_without_a_row_are_swept() throws IOException {
        AttachmentStore store = new AttachmentStore(directory.toString());
        Path referenced = oldFile("referenced");
        Path orphan = oldFile("orphan");
        Path recent = Files.writeString(directory.resolve("recent"), "x");

        store.sweep(List.of("referenced"));

        assertTrue(Files.exists(referenced));
        assertFalse(Files.exists(orphan));
        assertTrue(Files.exists(recent));
    }

    private Path oldFile(String name) throws IOException {
        Path file = Files.writeString(directory.resolve(name), "x");
        Files.setLastModifiedTime(file, FileTime.from(Instant.now().minus(2, ChronoUnit.HOURS)));
        return file;
    }
}
