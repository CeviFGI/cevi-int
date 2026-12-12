package tools.cevi.attachment;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * The files of the Attachments, in one directory beside the database (ADR-012, NFR-051). A file is
 * addressed only by its random storage key, which this class generates, so no request and no
 * uploaded name can reach a path outside the directory (NFR-050).
 */
@ApplicationScoped
public class AttachmentStore {
    /** A file younger than this is never swept: it may belong to a change still being saved. */
    private static final Duration SWEEP_MIN_AGE = Duration.ofHours(1);

    private final Path directory;

    public AttachmentStore(@ConfigProperty(name = "application.attachments.directory") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    /** Creates the directory and removes what an interrupted change left behind (ADR-012). */
    void onStart(@Observes StartupEvent event) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new IllegalStateException("The attachment directory " + directory + " cannot be created", e);
        }
        sweep(Attachment.allStorageKeys());
    }

    /** Copies an uploaded file into the directory under a new random key; the key is returned. */
    public String store(Path source) throws IOException {
        Files.createDirectories(directory);
        String key = UUID.randomUUID().toString();
        Files.copy(source, resolve(key), StandardCopyOption.REPLACE_EXISTING);
        return key;
    }

    public Path path(String key) {
        return resolve(key);
    }

    public boolean exists(String key) {
        return Files.isRegularFile(resolve(key));
    }

    public InputStream open(String key) throws IOException {
        return Files.newInputStream(resolve(key));
    }

    /** Removes a file; a file that is already gone is no failure. */
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException | IllegalArgumentException e) {
            Log.warn("Attachment file " + key + " could not be removed: " + e.getMessage());
        }
    }

    /**
     * Removes the files no row refers to and that are older than an hour: what a failed add or
     * removal may leave behind (ADR-012; UC-002 failure postconditions).
     */
    public void sweep(Iterable<String> keysInUse) {
        Set<String> inUse = new java.util.HashSet<>();
        keysInUse.forEach(inUse::add);
        Instant limit = Instant.now().minus(SWEEP_MIN_AGE);
        try (Stream<Path> files = Files.list(directory)) {
            files.filter(Files::isRegularFile)
                    .filter(file -> !inUse.contains(file.getFileName().toString()))
                    .filter(file -> isOlderThan(file, limit))
                    .forEach(file -> delete(file.getFileName().toString()));
        } catch (IOException e) {
            Log.warn("The attachment directory could not be swept: " + e.getMessage());
        }
    }

    private static boolean isOlderThan(Path file, Instant limit) {
        try {
            return Files.getLastModifiedTime(file).toInstant().isBefore(limit);
        } catch (IOException _) {
            return false;
        }
    }

    // NFR-050: a key is only ever a name inside the directory
    private Path resolve(String key) {
        Path resolved = directory.resolve(key).normalize();
        if (!directory.equals(resolved.getParent())) {
            throw new IllegalArgumentException("Not an attachment key: " + key);
        }
        return resolved;
    }
}
