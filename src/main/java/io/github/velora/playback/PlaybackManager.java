package io.github.velora.playback;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Remembers each player's mode and song choice until they leave.
 * Only used from the server's main thread.
 */
public final class PlaybackManager {

    /** One listening session. Audio playback state will be added here later. */
    private static final class Session {
        private String trackId;
    }

    private final Map<UUID, PlaybackMode> modes = new HashMap<>();
    private final Map<UUID, Session> personalSessions = new HashMap<>();
    private final Session sharedSession = new Session();
    private PlaybackMode defaultMode = PlaybackMode.PERSONAL;

    public void setDefaultMode(PlaybackMode mode) {
        defaultMode = mode;
    }

    public PlaybackMode mode(UUID player) {
        return modes.getOrDefault(player, defaultMode);
    }

    public void setMode(UUID player, PlaybackMode mode) {
        modes.put(player, mode);
    }

    public Optional<String> selected(UUID player) {
        Session session = mode(player) == PlaybackMode.SHARED
                ? sharedSession
                : personalSessions.get(player);
        return session == null ? Optional.empty() : Optional.ofNullable(session.trackId);
    }

    public void select(UUID player, String trackId) {
        session(player).trackId = trackId;
    }

    public void clear(UUID player) {
        session(player).trackId = null;
    }

    /** Called when a player leaves. The shared song stays for everyone else. */
    public void forget(UUID player) {
        modes.remove(player);
        personalSessions.remove(player);
    }

    /** Called after a reload, so nobody keeps a song that was removed. */
    public void dropSongsNotIn(Set<String> ids) {
        if (sharedSession.trackId != null && !ids.contains(sharedSession.trackId)) {
            sharedSession.trackId = null;
        }
        personalSessions.values().forEach(session -> {
            if (session.trackId != null && !ids.contains(session.trackId)) {
                session.trackId = null;
            }
        });
    }

    private Session session(UUID player) {
        return mode(player) == PlaybackMode.SHARED
                ? sharedSession
                : personalSessions.computeIfAbsent(player, id -> new Session());
    }
}
