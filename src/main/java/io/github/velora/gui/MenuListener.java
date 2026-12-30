package io.github.velora.gui;

import io.github.velora.VeloraPlugin;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/** Makes VELORA menus read-only and runs their buttons. */
public final class MenuListener implements Listener {

    private final VeloraPlugin plugin;

    public MenuListener(VeloraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof MusicMenu menu)) {
            return;
        }
        // Cancel every kind of click, including ones in the player's own inventory.
        // Shift-click and double-click could otherwise move items in or out of the menu.
        event.setCancelled(true);

        ClickType click = event.getClick();
        int slot = event.getRawSlot();
        if (!(event.getWhoClicked() instanceof Player player)
                || (click != ClickType.LEFT && click != ClickType.RIGHT)
                || !menu.hasButton(slot)) {
            return;
        }
        // Menus must not be opened or closed during the click itself, so wait one tick.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || MusicMenu.viewedBy(player).orElse(null) != menu) {
                return;
            }
            if (!player.hasPermission("velora.use")) {
                player.closeInventory();
                return;
            }
            if (plugin.settings().clickSounds()) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            }
            menu.press(player, slot);
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof MusicMenu) {
            event.setCancelled(true);
        }
    }
}
