package com.lunarweathersky;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /rainstate and /thunderstate: <value|reset> [player|all]. No player = all. */
final class SkyCommand implements CommandExecutor {

    private final LunarWeatherSky plugin;

    SkyCommand(LunarWeatherSky plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length < 1 || args.length > 2) {
            return false; // Bukkit shows the "usage" from plugin.yml
        }
        boolean rain = cmd.getName().equalsIgnoreCase("rainstate");
        String what = rain ? "Rain" : "Thunder";

        float value;
        if (args[0].equalsIgnoreCase("reset")) {
            value = 0.0F;
        } else {
            try {
                value = Float.parseFloat(args[0]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Invalid value: " + args[0] + " (use a number or 'reset').");
                return true;
            }
            if (Float.isNaN(value) || Float.isInfinite(value)) {
                sender.sendMessage(ChatColor.RED + "The value must be a finite number.");
                return true;
            }
        }

        int index = rain ? LunarWeatherSky.RAIN : LunarWeatherSky.THUNDER;

        if (args.length == 1 || args[1].equalsIgnoreCase("all")) {
            plugin.set(null, index, value);
            int lunar = 0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (SkyPackets.isLunar(player)) {
                    lunar++;
                }
            }
            sender.sendMessage(ChatColor.GREEN + what + " = " + value + " for everyone ("
                + lunar + " Lunar Client player(s) now; it will also apply to players who join later).");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found: " + args[1]);
            return true;
        }
        if (!SkyPackets.isLunar(target)) {
            sender.sendMessage(ChatColor.YELLOW + target.getName() + " is not using Lunar Client: nothing is sent to them.");
            return true;
        }
        plugin.set(target, index, value);
        sender.sendMessage(ChatColor.GREEN + what + " = " + value + " for " + target.getName() + ".");
        return true;
    }
}
