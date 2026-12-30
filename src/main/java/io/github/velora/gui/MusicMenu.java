package io.github.velora.gui;

import io.github.velora.VeloraPlugin;
import io.github.velora.library.MusicLibrary;
import io.github.velora.library.Track;
import io.github.velora.playback.PlaybackMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** One open VELORA menu. Each player gets their own copy. */
public final class MusicMenu implements InventoryHolder {

    public enum Page { MAIN, LIBRARY, SEARCH, PLAYLISTS }

    // Main menu slots (0 is top left, 9 slots per row).
    public static final int NOW_PLAYING_SLOT = 4;
    public static final int LIBRARY_SLOT = 10;
    public static final int SEARCH_SLOT = 12;
    public static final int RANDOM_SLOT = 14;
    public static final int PLAYLISTS_SLOT = 16;
    public static final int PERSONAL_SLOT = 21;
    public static final int SHARED_SLOT = 23;
    public static final int PAUSE_SLOT = 29;
    public static final int RESUME_SLOT = 30;
    public static final int STOP_SLOT = 32;
    public static final int NEXT_SLOT = 33;
    public static final int CLOSE_SLOT = 40;

    // Song list slots.
    public static final int SONGS_PER_PAGE = 45;
    public static final int BACK_SLOT = 45;
    public static final int PREVIOUS_PAGE_SLOT = 48;
    public static final int PAGE_INFO_SLOT = 49;
    public static final int NEXT_PAGE_SLOT = 50;
    public static final int LIST_CLOSE_SLOT = 53;
    public static final int EMPTY_LIST_SLOT = 22;

    // Playlists page slots.
    public static final int PLAYLIST_INFO_SLOT = 13;
    public static final int PLAYLIST_BACK_SLOT = 18;
    public static final int PLAYLIST_CLOSE_SLOT = 26;

    private final VeloraPlugin plugin;
    private final UUID viewer;
    private final Page page;
    private final String query;
    private final Inventory inventory;
    private final Map<Integer, Consumer<Player>> buttons = new HashMap<>();
    private int pageNumber;

    private MusicMenu(VeloraPlugin plugin, Player viewer, Page page, String query) {
        this.plugin = plugin;
        this.viewer = viewer.getUniqueId();
        this.page = page;
        this.query = query;
        this.inventory = Bukkit.createInventory(this, size(page), Component.text(title()));
        render();
    }

    public static void openMain(VeloraPlugin plugin, Player player) {
        open(plugin, player, Page.MAIN, "");
    }

    public static void openLibrary(VeloraPlugin plugin, Player player) {
        open(plugin, player, Page.LIBRARY, "");
    }

    public static void openSearch(VeloraPlugin plugin, Player player, String query) {
        open(plugin, player, Page.SEARCH, query);
    }

    public static void openPlaylists(VeloraPlugin plugin, Player player) {
        open(plugin, player, Page.PLAYLISTS, "");
    }

    private static void open(VeloraPlugin plugin, Player player, Page page, String query) {
        player.openInventory(new MusicMenu(plugin, player, page, query).inventory);
    }

