package io.github.velora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.velora.gui.MusicMenu;
import io.github.velora.playback.PlaybackMode;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class PlaybackTest extends VeloraTest {

    private String selected(PlayerMock player) {
        return plugin.playback().selected(player.getUniqueId()).orElse("none");
    }

    private void select(PlayerMock player, String id) {
        plugin.music().select(player, plugin.settings().library().byId(id).orElseThrow());
    }

    @Test
    void personalChoicesAreSeparate() {
        PlayerMock first = server.addPlayer();
        PlayerMock second = server.addPlayer();

        select(first, "test_sunrise");
        select(second, "test_ocean");

        assertEquals("test_sunrise", selected(first));
        assertEquals("test_ocean", selected(second));
    }

    @Test
    void theSharedChoiceIsForEveryoneInSharedMode() {
        PlayerMock first = server.addPlayer();
        PlayerMock second = server.addPlayer();
        PlayerMock loner = server.addPlayer();
        select(first, "test_sunrise");
        run(first, "shared");
        run(second, "shared");
        said(loner);

        select(second, "test_forest");

        assertEquals("test_forest", selected(first));
        assertEquals("none", selected(loner));
        assertTrue(said(first).contains("for shared mode"));
        assertEquals("", said(loner));

        run(first, "personal");
        assertEquals("test_sunrise", selected(first));
    }

    @Test
    void aSharedChangeRefreshesOtherOpenMenus() {
        PlayerMock watcher = server.addPlayer();
        PlayerMock chooser = server.addPlayer();
        run(watcher, "shared");
        run(chooser, "shared");
        run(watcher, "");

        select(chooser, "test_ocean");

        String lore = item(watcher, MusicMenu.NOW_PLAYING_SLOT).getItemMeta().lore().stream()
                .map(VeloraTest::text)
                .reduce("", (all, line) -> all + line + "\n");
        assertTrue(lore.contains("Selected: Test Song - Ocean Waves"), lore);
    }

    @Test
    void staffOnlySharedControlBlocksOrdinaryPlayers() throws IOException {
        writeConfig("permissions:\n  shared-control-requires-permission: true\n");
        assertTrue(plugin.reloadSettings());
        PlayerMock player = server.addPlayer();
        PlayerMock staff = addStaff();
        run(player, "shared");
        run(staff, "shared");

        run(staff, "next");
        String chosen = selected(staff);
        said(player);
        run(player, "next");
        run(player, "stop");

        assertEquals(chosen, selected(player));
        assertTrue(said(player).contains("Only staff"));
    }

    @Test
    void leavingForgetsThePlayerButKeepsTheSharedSong() {
        PlayerMock leaver = server.addPlayer();
        PlayerMock stayer = server.addPlayer();
        UUID id = leaver.getUniqueId();
        select(leaver, "test_sunrise");
        run(leaver, "shared");
        run(stayer, "shared");
        select(leaver, "test_ocean");

        leaver.disconnect();

        assertEquals(PlaybackMode.PERSONAL, plugin.playback().mode(id));
        assertTrue(plugin.playback().selected(id).isEmpty());
        assertEquals("test_ocean", selected(stayer));

        leaver.reconnect();
        run(leaver, "shared");
        assertEquals("test_ocean", selected(leaver));
    }

    @Test
    void theDefaultModeComesFromTheConfig() throws IOException {
        writeConfig("playback:\n  default-mode: shared\n");
        assertTrue(plugin.reloadSettings());

        PlayerMock player = server.addPlayer();

        assertEquals(PlaybackMode.SHARED, plugin.playback().mode(player.getUniqueId()));
    }

    @Test
    void reloadingDropsSongsThatWereRemoved() throws IOException {
        PlayerMock player = server.addPlayer();
        select(player, "test_sunrise");

        writeConfig(songs(2));
        assertTrue(plugin.reloadSettings());

        assertEquals("none", selected(player));
    }
}
