package com.rainbowsky;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RainbowSky extends JavaPlugin {

    static final int RAIN = 0;
    static final int THUNDER = 1;
    private static final long RESEND_DELAY_TICKS = 5L;

    /** "all" state: used by players without their own values and by players who join later. */
    private final float[] global = new float[2];
    /** Per-player values. Both are saved to config.yml and survive restarts. */
    private final Map<UUID, float[]> perPlayer = new HashMap<>();

    @Override
    public void onEnable() {
        load();
        // Start with no real rain: otherwise the server's natural fade (packets 7/8 for
        // ~100 ticks) would overwrite the fake sky. SkyListener stops it from starting again.
        for (World world : getServer().getWorlds()) {
            world.setStorm(false);
            world.setThundering(false);
        }
        getServer().getPluginManager().registerEvents(new SkyListener(this), this);

        SkyCommand command = new SkyCommand(this);
        getCommand("rainstate").setExecutor(command);
        getCommand("thunderstate").setExecutor(command);

        // Players already online (e.g. after /reload) get the saved sky too.
        for (Player player : Bukkit.getOnlinePlayers()) {
            resendLater(player.getUniqueId());
        }
    }

    private void load() {
        FileConfiguration config = getConfig();
        global[RAIN] = (float) config.getDouble("global.rain");
        global[THUNDER] = (float) config.getDouble("global.thunder");
        ConfigurationSection players = config.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String id : players.getKeys(false)) {
            perPlayer.put(UUID.fromString(id), new float[] {
                (float) players.getDouble(id + ".rain"),
                (float) players.getDouble(id + ".thunder")
            });
        }
    }

    private void save() {
        FileConfiguration config = getConfig();
        config.set("global.rain", global[RAIN]);
        config.set("global.thunder", global[THUNDER]);
        config.set("players", null);
        for (Map.Entry<UUID, float[]> entry : perPlayer.entrySet()) {
            config.set("players." + entry.getKey() + ".rain", entry.getValue()[RAIN]);
            config.set("players." + entry.getKey() + ".thunder", entry.getValue()[THUNDER]);
        }
        saveConfig();
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isCustom(player.getUniqueId())) {
                SkyPackets.reset(player);
            }
        }
    }

    float[] state(UUID id) {
        float[] own = perPlayer.get(id);
        return own != null ? own : global;
    }

    boolean isCustom(UUID id) {
        float[] s = state(id);
        return s[RAIN] != 0.0F || s[THUNDER] != 0.0F;
    }

    /** Sets rain or thunder for everyone (target == null) or for one player, and sends it right away. */
    void set(Player target, int index, float value) {
        if (target == null) {
            global[index] = value;
            for (float[] own : perPlayer.values()) {
                own[index] = value;
            }
            for (Player player : Bukkit.getOnlinePlayers()) {
                push(player);
            }
        } else {
            float[] own = perPlayer.get(target.getUniqueId());
            if (own == null) {
                own = global.clone();
                perPlayer.put(target.getUniqueId(), own);
            }
            own[index] = value;
            push(target);
        }
        save();
    }

    void push(Player player) {
        float[] s = state(player.getUniqueId());
        if (isCustom(player.getUniqueId())) {
            SkyPackets.apply(player, s[RAIN], s[THUNDER]);
        } else {
            SkyPackets.reset(player);
        }
    }

    /** Resend after join / world change / respawn: the client recreates its world and loses the sky. */
    void resendLater(UUID id) {
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Player player = Bukkit.getPlayer(id);
            if (player != null && isCustom(id)) {
                push(player);
            }
        }, RESEND_DELAY_TICKS);
    }
}
