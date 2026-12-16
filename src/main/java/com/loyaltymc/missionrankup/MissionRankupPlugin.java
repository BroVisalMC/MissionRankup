package com.loyaltymc.missionrankup;

import org.bukkit.plugin.java.JavaPlugin;

public class MissionRankupPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(new BlockMissionListener(this), this);
        getLogger().info("MissionRankup enabled for LoyaltyMC!");
    }

    @Override
    public void onDisable() {
        getLogger().info("MissionRankup disabled!");
    }
}
