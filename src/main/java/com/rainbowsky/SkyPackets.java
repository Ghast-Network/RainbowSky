package com.rainbowsky;

import net.minecraft.server.v1_8_R3.PacketPlayOutGameStateChange;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

/** The plugin's only packet output. */
final class SkyPackets {

    // PacketPlayOutGameStateChange reasons in the 1.8 protocol (47)
    private static final int END_RAIN = 2;
    private static final int RAIN_STRENGTH = 7;
    private static final int THUNDER_STRENGTH = 8;

    private SkyPackets() {
    }

    static void apply(Player player, float rain, float thunder) {
        send(player, RAIN_STRENGTH, rain);
        send(player, THUNDER_STRENGTH, thunder); // the client uses thunder * rain
    }

    static void reset(Player player) {
        send(player, END_RAIN, 0.0F);
        send(player, RAIN_STRENGTH, 0.0F);
        send(player, THUNDER_STRENGTH, 0.0F);
    }

    private static void send(Player player, int reason, float value) {
        ((CraftPlayer) player).getHandle().playerConnection
            .sendPacket(new PacketPlayOutGameStateChange(reason, value));
    }
}