    /** The VELORA menu this player is looking at, if any. */
    public static Optional<MusicMenu> viewedBy(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top != null && top.getHolder(false) instanceof MusicMenu menu) {
            return Optional.of(menu);
        }
        return Optional.empty();
    }

    /** Used before a reload or shutdown, so menu items can never be taken. */
    public static void closeAll(VeloraPlugin plugin) {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (viewedBy(player).isPresent()) {
                player.closeInventory();
            }
        }
    }

    public Page page() {
        return page;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    boolean hasButton(int slot) {
        return buttons.containsKey(slot);
    }

    void press(Player player, int slot) {
        Consumer<Player> action = buttons.get(slot);
        if (action != null) {
            action.accept(player);
        }
    }

    /** Fills the menu from the current state. Safe to call again to refresh it. */
    public void render() {
        inventory.clear();
        buttons.clear();
        switch (page) {
            case MAIN -> renderMain();
            case LIBRARY, SEARCH -> renderSongs();
            case PLAYLISTS -> renderPlaylists();
        }
        if (plugin.settings().fillEmptySlots()) {
            ItemStack filler = icon(Material.GRAY_STAINED_GLASS_PANE, " ", NamedTextColor.GRAY, false);
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                if (inventory.getItem(slot) == null) {
                    inventory.setItem(slot, filler);
                }
            }
        }
    }

    private static int size(Page page) {
        return switch (page) {
            case MAIN -> 45;
            case LIBRARY, SEARCH -> 54;
            case PLAYLISTS -> 27;
        };
    }

    private String title() {
        String name = plugin.settings().menuTitle();
        return switch (page) {
            case MAIN -> name;
            case LIBRARY -> name + " - Library";
            case SEARCH -> name + " - Search: " + query;
            case PLAYLISTS -> name + " - Playlists";
        };
    }

    private void renderMain() {
        PlaybackMode mode = plugin.playback().mode(viewer);
        String selected = plugin.music().selectedSong(viewer).map(Track::title).orElse("none");
        boolean personal = mode == PlaybackMode.PERSONAL;

        place(NOW_PLAYING_SLOT, icon(Material.CLOCK, "Now Playing", NamedTextColor.AQUA, false,
                "Nothing is playing.", "Audio arrives in Milestone 4.",
                "Selected: " + selected, "Mode: " + mode.label()), null);

        place(LIBRARY_SLOT, icon(Material.JUKEBOX, "Music Library", NamedTextColor.GOLD, false,
                "Songs listed: " + plugin.settings().library().all().size(), "Click to browse."),
                player -> openLibrary(plugin, player));
        place(SEARCH_SLOT, icon(Material.SPYGLASS, "Search Songs", NamedTextColor.GOLD, false,
                "Find a song by title or artist."),
                player -> plugin.music().explainSearch(player));
        place(RANDOM_SLOT, icon(Material.ENDER_PEARL, "Random Song", NamedTextColor.GOLD, false,
                "Selects a random song.", "No sound yet."),
                player -> plugin.music().random(player));
        place(PLAYLISTS_SLOT, icon(Material.BOOK, "Playlists", NamedTextColor.YELLOW, false,
                "Coming in Milestone 3."),
                player -> openPlaylists(plugin, player));

        place(PERSONAL_SLOT, icon(Material.PLAYER_HEAD, "Personal Mode", NamedTextColor.GREEN, personal,
                "Your own song choice.", personal ? "Active now" : "Click to switch"),
                player -> plugin.music().setMode(player, PlaybackMode.PERSONAL));
        place(SHARED_SLOT, icon(Material.BELL, "Shared Mode", NamedTextColor.GREEN, !personal,
                "One song choice for everyone", "in shared mode.",
                personal ? "Click to switch" : "Active now"),
                player -> plugin.music().setMode(player, PlaybackMode.SHARED));

        place(PAUSE_SLOT, icon(Material.GRAY_DYE, "Pause (not available)", NamedTextColor.DARK_GRAY,
                false, "Needs audio: Milestone 4."),
                player -> plugin.music().playbackNotAvailable(player, "Pause"));
        place(RESUME_SLOT, icon(Material.GRAY_DYE, "Resume (not available)", NamedTextColor.DARK_GRAY,
                false, "Needs audio: Milestone 4."),
                player -> plugin.music().playbackNotAvailable(player, "Resume"));
        place(STOP_SLOT, icon(Material.RED_DYE, "Stop", NamedTextColor.RED, false,
                "Clears the selected song."),
                player -> plugin.music().stop(player));
        place(NEXT_SLOT, icon(Material.ARROW, "Next Song", NamedTextColor.GOLD, false,
                "Selects the next song.", "No sound yet."),
                player -> plugin.music().next(player));

        place(CLOSE_SLOT, closeIcon(), Player::closeInventory);
    }

    private void renderSongs() {
        MusicLibrary library = plugin.settings().library();
        List<Track> songs = page == Page.SEARCH ? library.search(query) : library.all();
        int pages = Math.max(1, (songs.size() + SONGS_PER_PAGE - 1) / SONGS_PER_PAGE);
        pageNumber = Math.clamp(pageNumber, 0, pages - 1);
        String selected = plugin.playback().selected(viewer).orElse("");

        int first = pageNumber * SONGS_PER_PAGE;
        for (int slot = 0; slot < SONGS_PER_PAGE && first + slot < songs.size(); slot++) {
            Track song = songs.get(first + slot);
            boolean chosen = song.id().equals(selected);
            place(slot, icon(Material.NOTE_BLOCK, song.title(), NamedTextColor.AQUA, chosen,
                    "By " + song.artist(), song.licence(),
                    chosen ? "Selected" : "Click to select", "No audio yet."),
                    player -> plugin.music().select(player, song));
        }
        if (songs.isEmpty()) {
            place(EMPTY_LIST_SLOT, icon(Material.PAPER, "No songs here", NamedTextColor.YELLOW, false,
                    "Add songs in config.yml,", "then use /music reload."), null);
        }

        place(BACK_SLOT, icon(Material.OAK_DOOR, "Back", NamedTextColor.YELLOW, false,
                "Return to the main menu."),
                player -> openMain(plugin, player));
        if (pageNumber > 0) {
            place(PREVIOUS_PAGE_SLOT,
                    icon(Material.ARROW, "Previous Page", NamedTextColor.YELLOW, false),
                    player -> turnPage(-1));
        }
        place(PAGE_INFO_SLOT, icon(Material.PAPER, "Page " + (pageNumber + 1) + " of " + pages,
                NamedTextColor.GRAY, false), null);
        if (pageNumber < pages - 1) {
            place(NEXT_PAGE_SLOT, icon(Material.ARROW, "Next Page", NamedTextColor.YELLOW, false),
                    player -> turnPage(1));
        }
        place(LIST_CLOSE_SLOT, closeIcon(), Player::closeInventory);
    }

    private void renderPlaylists() {
        place(PLAYLIST_INFO_SLOT, icon(Material.BOOK, "Playlists", NamedTextColor.YELLOW, false,
                "Coming in Milestone 3.", "Nothing can be saved yet."), null);
        place(PLAYLIST_BACK_SLOT, icon(Material.OAK_DOOR, "Back", NamedTextColor.YELLOW, false,
                "Return to the main menu."),
                player -> openMain(plugin, player));
        place(PLAYLIST_CLOSE_SLOT, closeIcon(), Player::closeInventory);
    }

    private void turnPage(int step) {
        pageNumber += step;
        render();
    }

    private void place(int slot, ItemStack item, Consumer<Player> action) {
        inventory.setItem(slot, item);
        if (action != null) {
            buttons.put(slot, action);
        }
    }

    private static ItemStack closeIcon() {
        return icon(Material.BARRIER, "Close", NamedTextColor.RED, false);
    }

    private static ItemStack icon(Material material, String name, NamedTextColor colour,
            boolean glowing, String... description) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plain(name, colour));
        meta.lore(Arrays.stream(description).map(line -> plain(line, NamedTextColor.GRAY)).toList());
        if (glowing) {
            meta.setEnchantmentGlintOverride(true);
        }
        item.setItemMeta(meta);
        return item;
    }

    private static Component plain(String text, NamedTextColor colour) {
        return Component.text(text, colour).decoration(TextDecoration.ITALIC, false);
    }
}
