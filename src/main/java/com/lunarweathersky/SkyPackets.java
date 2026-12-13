package com.lunarweathersky;

import com.lunarclient.apollo.Apollo;
import net.minecraft.server.v1_8_R3.PacketPlayOutGameStateChange;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

/**
 * Única salida de paquetes del plugin. Todo pasa por {@link #send}, que descarta
 * a cualquier jugador sin Lunar Client: vanilla, Forge, Badlion, etc. nunca reciben nada.
 */
final class SkyPackets {

    // Razones de PacketPlayOutGameStateChange en el protocolo 1.8 (47)
    private static final int END_RAIN = 2;
    private static final int RAIN_STRENGTH = 7;
    private static final int THUNDER_STRENGTH = 8;

    private SkyPackets() {
    }

    static boolean isLunar(Player player) {
        return Apollo.getPlayerManager().hasSupport(player.getUniqueId());
    }

    static void apply(Player player, float rain, float thunder) {
        send(player, RAIN_STRENGTH, rain);
        send(player, THUNDER_STRENGTH, thunder); // el cliente usa thunder * rain
    }

    static void reset(Player player) {
        send(player, END_RAIN, 0.0F);
        send(player, RAIN_STRENGTH, 0.0F);
        send(player, THUNDER_STRENGTH, 0.0F);
    }

    private static void send(Player player, int reason, float value) {
        if (!isLunar(player)) {
            return;
        }
        ((CraftPlayer) player).getHandle().playerConnection
            .sendPacket(new PacketPlayOutGameStateChange(reason, value));
    }
}
