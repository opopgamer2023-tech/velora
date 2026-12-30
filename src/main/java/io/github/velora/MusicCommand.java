package io.github.velora;

import io.github.velora.gui.MusicMenu;
import io.github.velora.playback.PlaybackMode;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Handles /music. */
final class MusicCommand implements BasicCommand {

    private static final String USE_PERMISSION = "velora.use";

    /** Options that take no extra words. */
    private static final Set<String> NO_ARGUMENTS = Set.of(
            "help", "version", "reload", "random", "next", "stop",
            "personal", "shared", "pause", "play");

    private final VeloraPlugin plugin;

    MusicCommand(VeloraPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String permission() {
        return USE_PERMISSION;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        MusicService music = plugin.music();
        if (args.length == 0) {
            if (sender instanceof Player player) {
                MusicMenu.openMain(plugin, player);
            } else {
                showHelp(sender);
            }
            return;
        }

        String option = args[0].toLowerCase(Locale.ROOT);
        String rest = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).strip();
        if (NO_ARGUMENTS.contains(option) && !rest.isEmpty()) {
            music.send(sender, "Too many words. Usage: /music " + option);
            return;
        }

        switch (option) {
            case "help" -> showHelp(sender);
            case "version" -> music.send(sender,
                    "Version " + plugin.getPluginMeta().getVersion() + " (early preview)");
            case "reload" -> music.reload(sender);
            case "search" -> music.search(sender, rest);
            case "add" -> music.addLink(sender, rest);
            case "random" -> forPlayer(sender, music::random);
            case "next" -> forPlayer(sender, music::next);
            case "stop" -> forPlayer(sender, music::stop);
            case "personal" -> forPlayer(sender,
                    player -> music.setMode(player, PlaybackMode.PERSONAL));
            case "shared" -> forPlayer(sender,
                    player -> music.setMode(player, PlaybackMode.SHARED));
            case "pause" -> music.playbackNotAvailable(sender, "Pause");
            case "play" -> music.playbackNotAvailable(sender, "Play");
            case "playlist" -> music.send(sender,
                    "Playlists are planned for Milestone 3. Nothing can be saved yet.");
            default -> music.send(sender, "Unknown option. Type /music help");
        }
    }

    /** Tab completion: the suggestions shown while typing. */
    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) {
            return List.of();
        }
        String typed = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        CommandSender sender = source.getSender();
        List<String> options = new ArrayList<>(List.of("help", "version", "random", "next",
                "play", "pause", "stop", "personal", "shared", "playlist"));
        if (sender.hasPermission(MusicService.SEARCH_PERMISSION)) {
            options.add("search");
        }
        if (sender.hasPermission(MusicService.MANAGE_PERMISSION)) {
            options.add("add");
        }
        if (sender.hasPermission(MusicService.RELOAD_PERMISSION)) {
            options.add("reload");
        }
        return options.stream().filter(option -> option.startsWith(typed)).toList();
    }

    private void forPlayer(CommandSender sender, Consumer<Player> action) {
        if (sender instanceof Player player) {
            action.accept(player);
        } else {
            plugin.music().send(sender, "That only works for players in the game.");
        }
    }

    private void showHelp(CommandSender sender) {
        List<String> lines = new ArrayList<>();
        lines.add("Let your world have a soundtrack.");
        lines.add("/music - open the music menu");
        lines.add("/music help - show this list");
        if (sender.hasPermission(MusicService.SEARCH_PERMISSION)) {
            lines.add("/music search <song> - find a song");
        }
        lines.add("/music random - select a random song");
        lines.add("/music next - select the next song");
        lines.add("/music stop - clear the selected song");
        lines.add("/music personal - your own song choice");
        lines.add("/music shared - use the shared song choice");
        lines.add("/music version - show the installed version");
        if (sender.hasPermission(MusicService.MANAGE_PERMISSION)) {
            lines.add("/music add <link> - check a music link");
        }
        if (sender.hasPermission(MusicService.RELOAD_PERMISSION)) {
            lines.add("/music reload - reload the config");
        }
        lines.add("Audio is not built yet. Play and pause arrive in Milestone 4.");
        lines.forEach(line -> plugin.music().send(sender, line));
    }
}
