package io.github.velora;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;

/** Starting point of the plugin. Paper creates this class when the server starts. */
public final class VeloraPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Creates plugins/VELORA/config.yml the first time. Never overwrites your edits.
        saveDefaultConfig();

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register(
                        "music",
                        "VELORA music controls",
                        List.of(),
                        new MusicCommand(this)));

        getLogger().info("VELORA " + getPluginMeta().getVersion()
                + " enabled. This is an early preview: music playback is not built yet.");
    }
}
