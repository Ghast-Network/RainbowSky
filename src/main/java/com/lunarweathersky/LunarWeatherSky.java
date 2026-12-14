package com.lunarweathersky;

import com.lunarclient.apollo.event.EventBus;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class LunarWeatherSky extends JavaPlugin {

    static final int RAIN = 0;
    static final int THUNDER = 1;
    private static final long RESEND_DELAY_TICKS = 5L;

    /** "all" state: used by players without their own values and by players who join later. */
    private final float[] global = new float[2];
    /** Per-player values (kept in memory while the server is running). */
    private final Map<UUID, float[]> perPlayer = new HashMap<>();
    private SkyListener listener;

    @Override
    public void onEnable() {
        // Start with no real rain: otherwise the server's natural fade (packets 7/8 for
        // ~100 ticks) would overwrite the fake sky. SkyListener stops it from starting again.
        for (World world : getServer().getWorlds()) {
            world.setStorm(false);
            world.setThundering(false);
        }
        listener = new SkyListener(this);
        getServer().getPluginManager().registerEvents(listener, this);
        EventBus.getBus().register(listener);

        SkyCommand command = new SkyCommand(this);
        getCommand("rainstate").setExecutor(command);
        getCommand("thunderstate").setExecutor(command);
    }

    @Override
    public void onDisable() {
        EventBus.getBus().unregister(listener);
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
            return;
        }
        float[] own = perPlayer.get(target.getUniqueId());
        if (own == null) {
            own = global.clone();
            perPlayer.put(target.getUniqueId(), own);
        }
        own[index] = value;
        push(target);
    }

    void push(Player player) {
        float[] s = state(player.getUniqueId());
        if (isCustom(player.getUniqueId())) {
            SkyPackets.apply(player, s[RAIN], s[THUNDER]);
        } else {
            SkyPackets.reset(player);
        }
    }

    /** Resend after Apollo registration / world change / respawn: the client recreates its world and loses the sky. */
    void resendLater(UUID id) {
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Player player = Bukkit.getPlayer(id);
            if (player != null && isCustom(id)) {
                push(player);
            }
        }, RESEND_DELAY_TICKS);
    }
}
