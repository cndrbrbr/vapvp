package io.github.cndrbrbr.vapvp.util;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Meldungen an Spieler. */
public final class Msg {

    public static final String PREFIX = ChatColor.GOLD + "[VaPvP] " + ChatColor.RESET;

    private Msg() {}

    public static void send(CommandSender to, String text) {
        to.sendMessage(PREFIX + text);
    }

    public static void broadcast(String text) {
        Bukkit.broadcastMessage(PREFIX + text);
    }

    public static void titleAll(String title, String subtitle) {
        for (Player p : Bukkit.getOnlinePlayers()) p.sendTitle(title, subtitle, 5, 50, 15);
    }

    public static void actionBar(Player p, String text) {
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(text));
    }

    /** 125 → "2:05", 3725 → "1:02:05". */
    public static String time(int seconds) {
        if (seconds < 0) seconds = 0;
        int h = seconds / 3600, m = (seconds % 3600) / 60, s = seconds % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }

    /** 30 → "30 min", 120 → "2 h", 90 → "1 h 30 min". */
    public static String duration(int minutes) {
        if (minutes < 60) return minutes + " min";
        int h = minutes / 60, m = minutes % 60;
        return m == 0 ? h + " h" : h + " h " + m + " min";
    }
}
