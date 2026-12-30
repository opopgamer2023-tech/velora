package io.github.velora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.velora.playback.PlaybackMode;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class ConfigTest extends VeloraTest {

    @Test
    void theDefaultsLoad() {
        Settings settings = plugin.settings();

        assertEquals("[VELORA] ", settings.prefix());
        assertEquals("VELORA", settings.menuTitle());
        assertTrue(settings.fillEmptySlots());
        assertEquals(PlaybackMode.PERSONAL, settings.defaultMode());
        assertEquals(List.of("archive.org"), settings.allowedHosts());
        assertEquals(4, settings.library().all().size());
    }

    @Test
    void reloadAppliesChanges() throws IOException {
        PlayerMock staff = addStaff();
        writeConfig("messages:\n  prefix: \"[NEW] \"\n");

        run(staff, "reload");

        assertTrue(said(staff).contains("[NEW] Config reloaded."));
    }

    @Test
    void aConfigFromMilestone1StillGetsTheNewDefaults() throws IOException {
        writeConfig("messages:\n  prefix: \"[OLD] \"\n");

        assertTrue(plugin.reloadSettings());

        assertEquals("[OLD] ", plugin.settings().prefix());
        assertEquals(4, plugin.settings().library().all().size());
        assertTrue(plugin.settings().clickSounds());
    }

    @Test
    void aBrokenFileKeepsTheOldSettings() throws IOException {
        PlayerMock staff = addStaff();
        writeConfig("messages:\n  prefix: \"[NEW] \"\n");
        assertTrue(plugin.reloadSettings());
        writeConfig("messages: [this is broken\n");

        run(staff, "reload");

        assertTrue(said(staff).contains("old settings are still in use"));
        assertEquals("[NEW] ", plugin.settings().prefix());
    }

    @Test
    void aWrongDefaultModeFallsBackToPersonal() throws IOException {
        writeConfig("playback:\n  default-mode: loud\n");

        assertTrue(plugin.reloadSettings());

        assertEquals(PlaybackMode.PERSONAL, plugin.settings().defaultMode());
    }

    @Test
    void badSongEntriesAreSkipped() throws IOException {
        writeConfig("""
                library:
                  tracks:
                    - id: good
                      title: "Good"
                    - id: good
                      title: "Same id again"
                    - id: "has space"
                      title: "Bad id"
                    - id: no_title
                    - just text
                """);

        assertTrue(plugin.reloadSettings());

        assertEquals(1, plugin.settings().library().all().size());
    }

    @Test
    void aDeletedConfigIsCreatedAgain() throws IOException {
        Files.delete(plugin.getDataFolder().toPath().resolve("config.yml"));

        assertTrue(plugin.reloadSettings());

        assertTrue(Files.exists(plugin.getDataFolder().toPath().resolve("config.yml")));
    }

    @Test
    void reloadingClosesOpenMenus() {
        PlayerMock player = server.addPlayer();
        run(player, "");

        assertTrue(plugin.reloadSettings());

        assertNull(page(player));
    }
}
