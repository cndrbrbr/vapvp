package io.github.cndrbrbr.vapvp.util;

import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

/** Setzt einen Spieler auf einen sauberen Zustand. */
public final class PlayerReset {

    private PlayerReset() {}

    public static void reset(Player p, GameMode mode, double maxHealth) {
        p.setGameMode(mode);
        p.getInventory().clear();
        p.getInventory().setArmorContents(null);
        p.setItemOnCursor(null);
        AttributeInstance hp = p.getAttribute(Attribute.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(maxHealth);
        p.setHealth(maxHealth);
        p.setFoodLevel(20);
        p.setSaturation(5f);
        p.setExhaustion(0f);
        p.setFireTicks(0);
        p.setFallDistance(0f);
        p.setLevel(0);
        p.setExp(0f);
        p.setAllowFlight(mode == GameMode.CREATIVE || mode == GameMode.SPECTATOR);
        for (PotionEffect e : p.getActivePotionEffects()) p.removePotionEffect(e.getType());
    }
}
