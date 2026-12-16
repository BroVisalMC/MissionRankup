package com.loyaltymc.missionrankup;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class MissionRankupPlugin extends JavaPlugin {

    private File dataFile;
    private FileConfiguration dataConfig;
    private RankManager rankManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadDataFile();
        this.rankManager = new RankManager(this);

        getServer().getPluginManager().registerEvents(new BlockMissionListener(this), this);
        getServer().getPluginManager().registerEvents(new MobMissionListener(this), this);

        MissionCommand missionCommand = new MissionCommand(this);
        if (getCommand("mission") != null) {
            getCommand("mission").setExecutor(missionCommand);
        }
        if (getCommand("rankup") != null) {
            getCommand("rankup").setExecutor(missionCommand);
        }

        getLogger().info("MissionRankup enabled for LoyaltyMC!");
    }

    @Override
    public void onDisable() {
        saveDataFile();
        getLogger().info("MissionRankup disabled!");
    }

    public boolean isAllowedWorld(String worldName) {
        List<String> allowedWorlds = getConfig().getStringList("allowed-worlds");
        if (allowedWorlds.isEmpty()) {
            return true;
        }
        return allowedWorlds.contains(worldName);
    }

    public void addProgress(UUID uuid, String missionKey, int amount) {
        String basePath = "players." + uuid + ".";
        if (!dataConfig.contains(basePath + "rank")) {
            dataConfig.set(basePath + "rank", "rank1");
        }
        String progressPath = basePath + "progress." + missionKey;
        int current = dataConfig.getInt(progressPath, 0);
        dataConfig.set(progressPath, current + amount);
        saveDataFile();
    }

    public void loadDataFile() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            saveResource("data.yml", false);
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void saveDataFile() {
        if (dataConfig == null || dataFile == null) {
            return;
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save data.yml: " + e.getMessage());
        }
    }

    public FileConfiguration getDataConfig() {
        return dataConfig;
    }

    public RankManager getRankManager() {
        return rankManager;
    }
}
