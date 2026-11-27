package io.github.cndrbrbr.vapvp.game;

import java.util.List;
import java.util.UUID;
import org.bukkit.ChatColor;

/** Ein Team einer Runde. */
public record GameTeam(int id, String name, ChatColor color, List<UUID> members) {

    private static final ChatColor[] COLORS = {
            ChatColor.RED, ChatColor.BLUE, ChatColor.GREEN, ChatColor.YELLOW, ChatColor.AQUA,
            ChatColor.LIGHT_PURPLE, ChatColor.GOLD, ChatColor.DARK_GREEN, ChatColor.DARK_AQUA,
            ChatColor.DARK_RED, ChatColor.DARK_PURPLE, ChatColor.DARK_BLUE, ChatColor.WHITE,
            ChatColor.GRAY, ChatColor.DARK_GRAY};
    private static final String[] NAMES = {
            "Rot", "Blau", "Grün", "Gelb", "Türkis", "Pink", "Gold", "Dunkelgrün", "Petrol",
            "Weinrot", "Lila", "Marine", "Weiß", "Grau", "Schwarz"};

    public GameTeam {
        members = List.copyOf(members);
    }

    public static GameTeam create(int index, List<UUID> members) {
        int i = index % COLORS.length;
        String name = NAMES[i] + (index >= COLORS.length ? " " + (index / COLORS.length + 1) : "");
        return new GameTeam(index + 1, name, COLORS[i], members);
    }

    public String display() {
        return color + "Team " + name + ChatColor.RESET;
    }
}
