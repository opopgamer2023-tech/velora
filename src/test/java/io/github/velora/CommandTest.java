package io.github.velora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.velora.gui.MusicMenu;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class CommandTest extends VeloraTest {

    @Test
    void noWordsOpensTheMenu() {
        PlayerMock player = server.addPlayer();

        run(player, "");

        assertEquals(MusicMenu.Page.MAIN, page(player));
    }

    @Test
    void helpHidesStaffCommandsFromOrdinaryPlayers() {
        PlayerMock player = server.addPlayer();

        run(player, "help");
        String help = said(player);

        assertTrue(help.contains("/music search"));
        assertFalse(help.contains("/music reload"));
        assertFalse(help.contains("/music add"));
    }

    @Test
    void helpShowsStaffCommandsToOperators() {
        PlayerMock staff = addStaff();

        run(staff, "help");
        String help = said(staff);

        assertTrue(help.contains("/music reload"));
        assertTrue(help.contains("/music add"));
    }

    @Test
    void versionShowsTheInstalledVersion() {
        PlayerMock player = server.addPlayer();

        run(player, "version");

        assertTrue(said(player).contains("Version " + plugin.getPluginMeta().getVersion()));
    }

    @Test
    void unknownOptionIsExplained() {
        PlayerMock player = server.addPlayer();

        run(player, "dance");

        assertTrue(said(player).contains("Unknown option. Type /music help"));
    }

    @Test
    void extraWordsShowUsageAndChangeNothing() {
        PlayerMock player = server.addPlayer();
        run(player, "next");
        said(player);

        run(player, "stop now");

        assertTrue(said(player).contains("Usage: /music stop"));
        assertTrue(plugin.music().selectedSong(player.getUniqueId()).isPresent());
    }

    @Test
    void searchNeedsAWord() {
        PlayerMock player = server.addPlayer();

        run(player, "search");

        assertTrue(said(player).contains("Usage: /music search"));
    }

    @Test
    void searchOpensTheResultsIgnoringCapitals() {
        PlayerMock player = server.addPlayer();

        run(player, "search OCEAN waves");

        assertEquals(MusicMenu.Page.SEARCH, page(player));
        assertEquals("Test Song - Ocean Waves", itemName(player, 0));
        assertEquals(" ", itemName(player, 1));
    }

    @Test
    void searchWithNoMatchSaysSoWithoutOpeningAMenu() {
        PlayerMock player = server.addPlayer();

        run(player, "search zzz");

        assertTrue(said(player).contains("No songs match"));
        assertNull(page(player));
    }

    @Test
    void searchCanBeForbidden() {
        PlayerMock player = server.addPlayer();
        player.addAttachment(plugin, "velora.search", false);

        run(player, "search ocean");

        assertTrue(said(player).contains("You do not have permission"));
        assertNull(page(player));
    }

    @Test
    void pauseAndPlaySayTheyAreNotAvailable() {
        PlayerMock player = server.addPlayer();

        run(player, "pause");
        run(player, "play");
        String replies = said(player);

        assertTrue(replies.contains("Pause is not available yet"));
        assertTrue(replies.contains("Play is not available yet"));
    }

    @Test
    void playlistCommandsArePlanned() {
        PlayerMock player = server.addPlayer();

        run(player, "playlist create chill");

        assertTrue(said(player).contains("planned for Milestone 3"));
    }

    @Test
    void ordinaryPlayersCannotReload() throws IOException {
        PlayerMock player = server.addPlayer();
        writeConfig("messages:\n  prefix: \"[CHANGED] \"\n");

        run(player, "reload");

        assertTrue(said(player).contains("You do not have permission"));
        assertEquals("[VELORA] ", plugin.settings().prefix());
    }

    @Test
    void ordinaryPlayersCannotAddLinks() {
        PlayerMock player = server.addPlayer();

        run(player, "add https://archive.org/details/example");

        assertTrue(said(player).contains("You do not have permission"));
    }

    @Test
    void addExplainsBadLinks() {
        PlayerMock staff = addStaff();

        run(staff, "add");
        assertTrue(said(staff).contains("Usage: /music add"));
        run(staff, "add hello");
        assertTrue(said(staff).contains("not a valid link"));
        run(staff, "add http://archive.org/details/x");
        assertTrue(said(staff).contains("https://"));
        run(staff, "add https://example.com/song.mp3");
        assertTrue(said(staff).contains("not a supported source"));
    }

    @Test
    void addWithASupportedLinkSavesNothing() {
        PlayerMock staff = addStaff();
        int before = plugin.settings().library().all().size();

        run(staff, "add https://archive.org/details/example");

        assertTrue(said(staff).contains("Nothing was saved or downloaded"));
        assertEquals(before, plugin.settings().library().all().size());
    }

    @Test
    void suggestionsFollowPermissions() {
        MusicCommand command = new MusicCommand(plugin);

        Collection<String> ordinary = command.suggest(source(server.addPlayer()), new String[0]);
        Collection<String> staff = command.suggest(source(addStaff()), new String[0]);

        assertTrue(ordinary.contains("search"));
        assertFalse(ordinary.contains("reload"));
        assertFalse(ordinary.contains("add"));
        assertTrue(staff.containsAll(List.of("reload", "add")));
        assertEquals(List.of("random"),
                command.suggest(source(server.addPlayer()), new String[] {"ra"}));
    }

    @Test
    void theConsoleIsToldWhichOptionsNeedAPlayer() {
        var console = server.getConsoleSender();

        run(console, "random");

        assertTrue(drain(console::nextComponentMessage).contains("only works for players"));
    }

    @Test
    void theConsoleCanSearch() {
        var console = server.getConsoleSender();

        run(console, "search forest");

        assertTrue(drain(console::nextComponentMessage).contains("Test Song - Forest Walk"));
    }
}
