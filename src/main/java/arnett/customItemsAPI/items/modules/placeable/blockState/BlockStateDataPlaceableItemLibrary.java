package arnett.customItemsAPI.items.modules.placeable.blockState;

import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.ItemManager;
import arnett.customItemsAPI.items.ItemLibrary;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnBroken;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnLoad;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnPlaced;
import arnett.customItemsAPI.items.modules.placeable.BaseDataPlaceableItemModule;
import com.jeff_media.customblockdata.CustomBlockData;
import com.jeff_media.morepersistentdatatypes.DataType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.UUID;

public abstract class BlockStateDataPlaceableItemLibrary extends BlockStatePlaceableItemLibrary implements BaseDataPlaceableItemModule<Block> {

    public static NamespacedKey idKey;

    public static HashMap<UUID, Location> placementLocations = new HashMap<>();

    //region Placement Data

    /*=================================================================================================
                        -  Placement Data  -
    =================================================================================================*/

    @Override
    public PersistentDataContainer getPlacedItemData(Block placedItem) {
        return new CustomBlockData(placedItem, CustomItemsAPI.singleton);
    }

    @Override
    public UUID getPlacementID(Block block) {
        return getPlacementID(getPlacedItemData(block));
    }

    public UUID getPlacementID(PersistentDataContainer data) {
        return data.get(idKey, DataType.UUID);
    }

    @Override
    public void deleteBlock(Block block) {
        CustomBlockData cbd = new CustomBlockData(block, CustomItemsAPI.singleton);
        cbd.clear();
        super.deleteBlock(block);
    }

    @Override
    public boolean isItem(Block block) {
        if(super.isItem(block))
        {
            //check if the block has a pdc
            if(!CustomBlockData.hasCustomBlockData(block, CustomItemsAPI.singleton))
            {
                return false;
            }

            //only then check if it has the specific namespace
            return new CustomBlockData(block, CustomItemsAPI.singleton).has(identifier());
        }

        else
            return false;
    }

    @Override
    public Block place(Block toBeReplaced, BlockState oldBlockState, BlockFace faceClicked, ItemStack itemPlaced, Player placer, Cancellable placementEvent, boolean alreadyDroppedItem) {

        super.place(toBeReplaced, oldBlockState, faceClicked, itemPlaced, placer, placementEvent, alreadyDroppedItem);

        //create the block's pdc
        PersistentDataContainer customBlockData = new CustomBlockData(toBeReplaced, CustomItemsAPI.singleton);

        //set the generic tag to tell it is a custom block
        customBlockData.set(ItemLibrary.customItemTag, PersistentDataType.STRING, identifier().toString());

        //set this as the item (boolean and true don't really matter here we just check that it has this later)
        customBlockData.set(identifier(), PersistentDataType.BOOLEAN, true);

        var placementInfo = getPlacementData(toBeReplaced.getLocation(), placer, faceClicked);

        //set the placement info
        customBlockData.set(placementDirectionNamespace, PersistentDataType.INTEGER, placementInfo.faceOn().ordinal());
        customBlockData.set(idKey, DataType.UUID, UUID.randomUUID());

        //call modify placed data
        modifyNewPlacementItemData(customBlockData, itemPlaced, placer);

        return toBeReplaced;

    }

    //endregion

    //region Loading/Unloading

    /*=================================================================================================
                    -  Loading/Unloading  -
    =================================================================================================*/

    @OnPlaced
    @OnLoad
    public void loadPlacementIntoTracker(Block placement)
    {
        placementLocations.put(getPlacementID(placement), placement.getLocation());
    }

    @OnBroken
    @OnLoad
    public void unloadPlacementIntoTracker(Block placement)
    {
        placementLocations.remove(getPlacementID(placement));
    }

    @Override
    public Block getLoadedPlacementByID(UUID id) {
        return placementLocations.get(id).getBlock();
    }

    @Override
    public ItemLibrary getSimilarPlacementIDLibrary(UUID placementID) {
        Location loc = placementLocations.get(placementID);
        return ItemManager.getLibrary(loc.getBlock());
    }

    //endregion

}
