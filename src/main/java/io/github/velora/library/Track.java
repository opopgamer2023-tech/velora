package io.github.velora.library;

/** One song in the library. It holds only information: there is no audio yet. */
public record Track(String id, String title, String artist, String licence) {
}
