package arnett.customItemsAPI.listeners.interaction;

import arnett.customItemsAPI.CustomItemsAPI;
import arnett.customItemsAPI.helpers.WorldGuardHelper;
import arnett.customItemsAPI.ItemManager;
import arnett.customItemsAPI.items.ItemLibrary;
import arnett.customItemsAPI.items.modules.callbacks.ItemCallbackManager;
import arnett.customItemsAPI.items.modules.callbacks.annotations.events.*;
import arnett.customItemsAPI.items.modules.placeable.interactor.InteractorPlaceableItemLibrary;
import com.jeff_media.customblockdata.events.CustomBlockDataRemoveEvent;
import org.bukkit.GameMode;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;

public class InteractionItemListener implements Listener {

    /*=================================================================================================
                    -  Entity  -
    =================================================================================================*/

    @EventHandler
    public void entityDamageEntity(EntityDamageByEntityEvent e)
    {
        if(!(e.getDamager() instanceof Player player))
            return;
        //if it is not damaged by one of the destruction events don't do anything
        if(
                e.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION ||
                e.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION)
        {
            return;
        }

        if(!(e.getEntity() instanceof Interaction interaction))
        {
            return;
        }

        ItemLibrary lib = ItemManager.getLibrary(interaction);

        if(!(lib instanceof InteractorPlaceableItemLibrary intLib))
        {
            return;
        }

        //world guard check
        //maybe they are trying to place it
        if(e.getDamager() instanceof Player &&
                CustomItemsAPI.worldGuardEnabled &&
                !WorldGuardHelper.canWorldGuardBreak(player, e.getEntity().getLocation()))
        {
            e.setCancelled(true);
            return;
        }

        intLib.naturalBreakPlacement((Interaction)e.getEntity(), player.getGameMode() != GameMode.CREATIVE);

        ItemCallbackManager.invokeCallbacks(
                lib,
                OnBrokenByPlayer.class,
                null,
                e.getEntity(),
                player
        );

        ItemCallbackManager.invokeEventCallbacks(lib, e, "breaking");
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractAtEntityEvent e)
    {
        if(!(e.getRightClicked() instanceof Interaction interaction))
            return;

        ItemLibrary lib = ItemManager.getLibrary(interaction);

        if(!(lib instanceof InteractorPlaceableItemLibrary))
        {
            return;
        }

        //world guard check
        if(!lib.overrideWorldGuardInteract() &&
                !WorldGuardHelper.canWorldGuardInteract(e.getPlayer(), e.getRightClicked().getLocation()))
        {
            e.setCancelled(true);
            return;
        }

        ItemCallbackManager.invokeEventCallbacks(lib, e, "interaction");
        ItemCallbackManager.invokeCallbacks(
                lib,
                OnInteractWithPlacement.class,
                null,
                interaction,
                e.getHand(),
                e.getPlayer()
        );
    }

    //endregion



    //region CustomBlockData

    /*=================================================================================================
                    -  CustomBlockData  -
    =================================================================================================*/

    //removes the interaction in case the block's custom block data gets wiped
    @EventHandler
    public void onDataRemove(CustomBlockDataRemoveEvent e) {
        ItemLibrary lib = ItemManager.getLibrary(e.getBlock());
        if(lib instanceof InteractorPlaceableItemLibrary interLib)
        {
            interLib.naturalBlockBreak(e.getBlock(), true);
        }
    }

    //endregion

    //region Block Formation

    /*=================================================================================================
                    -  Block Formation  -
    =================================================================================================*/

    @EventHandler
    public void onBlockForm(BlockFormEvent e)
    {
        //get library
        ItemLibrary lib = ItemManager.getLibrary(e.getBlock());

        if(lib instanceof InteractorPlaceableItemLibrary interactor)
        {
            interactor.naturalBlockBreak(e.getBlock(), true);
        }
    }

    //endregion

    //region Load/Unload

    /*=================================================================================================
                        -  Load/Unload  -
    =================================================================================================*/


    @EventHandler
    public void onEntityLoad(EntitiesLoadEvent e)
    {
        e.getEntities().forEach(entity -> {
            var lib = ItemManager.getLibrary(entity);

            if(lib instanceof InteractorPlaceableItemLibrary)
            {
                ItemCallbackManager.invokeCallbacks(lib, OnLoad.class, null, entity);
            }
        });
    }

    @EventHandler
    public void onEntityUnload(EntitiesUnloadEvent e)
    {
        e.getEntities().forEach(entity -> {
            var lib = ItemManager.getLibrary(entity);

            if(lib instanceof InteractorPlaceableItemLibrary)
            {
                ItemCallbackManager.invokeCallbacks(lib, OnUnload.class, null, entity);
            }
        });
    }


    //endregion
}
