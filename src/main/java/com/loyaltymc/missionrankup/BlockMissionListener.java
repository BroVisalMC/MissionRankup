package com.loyaltymc.missionrankup;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;

public class BlockMissionListener implements Listener {

    private static final String PLACED_KEY = "placed_by_player";
    private final MissionRankupPlugin plugin;

    public BlockMissionListener(MissionRankupPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();
        // សម្គាល់ Block ដែល Player ដាក់ ដើម្បីកុំឱ្យបំបែកយកពិន្ទុ
        block.setMetadata(PLACED_KEY, new FixedMetadataValue(plugin, true));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        // បើ Block នេះ Player ធ្លាប់ដាក់ មិនរាប់ពិន្ទុទេ ហើយលុប Metadata ពេលបែក
        if (block.hasMetadata(PLACED_KEY)) {
            block.removeMetadata(PLACED_KEY, plugin);
            return;
        }

        Material type = block.getType();
        String missionType = getMissionType(type);
        if (missionType == null) {
            return;
        }

        // Player ធម្មតាអាចរាប់ពិន្ទុបានដោយមិនត្រូវការ Permission
        plugin.getLogger().info(player.getName() + " completed +1 " + missionType);
    }

    private String getMissionType(Material type) {
        String name = type.name();
        if (name.endsWith("_LOG") || name.endsWith("_WOOD")) {
            return "wood";
        }
        if (type == Material.STONE || type == Material.COBBLESTONE || type == Material.DEEPSLATE) {
            return "stone";
        }
        return null;
    }
}
