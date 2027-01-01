package arnett.customItemsAPI.listeners;

import arnett.customItemsAPI.helpers.BlockHelper;
import arnett.customItemsAPI.items.modules.callbacks.ItemCallbackManager;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.OnInteractUsingItem;
import arnett.customItemsAPI.items.modules.placeable.BaseDataPlaceableItemModule;
import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.helpers.WorldGuardHelper;
import arnett.customItemsAPI.ItemManager;
import arnett.customItemsAPI.items.modules.placeable.BasePlaceableItemModule;
import arnett.customItemsAPI.items.ItemLibrary;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.Crafter;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class GeneralItemListener implements Listener {


    //region Player Place / Break

    /*=================================================================================================
                    -  Placement  -
    =================================================================================================*/

    @EventHandler
    public void onPlaceBlock(BlockPlaceEvent e)
    {
        //check if this is taken by a custom block
        if(ItemManager.getLibrary(e.getBlock()) != null)
        {
            e.setCancelled(true);
            return;
        }

        ItemLibrary lib = ItemManager.getLibrary(e.getItemInHand());

        //is this a custom item
        if(lib == null)
            return;

        ItemCallbackManager.invokeEventCallbacks(lib, e);
    }

    //endregion

    //also contains Placement for non-playable items
    //region Use

    /*=================================================================================================
                    -  Use  -
    =================================================================================================*/

    HashMap<UUID, Integer> duplicateInteractCatcher = new HashMap<>();

    @EventHandler
    public void onInteract(PlayerInteractEvent e)
    {
        //check the item used
        ItemLibrary lib = ItemManager.getLibrary(e.getItem());

        //is this a custom item
        if(lib == null)
            return;

        UUID playerId = e.getPlayer().getUniqueId();
        if(duplicateInteractCatcher.getOrDefault(playerId, 0) == Bukkit.getCurrentTick())
        {
            e.setCancelled(true);
            duplicateInteractCatcher.remove(playerId);
            return;
        }

        duplicateInteractCatcher.put(e.getPlayer().getUniqueId(), Bukkit.getCurrentTick());

        if(lib instanceof BasePlaceableItemModule && isPlacementInteraction(e))
        {
            //call item's place function
            ItemCallbackManager.invokeEventCallbacks(lib, e, "place");
        }
        else
        {
            //call its use function
            ItemCallbackManager.invokeCallbacks(
                    lib,
                    OnInteractUsingItem.class,
                    null,
                    e.getItem(),
                    e.getHand(),
                    e.getPlayer()
            );
            ItemCallbackManager.invokeEventCallbacks(lib, e);
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractAtEntityEvent e)
    {
        //get item used
        ItemStack used = e.getPlayer().getInventory().getItem(e.getHand());

        ItemLibrary lib = ItemManager.getLibrary(used);

        //is this a custom item
        if(lib == null)
            return;

        //world guard check
        if(CustomItemsAPI.worldGuardEnabled &&
                !lib.overrideWorldGuardInteract() &&
                !WorldGuardHelper.canWorldGuardInteract(e.getPlayer(), e.getRightClicked().getLocation()))
        {
            e.setCancelled(true);
            return;
        }

        //call its use function
        ItemCallbackManager.invokeEventCallbacks(lib, e);
        ItemCallbackManager.invokeEventCallbacks(lib, e, "item", used);
    }

    boolean isPlacementInteraction(PlayerInteractEvent e)
    {
        Block clicked = e.getClickedBlock();

        //is this something that can be placed on?
        if(clicked == null)
            return false;

        //if the block's interact function doesn't prevent placing then continue
        if(e.useItemInHand() == Event.Result.DENY || e.getAction().isLeftClick())
            return false;

        //if the player is sneaking and the block interaction overrides the placement cancel
        if(!e.getPlayer().isSneaking() && BlockHelper.isUsable(e.getClickedBlock()))
        {
            return false;
        }

        //world guard check
        if(CustomItemsAPI.worldGuardEnabled &&
                !WorldGuardHelper.canWorldGuardPlace(e.getPlayer(), e.getInteractionPoint()))
        {
            e.setCancelled(true);
            return false;
        }

        //all checks passed this is a placement interaction
        return true;
    }

    @EventHandler
    public void onEntityAttackEntity(EntityDamageByEntityEvent e)
    {
        if(!(e.getDamager() instanceof LivingEntity living))
            return;

        var equipment = living.getEquipment();
        if (equipment == null)
            return;

        var item = equipment.getItemInMainHand();
        ItemLibrary lib = ItemManager.getLibrary(item);

        if(lib != null)
        {
            ItemCallbackManager.invokeEventCallbacks(lib, e);
            ItemCallbackManager.invokeEventCallbacks(lib, e, "item", item);
        }
    }

    //endregion


    //region Copy

    /*=================================================================================================
                    -  Copy  -
    =================================================================================================*/

    @EventHandler
    public void onCopy(PlayerPickItemEvent e)
    {
        if(e.isCancelled())
            return;

        Player player = e.getPlayer();

        //get what was selected
        var results = e.getPlayer().getWorld().rayTrace(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                (int)player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE).getValue(),
                FluidCollisionMode.NEVER,
                false,
                .1,
                entity -> entity != player
        );

        if(results != null && results.getHitBlock() != null)
        {
            ItemLibrary lib = ItemManager.getLibrary(results.getHitBlock());

            //is this a custom item
            if(lib == null)
                return;

            if(!(lib instanceof BasePlaceableItemModule))
                return;

            //call callbacks
            ItemCallbackManager.invokeEventCallbacks(lib, e);
        }
    }

    //endregion


    //region Block Events

    /*=================================================================================================
                    -  Block Events  -
    =================================================================================================*/

    @EventHandler
    public void onPhysicsEvent(BlockPhysicsEvent e)
    {
        if(e.isCancelled())
            return;

        ItemLibrary lib = ItemManager.getLibrary(e.getBlock());

        //handles 99% of cases without a custom block in O(1)
        if(lib == null)
            return;

        if(lib instanceof BasePlaceableItemModule)
            ItemCallbackManager.invokeEventCallbacks(lib, e);

    }

    //endregion


    //region Explosions

    /*=================================================================================================
                    -  Explosions  -
    =================================================================================================*/

    //when an entity explodes
    @EventHandler
    public void onEntityExplode(EntityExplodeEvent e)
    {
        if(e.isCancelled())
            return;

        // check the surrounding blocks
        e.blockList().forEach(block ->{
            //check if it is a custom block
            ItemLibrary lib = ItemManager.getLibrary(block);

            //not a custom item
            if(lib == null)
                return;

            //it is a custom item
            if(lib instanceof BasePlaceableItemModule<?> blockStateLib)
            {
                ItemCallbackManager.invokeEventCallbacks(lib, e);
                ItemCallbackManager.invokeEventCallbacks(lib, e, "block", block);
                blockStateLib.explodeBlockLogic(e, block);
            }
        });
    }

    //when a block explodes
    @EventHandler
    public void onBlockExplode(BlockExplodeEvent e)
    {
        if(e.isCancelled())
            return;

        // check the surrounding blocks
        e.blockList().forEach(block ->{
            //check if it is a custom block
            ItemLibrary lib = ItemManager.getLibrary(block);

            //not a custom item
            if(lib == null)
                return;

            //it is a custom item
            if(lib instanceof BasePlaceableItemModule<?> blockStateLib)
            {
                ItemCallbackManager.invokeEventCallbacks(lib, e);
                ItemCallbackManager.invokeEventCallbacks(lib, e, "block", block);
                blockStateLib.explodeBlockLogic(e, block);
            }
        });
    }

    //endregion


    //region Entity



    //region Piston Push / Pull

    /*=================================================================================================
                    -  Piston Push / Pull  -
    =================================================================================================*/

    @EventHandler
    public void onPistonPush(BlockPistonExtendEvent e)
    {
        //No blocks being pushed
        if(e.getBlocks().isEmpty())
        {
            Block tip = e.getBlock().getRelative(e.getDirection());

            ItemLibrary lib = ItemManager.getLibrary(tip);

            if(lib == null)
                return;

            if(!(lib instanceof BasePlaceableItemModule<?> blockLib))
                return;

            e.setCancelled(switch (blockLib.pistonPushable())
            {
                case BREAK -> {
                    blockLib.naturalBlockBreak(tip, true);
                    yield false;
                }
                case BLOCK, MOVE -> true;
                default -> true;
            });
        }

        //blocks being pushed
        else {

            HashSet<Block> processed = new HashSet<>();
            HashSet<Block> into = new HashSet<>();

            //check the blocks being pushed if they are a custom block
            if(e.getBlocks().stream().anyMatch(block -> {


                processed.add(block);
                into.add(block.getRelative(e.getDirection()));

                ItemLibrary lib = ItemManager.getLibrary(block);

                if(lib == null)
                    return false;

                //check the current block
                if(!(lib instanceof BasePlaceableItemModule<?> blockLib))
                    return false;
                else
                {
                    //block is custom
                    return switch (blockLib.pistonPushable())
                    {
                        case BREAK -> {
                            blockLib.naturalBlockBreak(block, true);
                            yield false;
                        }
                        case BLOCK, MOVE -> true;
                        default -> true;
                    };
                }


            }))
            {
                e.setCancelled(true);
            }

            //blocks being pushed into
            else
            {


                into.removeAll(processed);

                for(Block block : into)
                {
                    ItemLibrary lib = ItemManager.getLibrary(block);

                    if(lib == null)
                        continue;

                    if(!(lib instanceof BasePlaceableItemModule<?> blockLib))
                        continue;

                    if(switch (blockLib.pistonPushable())
                    {
                        case BREAK -> {
                            blockLib.naturalBlockBreak(block, true);
                            yield false;
                        }
                        case BLOCK, MOVE -> true;
                        default -> true;
                    })
                    {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }

    }

    @EventHandler
    public void onPistonPull(BlockPistonRetractEvent e)
    {
        for(Block block : e.getBlocks())
        {
            if (ItemManager.getLibrary(block) instanceof BaseDataPlaceableItemModule<?> lib)
            {
                e.setCancelled(true);
            }
        }
    }

    //endregion


    //region Crafting

    /*=================================================================================================
                    -  Crafting  -
    =================================================================================================*/

    @EventHandler
    public void onItemCraftPrepare(PrepareItemCraftEvent e)
    {
        if(hasNonBaseCraftable(e.getInventory().getContents()))
        {
            e.getInventory().setResult(null);
        }
    }

    @EventHandler
    public void onCrafterCraft(CrafterCraftEvent e)
    {
        if(!(e.getBlock() instanceof Crafter crafter))
        {
            return;
        }

        if(hasNonBaseCraftable(crafter.getInventory().getContents()))
        {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onCraftTable(CraftItemEvent e)
    {
        if(hasNonBaseCraftable(e.getInventory().getContents()))
        {
            e.setCancelled(true);
        }
    }

    boolean hasNonBaseCraftable(ItemStack[] recipeContents)
    {
        for(ItemStack stack : recipeContents)
        {

            ItemLibrary lib = ItemManager.getLibrary(stack);

            if(lib != null)
            {
                //remove the result
                return !lib.keepBaseCrafts();
            }
        }

        return false;
    }

    //endregion



    //region Inventory Movements

    /*=================================================================================================
                       -  Inventory Movements  -
    =================================================================================================*/

    HashMap<UUID, ItemStack[]> inventoryContentCounter = new HashMap<>();
    HashSet<UUID> onlinePlayers = new HashSet<>();

    void prepForInventorySync(Player player)
    {
        if(!ItemManager.listenToInventoryMovement)
            return;

        UUID playerId = player.getUniqueId();
        inventoryContentCounter.put(playerId, player.getInventory().getContents());

        Bukkit.getScheduler().runTaskLater(CustomItemsAPI.singleton, (task) -> {
            inventoryContentCounter.remove(playerId);
        }, 1);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e)
    {
        prepForInventorySync(e.getPlayer());

        onlinePlayers.add(e.getPlayer().getUniqueId());

        for (ItemStack content : e.getPlayer().getInventory().getContents()) {
            var lib = ItemManager.getLibrary(content);
            if(lib != null)
            {
                ItemCallbackManager.invokeEventCallbacks(lib, e, "item", content);
            }
        }
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent e)
    {

        onlinePlayers.remove(e.getPlayer().getUniqueId());

        for (ItemStack content : e.getPlayer().getInventory().getContents()) {
            var lib = ItemManager.getLibrary(content);
            if(lib != null)
            {
                ItemCallbackManager.invokeEventCallbacks(lib, e, "item", content);
            }
        }
    }

    @EventHandler
    public void onPlayerOpenInventory(InventoryOpenEvent e)
    {
        if (e.getPlayer() instanceof Player player) {
            prepForInventorySync(player);
        }
    }

    @EventHandler
    public void onPlayerInventorySlotChange(PlayerInventorySlotChangeEvent e)
    {
        //only run this expensive listener if there is something we need to listen for
        if(!ItemManager.listenToInventoryMovement)
            return;

        //skip this if it is a syncing thing (don't ask)
        ItemStack[] existingInventoryData = inventoryContentCounter.get(e.getPlayer().getUniqueId());

        if(existingInventoryData != null && e.getSlot() < existingInventoryData.length)
        {
            ItemStack existingItem = existingInventoryData[e.getSlot()];

            System.out.println(existingItem);

            if(existingItem != null && existingItem.isSimilar(e.getNewItemStack()))
            {
                return;
            }
        }

        //also skip if this is a joining thing
        if(!onlinePlayers.contains(e.getPlayer().getUniqueId()))
            return;

        ItemStack newStack = e.getNewItemStack();
        ItemStack oldStack = e.getOldItemStack();

        ItemLibrary newLib = ItemManager.getLibrary(newStack);
        ItemLibrary oldLib = ItemManager.getLibrary(oldStack);

        boolean newIsTracked = newLib != null && newLib.trackInventoryMovements();
        boolean oldIsTracked = oldLib != null && oldLib.trackInventoryMovements();

        //if both of these are the same custom items make sure they're not stacking
        if(newIsTracked && oldIsTracked && newStack.isSimilar(oldStack))
        {
            int difference = newStack.getAmount() - oldStack.getAmount();

            if(difference > 0)
            {
                ItemCallbackManager.invokeEventCallbacks(newLib, e);
                ItemCallbackManager.invokeEventCallbacks(newLib, e, "enter", newStack);
            }
            else
            {
                ItemCallbackManager.invokeEventCallbacks(oldLib, e);
                ItemCallbackManager.invokeEventCallbacks(oldLib, e, "exit", oldStack);
            }
        }
        else
        {
            if(newIsTracked)
            {
                ItemCallbackManager.invokeEventCallbacks(newLib, e);
                ItemCallbackManager.invokeEventCallbacks(newLib, e, "enter", newStack);
            }
            else if(oldIsTracked)
            {
                ItemCallbackManager.invokeEventCallbacks(oldLib, e);
                ItemCallbackManager.invokeEventCallbacks(oldLib, e, "exit", oldStack);
            }
        }
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent e)
    {
        ItemLibrary lib = ItemManager.getLibrary(e.getItemDrop().getItemStack());

        if(lib == null)
            return;

        ItemCallbackManager.invokeEventCallbacks(lib, e);
    }


    @EventHandler
    public void onPlayerPickupItem(EntityPickupItemEvent e)
    {
        ItemLibrary lib = ItemManager.getLibrary(e.getItem().getItemStack());

        if(lib == null)
            return;

        ItemCallbackManager.invokeEventCallbacks(lib, e);

        if(e.getEntity() instanceof Player player)
            ItemCallbackManager.invokeEventCallbacks(lib, e, "player", player);
    }



    //endregion



}
