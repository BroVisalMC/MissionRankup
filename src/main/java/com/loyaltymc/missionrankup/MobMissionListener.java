package com.loyaltymc.missionrankup;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class MobMissionListener implements Listener {

    private final MissionRankupPlugin plugin;

    public MobMissionListener(MissionRankupPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();

        if (killer == null) {
            return;
        }

        if (!plugin.isAllowedWorld(entity.getWorld().getName())) {
            return;
        }

        if (entity.getType() == EntityType.ZOMBIE) {
            plugin.addProgress(killer.getUniqueId(), "zombie", 1);
        }
    }
}
