package com.lunarweathersky;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /rainstate y /thunderstate: <valor|reset> [jugador|all]. Sin jugador = all. */
final class SkyCommand implements CommandExecutor {

    private final LunarWeatherSky plugin;

    SkyCommand(LunarWeatherSky plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length < 1 || args.length > 2) {
            return false; // Bukkit muestra el "usage" del plugin.yml
        }
        boolean rain = cmd.getName().equalsIgnoreCase("rainstate");
        String what = rain ? "Lluvia" : "Trueno";

        float value;
        if (args[0].equalsIgnoreCase("reset")) {
            value = 0.0F;
        } else {
            try {
                value = Float.parseFloat(args[0]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Valor no valido: " + args[0] + " (usa un numero o 'reset').");
                return true;
            }
            if (Float.isNaN(value) || Float.isInfinite(value)) {
                sender.sendMessage(ChatColor.RED + "El valor debe ser un numero finito.");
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
            sender.sendMessage(ChatColor.GREEN + what + " = " + value + " para todos ("
                + lunar + " jugador(es) con Lunar Client ahora; tambien se aplicara a los que entren).");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Jugador no encontrado: " + args[1]);
            return true;
        }
        if (!SkyPackets.isLunar(target)) {
            sender.sendMessage(ChatColor.YELLOW + target.getName() + " no usa Lunar Client: no se le envia nada.");
            return true;
        }
        plugin.set(target, index, value);
        sender.sendMessage(ChatColor.GREEN + what + " = " + value + " para " + target.getName() + ".");
        return true;
    }
}
