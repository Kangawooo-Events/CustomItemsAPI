package arnett.customItemsAPI.listeners.block;

import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.helpers.WorldGuardHelper;
import arnett.customItemsAPI.ItemManager;
import arnett.customItemsAPI.items.ItemLibrary;
import arnett.customItemsAPI.items.modules.callbacks.ItemCallbackManager;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.*;
import arnett.customItemsAPI.items.modules.placeable.BasePlaceableItemModule;
import arnett.customItemsAPI.items.modules.placeable.blockState.BlockStateDataPlaceableItemLibrary;
import arnett.customItemsAPI.items.modules.placeable.blockState.BlockStatePlaceableItemLibrary;
import com.jeff_media.customblockdata.CustomBlockData;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

public class BlockStateItemListener implements Listener {


    @EventHandler
    public void onBlockRemovedByPlayer(BlockBreakEvent e)
    {
        //get custom data
        ItemLibrary lib = ItemManager.getLibrary(e.getBlock());

        //is this a custom item
        if(lib == null)
            return;

        //call generic
        if(lib instanceof BasePlaceableItemModule<?> basePlaceableItemModule)
        {
            ItemCallbackManager.invokeCallbacks(
                    lib,
                    OnBrokenByPlayer.class,
                    null,
                    e.getBlock(),
                    e.getPlayer()
            );

            ItemCallbackManager.invokeCallbacks(
                    this,
                    OnBroken.class,
                    null,
                    e.getBlock(),
                    e.getPlayer().getGameMode() != GameMode.CREATIVE
            );

            //call item's break function
            ItemCallbackManager.invokeEventCallbacks(lib, e);
        }

    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e)
    {
        if(e.getClickedBlock() == null)
            return;

        ItemLibrary lib = ItemManager.getLibrary(e.getClickedBlock());

        //is this a custom item
        if(lib == null)
            return;

        //world guard check
        if(!lib.overrideWorldGuardInteract() &&
                !WorldGuardHelper.canWorldGuardInteract(e.getPlayer(), e.getClickedBlock().getLocation()))
        {
            e.setCancelled(true);
            return;
        }

        //they are interacting with a placeable block
        if(lib instanceof BlockStatePlaceableItemLibrary blockStateLib)
        {
            //call item's interact function
            blockStateLib.onBlockInteracted(e);
            ItemCallbackManager.invokeCallbacks(
                    blockStateLib,
                    OnInteractWithPlacement.class,
                    null,
                    e.getClickedBlock(),
                    e.getHand(),
                    e.getPlayer()
            );
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent e)
    {
        CustomBlockData.getBlocksWithCustomData(CustomItemsAPI.singleton, e.getChunk()).forEach(block -> {
            var lib = ItemManager.getLibrary(block);

            if(lib instanceof BlockStateDataPlaceableItemLibrary bsdp)
            {
                ItemCallbackManager.invokeCallbacks(bsdp, OnLoad.class, null, block);
            }
        });
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent e)
    {
        CustomBlockData.getBlocksWithCustomData(CustomItemsAPI.singleton, e.getChunk()).forEach(block -> {
            var lib = ItemManager.getLibrary(block);

            if(lib instanceof BlockStateDataPlaceableItemLibrary bsdp)
            {
                ItemCallbackManager.invokeCallbacks(bsdp, OnUnload.class, null, block);
            }
        });
    }

}
