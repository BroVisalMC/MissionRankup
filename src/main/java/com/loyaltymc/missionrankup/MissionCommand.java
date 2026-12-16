package com.loyaltymc.missionrankup;

import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class MissionCommand implements CommandExecutor {

    private final MissionRankupPlugin plugin;

    public MissionCommand(MissionRankupPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Command នេះសម្រាប់ Player តែប៉ុណ្ណោះ។");
            return true;
        }

        UUID uuid = player.getUniqueId();
        String cmdName = command.getName().toLowerCase();

        if (cmdName.equals("rankup")) {
            plugin.getRankManager().tryRankUp(player);
            return true;
        }

        String currentRank = plugin.getRankManager().getPlayerRank(uuid);
        player.sendMessage("§6=== បេសកកម្មរបស់អ្នក (Rank: §e" + currentRank + "§6) ===");

        ConfigurationSection reqSection = plugin.getConfig().getConfigurationSection("ranks." + currentRank + ".requirements");
        if (reqSection == null) {
            player.sendMessage("§aមិនមានបេសកកម្មបន្ថែមទៀតសម្រាប់ Rank នេះទេ។");
            return true;
        }

        for (String key : reqSection.getKeys(false)) {
            int current = plugin.getRankManager().getProgress(uuid, key);
            int required = reqSection.getInt(key, 0);
            player.sendMessage("§f- " + key + ": §a" + current + "§7/§e" + required);
        }
        player.sendMessage("§7វាយ §e/rankup §7នៅពេលបំពេញគ្រប់ចំនួន។");
        return true;
    }
}
