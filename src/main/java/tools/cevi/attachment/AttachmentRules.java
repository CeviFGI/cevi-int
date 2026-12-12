package tools.cevi.attachment;

import java.text.Normalizer;
import java.util.Locale;

/**
 * What an Attachment may be and how its name and size are shown: the rules that need no database
 * and no file (UC-002 BR-013, BR-014; UC-014 BR-004; NFR-049).
 */
public final class AttachmentRules {
    /** UC-002 BR-013: at most 5 attachments per event or offer. */
    public static final int MAX_COUNT = 5;
    /** UC-002 BR-013: at most 20 MB (20 971 520 bytes) each. */
    public static final long MAX_BYTES = 20L * 1024 * 1024;
    public static final String PDF = "application/pdf";
    public static final String JPEG = "image/jpeg";

    private static final String FALLBACK_NAME = "anhang";
    private static final int MAX_BASE_LENGTH = 200;
    private static final long KB = 1024;
    private static final long MB = 1024 * KB;

    private AttachmentRules() {
    }

    /**
     * The type a file name promises, judged on the name as the device supplied it, before any
     * reduction (UC-002 BR-013, BR-014); {@code null} for every other extension.
     */
    // UC-002 BR-013: only .pdf, .jpg and .jpeg are accepted
    public static String typeOf(String originalName) {
        String extension = extensionOf(leaf(originalName));
        return switch (extension) {
            case "pdf" -> PDF;
            case "jpg", "jpeg" -> JPEG;
            default -> null;
        };
    }

    /** Whether the first bytes of a file are those of its type: {@code %PDF-} or {@code FF D8 FF}. */
    // UC-002 BR-013: a file of another type renamed to .pdf or .jpg is rejected (NFR-049)
    public static boolean contentMatches(String contentType, byte[] head) {
        if (PDF.equals(contentType)) {
            return head.length >= 5 && head[0] == '%' && head[1] == 'P' && head[2] == 'D' && head[3] == 'F' && head[4] == '-';
        }
        if (JPEG.equals(contentType)) {
            return head.length >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF;
        }
        return false;
    }

    /**
     * The name visitors see and the download is saved under: umlauts and accents transliterated,
     * every other character apart from letters, digits, dot and hyphen replaced by an underscore,
     * the case of the letters kept and the extension in lower case; a name with no letter and no
     * digit before the extension becomes {@code anhang}.
     */
    // UC-002 BR-014: the reduced name of an Attachment
    public static String reduceName(String originalName) {
        String name = leaf(originalName);
        String extension = extensionOf(name);
        String base = extension.isEmpty() ? name : name.substring(0, name.length() - extension.length() - 1);
        String reduced = reduce(base);
        if (reduced.length() > MAX_BASE_LENGTH) {
            reduced = reduced.substring(0, MAX_BASE_LENGTH);
        }
        if (reduced.chars().noneMatch(Character::isLetterOrDigit)) {
            reduced = FALLBACK_NAME;
        }
        return extension.isEmpty() ? reduced : reduced + "." + reduce(extension).toLowerCase(Locale.ROOT);
    }

    /** One KB is 1 024 bytes, one MB 1 024 KB; below 1 MB whole KB rounded up, above one decimal place. */
    // UC-014 BR-004: the size as a visitor reads it
    public static String formatSize(long bytes) {
        if (bytes < MB) {
            long kb = (bytes + KB - 1) / KB;
            return kb >= KB ? "1.0 MB" : kb + " KB";
        }
        return String.format(Locale.ROOT, "%.1f MB", bytes / (double) MB);
    }

    private static String leaf(String name) {
        if (name == null) {
            return "";
        }
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        return name.substring(slash + 1).trim();
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot <= 0 || dot == name.length() - 1 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String reduce(String text) {
        String transliterated = text.replace("ä", "ae").replace("ö", "oe").replace("ü", "ue")
                .replace("Ä", "Ae").replace("Ö", "Oe").replace("Ü", "Ue").replace("ß", "ss");
        String plain = Normalizer.normalize(transliterated, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        StringBuilder out = new StringBuilder(plain.length());
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            boolean allowed = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '.' || c == '-';
            out.append(allowed ? c : '_');
        }
        return out.toString();
    }
}
