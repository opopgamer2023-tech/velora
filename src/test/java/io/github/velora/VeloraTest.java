package io.github.velora;

import io.github.velora.gui.MusicMenu;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

/** Starts a fake Paper server with VELORA loaded, fresh for every test. */
abstract class VeloraTest {

    protected ServerMock server;
    protected VeloraPlugin plugin;

    @BeforeEach
    void startServer() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(VeloraPlugin.class);
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    protected PlayerMock addStaff() {
        PlayerMock player = server.addPlayer();
        player.setOp(true);
        return player;
    }

    /** Runs "/music <line>" the way Paper hands it to the plugin. */
    protected void run(CommandSender sender, String line) {
        String[] args = line.isEmpty() ? new String[0] : line.split(" ");
        new MusicCommand(plugin).execute(source(sender), args);
    }

    protected static CommandSourceStack source(CommandSender sender) {
        return (CommandSourceStack) Proxy.newProxyInstance(
                CommandSourceStack.class.getClassLoader(),
                new Class<?>[] {CommandSourceStack.class},
                (proxy, method, args) -> method.getName().equals("getSender") ? sender : null);
    }

    /** Every chat message received since the last call, one per line. */
    protected static String said(PlayerMock player) {
        return drain(player::nextComponentMessage);
    }

    protected static String drain(Supplier<Component> messages) {
        List<String> lines = new ArrayList<>();
        Component next;
        while ((next = messages.get()) != null) {
            lines.add(text(next));
        }
        return String.join("\n", lines);
    }

    protected static String text(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    protected static MusicMenu.Page page(PlayerMock player) {
        return MusicMenu.viewedBy(player).map(MusicMenu::page).orElse(null);
    }

    protected static ItemStack item(PlayerMock player, int slot) {
        return player.getOpenInventory().getTopInventory().getItem(slot);
    }

    protected static String itemName(PlayerMock player, int slot) {
        return text(item(player, slot).getItemMeta().displayName());
    }

    protected void writeConfig(String yaml) throws IOException {
        Files.writeString(plugin.getDataFolder().toPath().resolve("config.yml"), yaml);
    }

    protected static String songs(int count) {
        StringBuilder yaml = new StringBuilder("library:\n  tracks:\n");
        for (int i = 1; i <= count; i++) {
            yaml.append("    - id: song").append(i).append('\n')
                    .append("      title: \"Song ").append(i).append("\"\n");
        }
        return yaml.toString();
    }
}
