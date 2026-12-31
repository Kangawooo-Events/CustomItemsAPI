package arnett.customItemsAPI;

import arnett.customItemsAPI.listeners.GeneralItemListener;
import arnett.customItemsAPI.items.modules.callbacks.ItemCallbackManager;
import arnett.customItemsAPI.items.modules.test.GlowTesterLibrary;
import arnett.customItemsAPI.listeners.block.BlockStateItemListener;
import arnett.customItemsAPI.listeners.interaction.InteractionItemListener;
import com.jeff_media.customblockdata.CustomBlockData;
import fr.skytasul.glowingentities.GlowingEntities;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class CustomItemsAPI extends JavaPlugin {

    //region Properties

    /*=================================================================================================
                    -  Properties  -
    =================================================================================================*/

    public static Logger logger;
    public static CustomItemsAPI singleton;
    public static boolean worldGuardEnabled;
    static GlowingEntities glowHelper;

    //endregion


    //region Enable / Disable

    /*=================================================================================================
                    -  Enable / Disable  -
    =================================================================================================*/

    @Override
    public void onEnable() {
        //set logger for easy logging
        logger = getLogger();

        // Plugin startup logic
        if (getServer().getPluginManager().getPlugin("WorldGuard") != null) {
            logger.info("Loading World Guard");
            worldGuardEnabled = true;
        }

        //register the general item listener
        getServer().getPluginManager().registerEvents(new GeneralItemListener(), this);
        getServer().getPluginManager().registerEvents(new BlockStateItemListener(), this);
        getServer().getPluginManager().registerEvents(new InteractionItemListener(), this);

        //set singleton for easy reference to plugin
        singleton = this;

        //Call registration a single time here so that other plugins have time to add their items
        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS.newHandler(ItemManager::registerGiveCommand).priority(6767)
        );

        //register the custom block data events
        CustomBlockData.registerListener(this);

        ItemCallbackManager.registerTrackedCallbacks();

        ItemManager.registerItem(this, new GlowTesterLibrary());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    /**
     * Cannot be called before a world is loaded
     * @return Glow Entities helper
     */
    public GlowingEntities getGlowHelper()
    {
        if (glowHelper == null)
            glowHelper = new GlowingEntities(this);
        return glowHelper;
    }


    //endregion

}
