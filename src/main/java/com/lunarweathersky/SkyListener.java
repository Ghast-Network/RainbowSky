package com.lunarweathersky;

import com.lunarclient.apollo.event.ApolloListener;
import com.lunarclient.apollo.event.Listen;
import com.lunarclient.apollo.event.player.ApolloRegisterPlayerEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

final class SkyListener implements Listener, ApolloListener {

    private final LunarWeatherSky plugin;

    SkyListener(LunarWeatherSky plugin) {
        this.plugin = plugin;
    }

    // Apollo: el jugador acaba de confirmar Lunar Client (puede llegar fuera del hilo principal;
    // resendLater solo agenda una tarea, el resto corre en el hilo principal).
    @Listen
    private void onApolloRegister(ApolloRegisterPlayerEvent event) {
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

    // LOWEST: antes de que Apollo desregistre al jugador, para que hasSupport() siga siendo true.
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        if (plugin.isCustom(event.getPlayer().getUniqueId())) {
            SkyPackets.reset(event.getPlayer());
        }
    }

    // El clima real no puede empezar; sí puede terminar (así nunca queda atascado lloviendo).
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
