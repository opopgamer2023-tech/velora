package io.github.velora;

import io.github.velora.gui.MenuListener;
import io.github.velora.gui.MusicMenu;
import io.github.velora.playback.PlaybackManager;
import io.github.velora.playback.SessionListener;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Starting point of the plugin. Paper creates this class when the server starts.
 * It is not "final" because the test server needs to extend it.
 */
public class VeloraPlugin extends JavaPlugin {

    private final PlaybackManager playback = new PlaybackManager();
    private final MusicService music = new MusicService(this);
    private Settings settings;

    @Override
    public void onEnable() {
        // Creates plugins/VELORA/config.yml the first time. Never overwrites your edits.
        saveDefaultConfig();
        applySettings();

        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new SessionListener(playback), this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> registerCommands(event.registrar()));

        getLogger().info("VELORA " + getPluginMeta().getVersion()
                + " enabled. This is an early preview: music playback is not built yet.");
    }

    @Override
    public void onDisable() {
        MusicMenu.closeAll(this);
    }

    void registerCommands(Commands commands) {
        commands.register("music", "VELORA music controls", List.of(), new MusicCommand(this));
    }

    /** Re-reads config.yml. Returns false, changing nothing, if the file has a mistake. */
    boolean reloadSettings() {
        File file = new File(getDataFolder(), "config.yml");
        if (file.exists()) {
            try {
                new YamlConfiguration().load(file);
            } catch (IOException | InvalidConfigurationException problem) {
                getLogger().warning("config.yml was not reloaded: " + problem.getMessage());
                return false;
            }
        }
        MusicMenu.closeAll(this);
        saveDefaultConfig();
        reloadConfig();
        applySettings();
        return true;
    }

    private void applySettings() {
        settings = Settings.from(getConfig(), getLogger()::warning);
        playback.setDefaultMode(settings.defaultMode());
        playback.dropSongsNotIn(settings.library().ids());
    }

    public Settings settings() {
        return settings;
    }

    public PlaybackManager playback() {
        return playback;
    }

    public MusicService music() {
        return music;
    }
}
