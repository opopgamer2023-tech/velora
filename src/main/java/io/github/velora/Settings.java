package io.github.velora;

import io.github.velora.library.MusicLibrary;
import io.github.velora.playback.PlaybackMode;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.configuration.file.FileConfiguration;

/** A checked copy of config.yml. It is replaced as a whole on /music reload. */
public record Settings(
        String prefix,
        String menuTitle,
        boolean fillEmptySlots,
        boolean clickSounds,
        PlaybackMode defaultMode,
        boolean sharedControlRequiresPermission,
        List<String> allowedHosts,
        MusicLibrary library) {

    // Getters without a fallback use the defaults inside the JAR, so an older
    // config.yml that lacks a new setting keeps working.
    static Settings from(FileConfiguration config, Consumer<String> warn) {
        String modeText = Objects.requireNonNullElse(
                config.getString("playback.default-mode"), "personal");
        PlaybackMode mode = PlaybackMode.PERSONAL;
        if (modeText.equalsIgnoreCase(PlaybackMode.SHARED.label())) {
            mode = PlaybackMode.SHARED;
        } else if (!modeText.equalsIgnoreCase(PlaybackMode.PERSONAL.label())) {
            warn.accept("playback.default-mode must be personal or shared. Using personal.");
        }
        if (config.isSet("library.tracks") && !config.isList("library.tracks")) {
            warn.accept("library.tracks must be a list. No songs were loaded.");
        }
        return new Settings(
                Objects.requireNonNullElse(config.getString("messages.prefix"), "[VELORA] "),
                Objects.requireNonNullElse(config.getString("gui.title"), "VELORA"),
                config.getBoolean("gui.fill-empty-slots"),
                config.getBoolean("gui.click-sounds"),
                mode,
                config.getBoolean("permissions.shared-control-requires-permission"),
                List.copyOf(config.getStringList("links.allowed-hosts")),
                MusicLibrary.load(config.getMapList("library.tracks"), warn));
    }
}
