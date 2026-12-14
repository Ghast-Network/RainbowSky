package com.rainbowsky;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

final class SkyListener implements Listener {

    private final RainbowSky plugin;

    SkyListener(RainbowSky plugin) {
        this.plugin = plugin;
    }

    // The client builds a new world on join and on dimension change, losing the sky values.
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.resendLater(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        plugin.resendLater(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.resendLater(event.getPlayer().getUniqueId());
    }

    // Real weather cannot start; it can still end (so a world never gets stuck raining).
    @EventHandler(ignoreCancelled = true)
    public void onWeather(WeatherChangeEvent event) {
        if (event.toWeatherState()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onThunder(ThunderChangeEvent event) {
        if (event.toThunderState()) {
            event.setCancelled(true);
        }
    }
}
