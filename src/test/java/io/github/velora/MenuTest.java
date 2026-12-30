package io.github.velora;

import static io.github.velora.gui.MusicMenu.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.velora.gui.MusicMenu.Page;
import io.github.velora.playback.PlaybackMode;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class MenuTest extends VeloraTest {

    private PlayerMock openMenu() {
        PlayerMock player = server.addPlayer();
        run(player, "");
        return player;
    }

    private InventoryClickEvent fire(PlayerMock player, int rawSlot, ClickType type) {
        InventoryClickEvent event = new InventoryClickEvent(player.getOpenInventory(),
                InventoryType.SlotType.CONTAINER, rawSlot, type, InventoryAction.PICKUP_ALL);
        server.getPluginManager().callEvent(event);
        return event;
    }

    /** A normal left click, then one server tick so the button can run. */
    private void click(PlayerMock player, int slot) {
        assertTrue(fire(player, slot, ClickType.LEFT).isCancelled());
        server.getScheduler().performOneTick();
    }

    @Test
    void theMainMenuHasEverySection() {
        PlayerMock player = openMenu();

        assertEquals("Now Playing", itemName(player, NOW_PLAYING_SLOT));
        assertEquals("Music Library", itemName(player, LIBRARY_SLOT));
        assertEquals("Search Songs", itemName(player, SEARCH_SLOT));
        assertEquals("Random Song", itemName(player, RANDOM_SLOT));
        assertEquals("Playlists", itemName(player, PLAYLISTS_SLOT));
        assertEquals("Personal Mode", itemName(player, PERSONAL_SLOT));
        assertEquals("Shared Mode", itemName(player, SHARED_SLOT));
        assertEquals("Pause (not available)", itemName(player, PAUSE_SLOT));
        assertEquals("Resume (not available)", itemName(player, RESUME_SLOT));
        assertEquals("Stop", itemName(player, STOP_SLOT));
        assertEquals("Next Song", itemName(player, NEXT_SLOT));
        assertEquals("Close", itemName(player, CLOSE_SLOT));
        assertEquals(Material.GRAY_STAINED_GLASS_PANE, item(player, 0).getType());
    }

    @Test
    void everyKindOfClickIsCancelled() {
        PlayerMock player = openMenu();

        for (ClickType type : List.of(ClickType.SHIFT_LEFT, ClickType.SHIFT_RIGHT,
                ClickType.DOUBLE_CLICK, ClickType.NUMBER_KEY, ClickType.DROP,
                ClickType.CONTROL_DROP, ClickType.MIDDLE, ClickType.SWAP_OFFHAND)) {
            assertTrue(fire(player, LIBRARY_SLOT, type).isCancelled(), type.name());
        }
        server.getScheduler().performOneTick();

        assertEquals(Page.MAIN, page(player));
    }

    @Test
    void clicksInThePlayersOwnInventoryAreCancelledToo() {
        PlayerMock player = openMenu();
        int ownSlot = player.getOpenInventory().getTopInventory().getSize() + 3;

        assertTrue(fire(player, ownSlot, ClickType.SHIFT_LEFT).isCancelled());
        assertTrue(fire(player, ownSlot, ClickType.LEFT).isCancelled());
    }

    @Test
    void draggingItemsIsCancelled() {
        PlayerMock player = openMenu();
        ItemStack stone = new ItemStack(Material.STONE);

        InventoryDragEvent event = new InventoryDragEvent(player.getOpenInventory(), null, stone,
                false, Map.of(0, stone));
        server.getPluginManager().callEvent(event);

        assertTrue(event.isCancelled());
    }

    @Test
    void otherInventoriesAreLeftAlone() {
        PlayerMock player = server.addPlayer();
        player.openInventory(Bukkit.createInventory(null, 27));

        assertFalse(fire(player, 0, ClickType.LEFT).isCancelled());
    }

    @Test
    void theLibraryButtonOpensTheSongsAndBackReturns() {
        PlayerMock player = openMenu();

        click(player, LIBRARY_SLOT);
        assertEquals(Page.LIBRARY, page(player));
        assertEquals("Test Song - Sunrise", itemName(player, 0));

        click(player, BACK_SLOT);
        assertEquals(Page.MAIN, page(player));
    }

    @Test
    void clickingASongSelectsIt() {
        PlayerMock player = openMenu();
        click(player, LIBRARY_SLOT);

        click(player, 1);

        assertEquals("test_moonlight",
                plugin.playback().selected(player.getUniqueId()).orElseThrow());
        assertTrue(said(player).contains("Selected \"Test Song - Moonlight\""));
    }

    @Test
    void theModeButtonsSwitchMode() {
        PlayerMock player = openMenu();

        click(player, SHARED_SLOT);
        assertEquals(PlaybackMode.SHARED, plugin.playback().mode(player.getUniqueId()));

        click(player, PERSONAL_SLOT);
        assertEquals(PlaybackMode.PERSONAL, plugin.playback().mode(player.getUniqueId()));
    }

    @Test
    void randomNextAndStopButtonsChangeTheSelection() {
        PlayerMock player = openMenu();

        click(player, RANDOM_SLOT);
        String first = plugin.playback().selected(player.getUniqueId()).orElseThrow();
        click(player, NEXT_SLOT);
        String second = plugin.playback().selected(player.getUniqueId()).orElseThrow();
        click(player, STOP_SLOT);

        assertFalse(first.equals(second));
        assertTrue(plugin.playback().selected(player.getUniqueId()).isEmpty());
    }

    @Test
    void pauseAndResumeButtonsOnlyExplain() {
        PlayerMock player = openMenu();

        click(player, PAUSE_SLOT);
        click(player, RESUME_SLOT);
        String replies = said(player);

        assertTrue(replies.contains("Pause is not available yet"));
        assertTrue(replies.contains("Resume is not available yet"));
    }

    @Test
    void theSearchButtonClosesTheMenuAndExplains() {
        PlayerMock player = openMenu();

        click(player, SEARCH_SLOT);

        assertNull(page(player));
        assertTrue(said(player).contains("/music search"));
    }

    @Test
    void thePlaylistsPageIsOnlyAPlaceholder() {
        PlayerMock player = openMenu();

        click(player, PLAYLISTS_SLOT);

        assertEquals(Page.PLAYLISTS, page(player));
        assertEquals("Playlists", itemName(player, PLAYLIST_INFO_SLOT));
        click(player, PLAYLIST_BACK_SLOT);
        assertEquals(Page.MAIN, page(player));
    }

    @Test
    void theCloseButtonCloses() {
        PlayerMock player = openMenu();

        click(player, CLOSE_SLOT);

        assertNull(page(player));
    }

    @Test
    void aLongLibraryHasPages() throws IOException {
        writeConfig(songs(60));
        assertTrue(plugin.reloadSettings());
        PlayerMock player = openMenu();
        click(player, LIBRARY_SLOT);
        assertEquals("Page 1 of 2", itemName(player, PAGE_INFO_SLOT));

        click(player, NEXT_PAGE_SLOT);
        assertEquals("Song 46", itemName(player, 0));

        click(player, PREVIOUS_PAGE_SLOT);
        assertEquals("Song 1", itemName(player, 0));
    }

    @Test
    void anEmptyLibraryIsExplained() throws IOException {
        writeConfig("library:\n  tracks: []\n");
        assertTrue(plugin.reloadSettings());
        PlayerMock player = openMenu();

        click(player, RANDOM_SLOT);
        assertTrue(said(player).contains("library is empty"));
        click(player, LIBRARY_SLOT);
        assertEquals("No songs here", itemName(player, EMPTY_LIST_SLOT));
    }

    @Test
    void aClickDoesNothingIfTheMenuClosedFirst() {
        PlayerMock player = openMenu();
        fire(player, RANDOM_SLOT, ClickType.LEFT);

        player.closeInventory();
        server.getScheduler().performOneTick();

        assertTrue(plugin.playback().selected(player.getUniqueId()).isEmpty());
    }

    @Test
    void losingPermissionClosesTheMenuOnTheNextClick() {
        PlayerMock player = openMenu();
        player.addAttachment(plugin, "velora.use", false);

        click(player, RANDOM_SLOT);

        assertNull(page(player));
        assertTrue(plugin.playback().selected(player.getUniqueId()).isEmpty());
    }
}
