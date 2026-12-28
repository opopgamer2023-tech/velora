package io.github.velora;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

/** Handles /music. */
final class MusicCommand implements BasicCommand {

    private static final String USE_PERMISSION = "velora.use";
    private static final String ADMIN_PERMISSION = "velora.admin";

    /** Features from the plan that do not work yet. We say so instead of pretending. */
    private static final List<String> PLANNED = List.of(
            "search", "add", "random", "next", "pause", "play",
            "stop", "personal", "shared", "playlist");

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
        String option = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);

        switch (option) {
            case "help" -> showHelp(sender);
            case "version" -> send(sender,
                    "Version " + plugin.getPluginMeta().getVersion() + " (early preview)");
            case "reload" -> reload(sender);
            default -> {
                if (PLANNED.contains(option)) {
                    send(sender, "/music " + option + " is planned but not built yet.");
                } else {
                    send(sender, "Unknown option. Type /music help");
                }
            }
        }
    }

    /** Tab completion: the suggestions shown while typing. */
    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) {
            return List.of();
        }
        String typed = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        boolean admin = source.getSender().hasPermission(ADMIN_PERMISSION);
        return List.of("help", "version", "reload").stream()
                .filter(option -> admin || !option.equals("reload"))
                .filter(option -> option.startsWith(typed))
                .toList();
    }

    private void showHelp(CommandSender sender) {
        send(sender, "Let your world have a soundtrack.");
        send(sender, "/music help - show this list");
        send(sender, "/music version - show the installed version");
        if (sender.hasPermission(ADMIN_PERMISSION)) {
            send(sender, "/music reload - reload the config");
        }
        send(sender, "Music playback is not built yet.");
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            send(sender, "You do not have permission to do that.");
            return;
        }
        plugin.reloadConfig();
        send(sender, "Config reloaded.");
    }

    private void send(CommandSender sender, String message) {
        String prefix = plugin.getConfig().getString("messages.prefix", "[VELORA] ");
        sender.sendMessage(Component.text(prefix, NamedTextColor.LIGHT_PURPLE)
                .append(Component.text(message, NamedTextColor.WHITE)));
    }
}
