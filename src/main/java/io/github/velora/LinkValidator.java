package io.github.velora;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;

/** Checks the shape of a link. It never opens or downloads anything. */
final class LinkValidator {

    enum Result { SUPPORTED, NOT_A_LINK, NOT_HTTPS, SOURCE_NOT_ALLOWED }

    private static final int LONGEST_LINK = 500;

    private LinkValidator() {
    }

    static Result check(String link, List<String> allowedHosts) {
        if (link.length() > LONGEST_LINK) {
            return Result.NOT_A_LINK;
        }
        URI uri;
        try {
            uri = new URI(link);
        } catch (URISyntaxException problem) {
            return Result.NOT_A_LINK;
        }
        if (uri.getScheme() == null) {
            return Result.NOT_A_LINK;
        }
        if (!uri.getScheme().equalsIgnoreCase("https")) {
            return Result.NOT_HTTPS;
        }
        // "https://archive.org@example.com" really goes to example.com, so refuse it.
        if (uri.getHost() == null || uri.getRawUserInfo() != null) {
            return Result.NOT_A_LINK;
        }
        if (uri.getPort() != -1 && uri.getPort() != 443) {
            return Result.SOURCE_NOT_ALLOWED;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        for (String entry : allowedHosts) {
            String allowed = entry.strip().toLowerCase(Locale.ROOT);
            if (!allowed.isEmpty() && (host.equals(allowed) || host.endsWith("." + allowed))) {
                return Result.SUPPORTED;
            }
        }
        return Result.SOURCE_NOT_ALLOWED;
    }
}
