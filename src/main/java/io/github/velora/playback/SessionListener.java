package io.github.velora.playback;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/** Cleans up when a player disconnects. */
public final class SessionListener implements Listener {

    private final PlaybackManager playback;

    public SessionListener(PlaybackManager playback) {
        this.playback = playback;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        playback.forget(event.getPlayer().getUniqueId());
    }
}
