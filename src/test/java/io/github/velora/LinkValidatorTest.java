package io.github.velora;

import static io.github.velora.LinkValidator.Result.NOT_A_LINK;
import static io.github.velora.LinkValidator.Result.NOT_HTTPS;
import static io.github.velora.LinkValidator.Result.SOURCE_NOT_ALLOWED;
import static io.github.velora.LinkValidator.Result.SUPPORTED;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class LinkValidatorTest {

    private static LinkValidator.Result check(String link) {
        return LinkValidator.check(link, List.of("archive.org"));
    }

    @Test
    void acceptsTheAllowedSiteAndItsSubdomains() {
        assertEquals(SUPPORTED, check("https://archive.org/details/x"));
        assertEquals(SUPPORTED, check("https://WWW.Archive.org:443/details/x"));
    }

    @Test
    void refusesLookAlikeAddresses() {
        assertEquals(SOURCE_NOT_ALLOWED, check("https://evilarchive.org/x"));
        assertEquals(SOURCE_NOT_ALLOWED, check("https://archive.org.example.com/x"));
        assertEquals(SOURCE_NOT_ALLOWED, check("https://archive.org:8443/x"));
        assertEquals(NOT_A_LINK, check("https://archive.org@example.com/x"));
    }

    @Test
    void refusesOtherKindsOfText() {
        assertEquals(NOT_HTTPS, check("http://archive.org/x"));
        assertEquals(NOT_HTTPS, check("file:///etc/passwd"));
        assertEquals(NOT_HTTPS, check("javascript:alert(1)"));
        assertEquals(NOT_A_LINK, check("archive.org/details/x"));
        assertEquals(NOT_A_LINK, check("https://exa mple"));
        assertEquals(NOT_A_LINK, check("https://archive.org/" + "a".repeat(600)));
    }
}
