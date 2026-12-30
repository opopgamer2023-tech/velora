package io.github.velora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.papermc.paper.command.brigadier.Commands;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class PluginTest extends VeloraTest {

    @Test
    void enablesWithARealVersionNumber() {
        assertTrue(plugin.isEnabled());
        assertTrue(plugin.getPluginMeta().getVersion().matches("\\d+\\.\\d+\\.\\d+"));
    }

    @Test
    void registersTheMusicCommand() {
        List<Object[]> registrations = new ArrayList<>();
        Commands commands = (Commands) Proxy.newProxyInstance(
                Commands.class.getClassLoader(), new Class<?>[] {Commands.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("register")) {
                        registrations.add(args);
                    }
                    return null;
                });

        plugin.registerCommands(commands);

        assertEquals(1, registrations.size());
        assertEquals("music", registrations.getFirst()[0]);
        assertInstanceOf(MusicCommand.class, registrations.getFirst()[3]);
    }

    @Test
    void aTypedCommandReachesVelora() {
        PlayerMock player = server.addPlayer();

        player.performCommand("music version");

        assertTrue(said(player).contains("Version "));
    }

    @Test
    void staffPermissionsAreOnlyForOperators() {
        PlayerMock player = server.addPlayer();
        PlayerMock staff = addStaff();

        assertTrue(player.hasPermission("velora.use"));
        assertTrue(player.hasPermission("velora.search"));
        for (String permission : List.of("velora.admin", "velora.manage", "velora.reload",
                "velora.shared.control")) {
            assertFalse(player.hasPermission(permission), permission);
            assertTrue(staff.hasPermission(permission), permission);
        }
    }

    @Test
    void theMilestone1AdminPermissionStillAllowsReload() {
        PlayerMock player = server.addPlayer();
        player.addAttachment(plugin, "velora.admin", true);

        run(player, "reload");

        assertTrue(said(player).contains("Config reloaded."));
    }

    @Test
    void shuttingDownClosesOpenMenus() {
        PlayerMock player = server.addPlayer();
        run(player, "");

        server.getPluginManager().disablePlugin(plugin);

        assertNull(page(player));
    }
}
