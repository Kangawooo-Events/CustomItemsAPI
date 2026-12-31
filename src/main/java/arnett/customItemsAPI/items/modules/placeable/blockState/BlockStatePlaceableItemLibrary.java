package arnett.customItemsAPI.items.modules.placeable.blockState;

import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.ItemManager;
import arnett.customItemsAPI.items.modules.callbacks.ItemCallbackManager;
import arnett.customItemsAPI.items.modules.callbacks.ItemEventPriority;
import arnett.customItemsAPI.items.modules.callbacks.annotations.OnItemEvent;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnBroken;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnPlaced;
import arnett.customItemsAPI.items.modules.placeable.BasePlaceableItemModule;
import arnett.customItemsAPI.items.ItemLibrary;
import com.jeff_media.customblockdata.CustomBlockData;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;
import java.util.function.Function;

public abstract class BlockStatePlaceableItemLibrary extends ItemLibrary implements BasePlaceableItemModule<Block> {


    //region Properties

    /*=================================================================================================
                        -  Properties  -
    =================================================================================================*/

    public abstract BlockData overridedBlockData();

    @Override
    public Sound placementSound() {
        return null;
    }

    //endregion



    //region Placement

    /*=================================================================================================
                        -  Placement  -
    =================================================================================================*/


    @Override
    public Block place(Block toBeReplaced, BlockState oldBlockState, BlockFace faceClicked, ItemStack itemPlaced, Player placer, Cancellable placementEvent, boolean alreadyDroppedItem) {

        //the item was placed
        //replace the actual block with the kind we want
        toBeReplaced.setBlockData(overridedBlockData());

        //play place sound
        Location placeSpot = toBeReplaced.getLocation();
        var placementSound = placementSound();
        if (placementSound != null)
            placeSpot.getWorld().playSound(placeSpot, placementSound, 1, 1);

        //call anything set to happen when the block is placed
        ItemCallbackManager.invokeCallbacks(this, OnPlaced.class, null, toBeReplaced, itemPlaced, placer);

        return toBeReplaced;
    }


    //endregion


    //region Helper

    /*=================================================================================================
                        -  Helper  -
    =================================================================================================*/

    public boolean isItem(Block block)
    {
        return block.getType().equals(overridedBlockData().getMaterial());
    }

    //endregion


    //region Events

    /*=================================================================================================
                        -  Events  -
    =================================================================================================*/

    @OnItemEvent
    public void onBlockBroken(BlockBreakEvent e)
    {}

    @OnItemEvent
    public void onBlockInteracted(PlayerInteractEvent e)
    {}

    /**
     * Called once an entity explodes with this in the radius
     * @param e the Explosion Bukkit event
     */
    @OnItemEvent
    public void onEntityExplode(EntityExplodeEvent e)
    {}

    /**
     * Called once a block explodes with this in the radius, by public just calls onExplode
     * @param e the Explosion Bukkit event
     */
    @OnItemEvent
    public void onBlockExplode(BlockExplodeEvent e)
    {

    }

    /**
     * Called once an entity explodes with this in the radius
     * @param e the Explosion Bukkit event
     * @param customBlock The custom block which is set to be exploded
     */
    @OnItemEvent("block")
    public void onEntityExplode(EntityExplodeEvent e, Block customBlock) {}

    /**
     * Called once a block explodes with this in the radius, by public just calls onExplode
     * @param e the Explosion Bukkit event
     * @param customBlock The custom block which is set to be exploded
     */
    @OnItemEvent("block")
    public void onBlockExplode(BlockExplodeEvent e, Block customBlock) {}


    //endregion



    //region Logic by Event

    /*=================================================================================================
                        -  Logic by Event  -
    =================================================================================================*/

    @OnItemEvent(priority = ItemEventPriority.LATE)
    public void broken(BlockBreakEvent e)
    {
        if(e.isCancelled())
            return;

        //stop the item drop and handle it ourselves
        e.setDropItems(false);
        naturalBlockBreak(e.getBlock(), e.getPlayer().getGameMode() != GameMode.CREATIVE);

        //we handle the breaking ourselves so cancel the event from this point
        e.setCancelled(true);
    }


    //endregion


    //region Breaking

    /*=================================================================================================
                        -  Breaking  -
    =================================================================================================*/

    /**
     * Naturally removes the custom block and drops it's items. This does not call break Events
     * @param brokenBlock the custom block being broken
     */
    @Override
    public void naturalBreakPlacement(Block brokenBlock, boolean dropItem)
    {
        naturalBlockBreak(brokenBlock, dropItem);
    }


    /**
     * Naturally removes the custom block and drops it's items. This does not call break Events
     * @param brokenBlock the custom block being broken
     */
    @Override
    public void naturalBlockBreak(Block brokenBlock, boolean dropItem)
    {

        ItemCallbackManager.invokeCallbacks(
                this,
                OnBroken.class,
                null,
                brokenBlock,
                dropItem
        );

        Location offsetLocation = brokenBlock.getLocation().clone().add(displayOffset());

        //show particles
        offsetLocation.getWorld().spawnParticle(
                Particle.BLOCK,
                offsetLocation,
                30,
                0.3,
                0.3,
                0.3,
                0.1f,
                breakParticleMaterial().createBlockData()
        );

        //play the break sound
        offsetLocation.getWorld().playSound(
                offsetLocation,
                breakSound(),
                1f,
                1f
        );

        //then drop the block item if set to
        if(dropItem)
        {
            //drop callback items
            var world = brokenBlock.getWorld();
            for (ItemStack droppedItem : getAllDroppedItems(brokenBlock)) {
                world.dropItemNaturally(offsetLocation, droppedItem);
            }
        }

        //delete at the end so callbacks can have the data container to work with
        if(isItem(brokenBlock))
            deleteBlock(brokenBlock);
    }

    public void deleteBlock(Block block)
    {
        block.setType(Material.AIR);
    }


    //endregion


    //region Helpers

    /*=================================================================================================
                    -  Helpers  -
    =================================================================================================*/

    @Override
    public final NamespacedKey placementType() {
        return new NamespacedKey("ciapi", "blockstate");
    }

    @Override
    public ItemLibrary getSimilarPlacementLibrary(Block placement) {
        return ItemManager.getLibrary(placement);
    }

    @Override
    public Location getPlacementLocation(Block placement) {
        return placement.getLocation();
    }

    //this may seem pointless but the placement isn't always a block (Ex// InteractionPlaceable)
    @Override
    public Block getPlacement(Block block) {
        return block;
    }

    //endregion


}
