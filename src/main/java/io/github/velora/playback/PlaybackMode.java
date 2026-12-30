package io.github.velora.playback;

/** Who a song choice applies to. */
public enum PlaybackMode {
    PERSONAL("personal"),
    SHARED("shared");

    private final String label;

    PlaybackMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
