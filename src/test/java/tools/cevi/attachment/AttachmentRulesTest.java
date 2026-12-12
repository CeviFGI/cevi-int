package tools.cevi.attachment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-002 BR-013 (types and content of an Attachment), UC-002 BR-014 (the reduced file name) and
 * UC-014 BR-004 (the size as a visitor reads it).
 */
class AttachmentRulesTest {

    /** UC-002 BR-013: only .pdf, .jpg and .jpeg, in any case; judged on the name as supplied. */
    @Test
    void types_follow_the_extension_of_the_supplied_name() {
        assertEquals(AttachmentRules.PDF, AttachmentRules.typeOf("Flyer.PDF"));
        assertEquals(AttachmentRules.JPEG, AttachmentRules.typeOf("bild.jpg"));
        assertEquals(AttachmentRules.JPEG, AttachmentRules.typeOf("bild.JPEG"));
        assertNull(AttachmentRules.typeOf("skript.exe"));
        assertNull(AttachmentRules.typeOf("bild.png"));
        assertNull(AttachmentRules.typeOf("ohne-endung"));
        assertNull(AttachmentRules.typeOf("pdf"));
        assertNull(AttachmentRules.typeOf(null));
    }

    /** UC-002 BR-013: the start of the content must match the type. */
    @Test
    void content_must_match_its_type() {
        assertTrue(AttachmentRules.contentMatches(AttachmentRules.PDF, "%PDF-1.7".getBytes()));
        assertFalse(AttachmentRules.contentMatches(AttachmentRules.PDF, "<html>".getBytes()));
        assertFalse(AttachmentRules.contentMatches(AttachmentRules.PDF, "%PDF".getBytes()));
        assertTrue(AttachmentRules.contentMatches(AttachmentRules.JPEG, new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}));
        assertFalse(AttachmentRules.contentMatches(AttachmentRules.JPEG, "%PDF-".getBytes()));
        assertFalse(AttachmentRules.contentMatches(AttachmentRules.JPEG, new byte[] {(byte) 0xFF, (byte) 0xD8}));
        assertFalse(AttachmentRules.contentMatches("text/html", "%PDF-".getBytes()));
    }

    /** UC-002 BR-014: the examples of the rule. */
    @Test
    void names_are_reduced_as_the_rule_says() {
        assertEquals("Flyer_Sommer.pdf", AttachmentRules.reduceName("Flyer Sommer.PDF"));
        assertEquals("aeoeue.pdf", AttachmentRules.reduceName("äöü.PDF"));
        assertEquals("anhang.pdf", AttachmentRules.reduceName("***.pdf"));
        assertEquals("Cafe-Menue.jpg", AttachmentRules.reduceName("Café-Menü.jpg"));
        assertEquals("Strasse.jpeg", AttachmentRules.reduceName("Straße.JPEG"));
    }

    /** UC-002 BR-014: a path the device may send never reaches the name. */
    @Test
    void a_path_in_the_name_is_cut_off() {
        assertEquals("passwd.pdf", AttachmentRules.reduceName("../../etc/passwd.pdf"));
        assertEquals("datei.pdf", AttachmentRules.reduceName("C:\\Users\\x\\datei.pdf"));
    }

    /** UC-002 BR-014: two Attachments may share a name, and nothing but letters, digits, dot and hyphen remains. */
    @Test
    void only_permitted_characters_remain() {
        assertEquals("a_b_c.pdf", AttachmentRules.reduceName("a b\"c.pdf"));
        assertTrue(AttachmentRules.reduceName("<script>alert(1)</script>.pdf").matches("[A-Za-z0-9._-]+"));
        assertTrue(AttachmentRules.reduceName("x".repeat(500) + ".pdf").length() <= 255);
    }

    /** UC-014 BR-004: KB below 1 MB rounded up, MB with one decimal place and a point from there on. */
    @Test
    void sizes_are_shown_as_the_rule_says() {
        assertEquals("1 KB", AttachmentRules.formatSize(1));
        assertEquals("340 KB", AttachmentRules.formatSize(340L * 1024));
        assertEquals("341 KB", AttachmentRules.formatSize(340L * 1024 + 1));
        assertEquals("1.0 MB", AttachmentRules.formatSize(1024 * 1024));
        assertEquals("1.0 MB", AttachmentRules.formatSize(1024 * 1024 - 1));
        assertEquals("2.4 MB", AttachmentRules.formatSize((long) (2.4 * 1024 * 1024)));
        assertEquals("20.0 MB", AttachmentRules.formatSize(AttachmentRules.MAX_BYTES));
    }
}
