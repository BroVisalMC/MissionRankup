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
        block.setMetadata(PLACED_KEY, new FixedMetadataValue(plugin, true));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (!plugin.isAllowedWorld(block.getWorld().getName())) {
            return;
        }

        if (block.hasMetadata(PLACED_KEY)) {
            block.removeMetadata(PLACED_KEY, plugin);
            return;
        }

        String missionType = getMissionType(block.getType());
        if (missionType == null) {
            return;
        }

        plugin.addProgress(player.getUniqueId(), missionType, 1);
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
