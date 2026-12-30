package io.github.velora;

import io.github.velora.gui.MusicMenu;
import io.github.velora.library.Track;
import io.github.velora.playback.PlaybackMode;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * What VELORA can do. Commands and menu buttons both come through here,
 * so they follow the same rules and permission checks.
 */
public final class MusicService {

    static final String SEARCH_PERMISSION = "velora.search";
    static final String MANAGE_PERMISSION = "velora.manage";
    static final String RELOAD_PERMISSION = "velora.reload";
    static final String SHARED_CONTROL_PERMISSION = "velora.shared.control";

    private static final String NO_PERMISSION = "You do not have permission to do that.";
    private static final String NO_AUDIO = "No audio yet.";
    private static final int LONGEST_SEARCH = 30;

    private final VeloraPlugin plugin;
    private final Random random = new Random();

    MusicService(VeloraPlugin plugin) {
        this.plugin = plugin;
    }

    void send(CommandSender to, String message) {
        to.sendMessage(line(message));
    }

    private Component line(String message) {
        return Component.text(plugin.settings().prefix(), NamedTextColor.LIGHT_PURPLE)
                .append(Component.text(message, NamedTextColor.WHITE));
    }

    public Optional<Track> selectedSong(UUID player) {
        return plugin.playback().selected(player).flatMap(plugin.settings().library()::byId);
    }

    public void explainSearch(Player player) {
        if (!player.hasPermission(SEARCH_PERMISSION)) {
            send(player, NO_PERMISSION);
            return;
        }
        player.closeInventory();
        player.sendMessage(line("Click here, then type a song name: /music search ")
                .clickEvent(ClickEvent.suggestCommand("/music search ")));
    }

    void search(CommandSender sender, String query) {
        if (!sender.hasPermission(SEARCH_PERMISSION)) {
            send(sender, NO_PERMISSION);
            return;
        }
        String wanted = query.strip();
        if (wanted.isEmpty()) {
            send(sender, "Usage: /music search <song name>");
            return;
        }
        if (wanted.length() > LONGEST_SEARCH) {
            wanted = wanted.substring(0, LONGEST_SEARCH);
        }
        List<Track> found = plugin.settings().library().search(wanted);
        if (found.isEmpty()) {
            send(sender, "No songs match \"" + wanted + "\".");
            return;
        }
        send(sender, "Songs found for \"" + wanted + "\": " + found.size());
        if (sender instanceof Player player) {
            MusicMenu.openSearch(plugin, player, wanted);
        } else {
            found.stream().limit(10)
                    .forEach(song -> send(sender, "- " + song.title() + " (" + song.artist() + ")"));
        }
    }

    public void select(Player player, Track song) {
        if (mayChangeSong(player)) {
            apply(player, song);
        }
    }

    public void random(Player player) {
        if (!mayChangeSong(player)) {
            return;
        }
        String current = plugin.playback().selected(player.getUniqueId()).orElse("");
        plugin.settings().library().random(random, current).ifPresentOrElse(
                song -> apply(player, song),
                () -> send(player, "The music library is empty."));
    }

    public void next(Player player) {
        if (!mayChangeSong(player)) {
            return;
        }
        String current = plugin.playback().selected(player.getUniqueId()).orElse("");
        plugin.settings().library().next(current).ifPresentOrElse(
                song -> apply(player, song),
                () -> send(player, "The music library is empty."));
    }

    public void stop(Player player) {
        if (!mayChangeSong(player)) {
            return;
        }
        UUID id = player.getUniqueId();
        if (plugin.playback().selected(id).isEmpty()) {
            send(player, "No song is selected, and nothing is playing.");
            return;
        }
        plugin.playback().clear(id);
        if (plugin.playback().mode(id) == PlaybackMode.SHARED) {
            for (Player listener : sharedListeners()) {
                send(listener, player.getName() + " cleared the shared song.");
                MusicMenu.viewedBy(listener).ifPresent(MusicMenu::render);
            }
        } else {
            send(player, "Cleared your selected song.");
            MusicMenu.viewedBy(player).ifPresent(MusicMenu::render);
        }
    }

    public void setMode(Player player, PlaybackMode mode) {
        UUID id = player.getUniqueId();
        plugin.playback().setMode(id, mode);
        String song = selectedSong(id)
                .map(track -> "Selected: " + track.title())
                .orElse("No song selected.");
        send(player, "You are now in " + mode.label() + " mode. " + song);
        MusicMenu.viewedBy(player).ifPresent(MusicMenu::render);
    }

    public void playbackNotAvailable(CommandSender sender, String action) {
        send(sender, action + " is not available yet. Audio playback arrives in Milestone 4.");
    }

    void addLink(CommandSender sender, String link) {
        if (!sender.hasPermission(MANAGE_PERMISSION)) {
            send(sender, NO_PERMISSION);
            return;
        }
        if (link.isEmpty()) {
            send(sender, "Usage: /music add <link>");
            return;
        }
        List<String> hosts = plugin.settings().allowedHosts();
        switch (LinkValidator.check(link, hosts)) {
            case NOT_A_LINK -> send(sender, "That is not a valid link.");
            case NOT_HTTPS -> send(sender, "Only secure https:// links are accepted.");
            case SOURCE_NOT_ALLOWED -> send(sender,
                    "That website is not a supported source. Supported: " + String.join(", ", hosts));
            case SUPPORTED -> send(sender,
                    "That website is supported, but adding songs is not available yet. "
                            + "Nothing was saved or downloaded.");
        }
    }

    void reload(CommandSender sender) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            send(sender, NO_PERMISSION);
            return;
        }
        if (plugin.reloadSettings()) {
            send(sender, "Config reloaded.");
        } else {
            send(sender, "config.yml has a mistake, so the old settings are still in use. "
                    + "Check the server console.");
        }
    }

    private boolean mayChangeSong(Player player) {
        boolean restricted = plugin.playback().mode(player.getUniqueId()) == PlaybackMode.SHARED
                && plugin.settings().sharedControlRequiresPermission()
                && !player.hasPermission(SHARED_CONTROL_PERMISSION);
        if (restricted) {
            send(player, "Only staff can change the shared song on this server.");
        }
        return !restricted;
    }

    private void apply(Player player, Track song) {
        UUID id = player.getUniqueId();
        plugin.playback().select(id, song.id());
        Component actionBar = Component.text("Selected: " + song.title() + " (no audio yet)",
                NamedTextColor.AQUA);
        if (plugin.playback().mode(id) == PlaybackMode.SHARED) {
            for (Player listener : sharedListeners()) {
                send(listener, player.getName() + " selected \"" + song.title()
                        + "\" for shared mode. " + NO_AUDIO);
                listener.sendActionBar(actionBar);
                MusicMenu.viewedBy(listener).ifPresent(MusicMenu::render);
            }
        } else {
            send(player, "Selected \"" + song.title() + "\". " + NO_AUDIO);
            player.sendActionBar(actionBar);
            MusicMenu.viewedBy(player).ifPresent(MusicMenu::render);
        }
    }

    private List<Player> sharedListeners() {
        return plugin.getServer().getOnlinePlayers().stream()
                .filter(player -> plugin.playback().mode(player.getUniqueId()) == PlaybackMode.SHARED)
                .map(Player.class::cast)
                .toList();
    }
}
