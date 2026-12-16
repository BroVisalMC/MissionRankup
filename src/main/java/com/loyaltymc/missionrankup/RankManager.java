package com.loyaltymc.missionrankup;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class RankManager {

    private final MissionRankupPlugin plugin;

    public RankManager(MissionRankupPlugin plugin) {
        this.plugin = plugin;
    }

    public String getPlayerRank(UUID uuid) {
        return plugin.getDataConfig().getString("players." + uuid + ".rank", "rank1");
    }

    public int getProgress(UUID uuid, String missionKey) {
        return plugin.getDataConfig().getInt("players." + uuid + ".progress." + missionKey, 0);
    }

    public boolean canRankUp(Player player) {
        UUID uuid = player.getUniqueId();
        String currentRank = getPlayerRank(uuid);
        ConfigurationSection reqSection = plugin.getConfig().getConfigurationSection("ranks." + currentRank + ".requirements");

        if (reqSection == null) {
            return false;
        }

        for (String key : reqSection.getKeys(false)) {
            int required = reqSection.getInt(key, 0);
            int current = getProgress(uuid, key);
            if (current < required) {
                return false;
            }
        }
        return true;
    }

    public boolean tryRankUp(Player player) {
        UUID uuid = player.getUniqueId();
        String currentRank = getPlayerRank(uuid);
        String rankPath = "ranks." + currentRank;

        String nextRank = plugin.getConfig().getString(rankPath + ".next-rank");
        String lpGroup = plugin.getConfig().getString(rankPath + ".lp-group");
        ConfigurationSection reqSection = plugin.getConfig().getConfigurationSection(rankPath + ".requirements");

        if (nextRank == null || reqSection == null) {
            player.sendMessage("§eអ្នកបានដល់កម្រិត Rank ខ្ពស់បំផុតហើយ!");
            return false;
        }

        if (!canRankUp(player)) {
            player.sendMessage("§cអ្នកមិនទាន់បំពេញគ្រប់លក្ខខណ្ឌបេសកកម្មសម្រាប់ " + currentRank + " នៅឡើយទេ!");
            return false;
        }

        String basePath = "players." + uuid + ".";
        plugin.getDataConfig().set(basePath + "rank", nextRank);

        // Reset ពិន្ទុទាំងអស់ត្រឡប់ទៅ 0
        plugin.getDataConfig().set(basePath + "progress.wood", 0);
        plugin.getDataConfig().set(basePath + "progress.stone", 0);
        plugin.getDataConfig().set(basePath + "progress.zombie", 0);
        plugin.saveDataFile();

        // បន្ថែម Group ថ្មីតាមរយៈ LuckPerms
        if (lpGroup != null && !lpGroup.isEmpty()) {
            String cmd = "lp user " + player.getName() + " parent add " + lpGroup;
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }

        player.sendMessage("§aអបអរសាទរ! អ្នកបានឡើង Rank ទៅ " + nextRank + " ហើយ!");
        return true;
    }
}
