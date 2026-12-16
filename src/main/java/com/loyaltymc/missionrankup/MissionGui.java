package com.loyaltymc.missionrankup;

import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MissionGui implements Listener {

    private static final String GUI_TITLE = "§6បេសកកម្ម & ឡើង Rank";
    private final MissionRankupPlugin plugin;

    public MissionGui(MissionRankupPlugin plugin) {
        this.plugin = plugin;
    }

    public void openGui(Player player) {
        UUID uuid = player.getUniqueId();
        String currentRank = plugin.getRankManager().getPlayerRank(uuid);
        ConfigurationSection reqSection = plugin.getConfig().getConfigurationSection("ranks." + currentRank + ".requirements");

        Inventory inv = Bukkit.createInventory(null, 9, GUI_TITLE + " §7(" + currentRank + ")");

        if (reqSection != null) {
            int slot = 0;
            for (String key : reqSection.getKeys(false)) {
                if (slot >= 7) {
                    break;
                }
                int current = plugin.getRankManager().getProgress(uuid, key);
                int required = reqSection.getInt(key, 0);
                inv.setItem(slot, createMissionItem(key, current, required));
                slot++;
            }
        }

        inv.setItem(8, createRankUpButton(player, currentRank));
        player.openInventory(inv);
    }

    private ItemStack createMissionItem(String key, int current, int required) {
        Material mat = switch (key.toLowerCase()) {
            case "wood" -> Material.OAK_LOG;
            case "stone" -> Material.STONE;
            case "zombie" -> Material.ZOMBIE_HEAD;
            default -> Material.PAPER;
        };

        String label = switch (key.toLowerCase()) {
            case "wood" -> "§eកាប់ឈើ (Wood)";
            case "stone" -> "§7ជីកថ្ម (Stone)";
            case "zombie" -> "§aសម្លាប់ Zombie";
            default -> "§f" + key;
        };

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(label);
            meta.setLore(List.of(
                "§fវឌ្ឍនភាព៖ §a" + current + " §7/ §e" + required,
                current >= required ? "§a✔ គ្រប់ចំនួនហើយ!" : "§c✘ មិនទាន់គ្រប់ចំនួន"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createRankUpButton(Player player, String currentRank) {
        boolean ready = plugin.getRankManager().canRankUp(player);
        ItemStack item = new ItemStack(Material.EMERALD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§bឡើង Rank (" + currentRank + ")");
            meta.setLore(List.of(
                ready ? "§aចុចទីនេះដើម្បីឡើង Rank ឥឡូវនេះ!" : "§7បំពេញបេសកកម្មឱ្យគ្រប់សិន"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().startsWith(GUI_TITLE)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getRawSlot() == 8) {
            player.closeInventory();
            plugin.getRankManager().tryRankUp(player);
        }
    }
}
